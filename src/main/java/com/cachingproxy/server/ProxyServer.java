package com.cachingproxy.server;

import com.cachingproxy.cache.CacheManager;
import com.cachingproxy.cache.CachePolicy;
import com.cachingproxy.model.CachedResponse;
import com.sun.net.httpserver.Headers;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.Executors;
import java.util.concurrent.ExecutorService;

/**
 * Khởi động HTTP Server nội bộ và điều phối luồng dữ liệu:
 * Client -> ProxyServer -> CacheManager (HIT) / OriginForwarder (MISS) ->
 * Client.
 */
public class ProxyServer implements AutoCloseable {
    public static final String HEADER_CACHE = "X-Cache";
    public static final String CACHE_HIT = "HIT";
    public static final String CACHE_MISS = "MISS";
    public static final Path PORT_FILE = Path.of(".caching-proxy-port");

    private static final Set<String> IGNORED_RESPONSE_HEADERS = Set.of(
            "transfer-encoding", "content-length", "connection");

    private final int port;
    private final OriginForwarder originForwarder;
    private final CacheManager cacheManager;
    private final Path portFile;
    private HttpServer server;
    private ExecutorService executor;
    private Thread shutdownHook;

    public ProxyServer(int port, String originUrl, CacheManager cacheManager) {
        this(port, originUrl, cacheManager, PORT_FILE);
    }

    ProxyServer(int port, String originUrl, CacheManager cacheManager, Path portFile) {
        this.port = port;
        this.originForwarder = new OriginForwarder(originUrl);
        this.cacheManager = cacheManager;
        this.portFile = portFile;
    }

    public void start() throws IOException {
        server = HttpServer.create(new InetSocketAddress(port), 0);
        executor = Executors.newVirtualThreadPerTaskExecutor();
        server.setExecutor(executor);

        server.createContext("/", new ProxyHandler());
        server.start();

        // Ghi port ra file để tiến trình CLI --clear-cache biết port của server
        try {
            Files.writeString(portFile, String.valueOf(getPort()));
        } catch (IOException ignored) {}

        shutdownHook = new Thread(this::close);
        Runtime.getRuntime().addShutdownHook(shutdownHook);

        System.out.println("=================================================");
        System.out.println(" Caching Proxy Server is running!");
        System.out.println(" Listening on port:  " + getPort());
        System.out.println(" Forwarding to:      " + originForwarder.getOriginUrl());
        System.out.println(" Press Ctrl+C to stop.");
        System.out.println("=================================================");
    }

    private class ProxyHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            try {
                if ("/__admin/clear-cache".equals(exchange.getRequestURI().getPath())) {
                    cacheManager.clear();
                    System.out.println("[ADMIN] Cache cleared via CLI command.");
                    byte[] msg = "Cache has been cleared successfully.".getBytes();
                    exchange.sendResponseHeaders(200, msg.length);
                    try (OutputStream os = exchange.getResponseBody()) {
                        os.write(msg);
                    }
                    return;
                }

                String method = exchange.getRequestMethod();
                String pathAndQuery = exchange.getRequestURI().toString();
                String cacheKey = method + ":" + pathAndQuery;

                Map<String, List<String>> requestHeaders = exchange.getRequestHeaders();
                boolean canUseCache = CachePolicy.canReadCache(method, requestHeaders);

                Optional<CachedResponse> cachedOpt = canUseCache ? cacheManager.get(cacheKey) : Optional.empty();

                if (cachedOpt.isPresent()) {
                    CachedResponse cached = cachedOpt.get();
                    sendResponse(exchange, cached, CACHE_HIT);
                } else {
                    byte[] requestBody = exchange.getRequestBody().readAllBytes();

                    CachedResponse originResponse = originForwarder.forward(method, pathAndQuery, requestBody,
                            requestHeaders);

                    if (canUseCache && CachePolicy.canStoreResponse(originResponse)) {
                        cacheManager.put(cacheKey, originResponse);
                    }

                    sendResponse(exchange, originResponse, CACHE_MISS);
                }
            } catch (Exception e) {
                System.err.println("Error processing request: " + e.getMessage());
                byte[] errorMsg = ("Proxy Error: " + e.getMessage()).getBytes();
                exchange.sendResponseHeaders(502, errorMsg.length);
                try (OutputStream os = exchange.getResponseBody()) {
                    os.write(errorMsg);
                }
            } finally {
                exchange.close();
            }
        }

        private void sendResponse(HttpExchange exchange, CachedResponse response, String cacheStatus)
                throws IOException {
            Headers responseHeaders = exchange.getResponseHeaders();

            if (response.headers() != null) {
                for (Map.Entry<String, List<String>> entry : response.headers().entrySet()) {
                    String headerName = entry.getKey();
                    if (headerName == null || IGNORED_RESPONSE_HEADERS.contains(headerName.toLowerCase())) {
                        continue;
                    }
                    for (String val : entry.getValue()) {
                        responseHeaders.add(headerName, val);
                    }
                }
            }

            responseHeaders.set(HEADER_CACHE, cacheStatus);

            byte[] body = response.body() != null ? response.body() : new byte[0];
            exchange.sendResponseHeaders(response.statusCode(), body.length);

            try (OutputStream os = exchange.getResponseBody()) {
                os.write(body);
                os.flush();
            }
        }
    }

    public int getPort() {
        return server == null ? port : server.getAddress().getPort();
    }

    /** Dừng server và giải phóng executor, đồng thời hỗ trợ dọn tài nguyên sau test. */
    @Override
    public synchronized void close() {
        if (server == null) {
            return;
        }
        server.stop(0);
        executor.shutdownNow();
        server = null;
        try {
            Files.deleteIfExists(portFile);
        } catch (IOException ignored) {}
        try {
            Runtime.getRuntime().removeShutdownHook(shutdownHook);
        } catch (IllegalStateException ignored) {}
    }
}
