package com.cachingproxy.server;

import com.cachingproxy.cache.CacheManager;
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

/**
 * Khởi động HTTP Server nội bộ và điều phối luồng dữ liệu:
 * Client -> ProxyServer -> CacheManager (HIT) / OriginForwarder (MISS) ->
 * Client.
 */
public class ProxyServer {
    public static final String HEADER_CACHE = "X-Cache";
    public static final String CACHE_HIT = "HIT";
    public static final String CACHE_MISS = "MISS";
    public static final Path PORT_FILE = Path.of(".caching-proxy-port");

    private static final Set<String> IGNORED_RESPONSE_HEADERS = Set.of(
            "transfer-encoding", "content-length", "connection");

    private final int port;
    private final OriginForwarder originForwarder;
    private final CacheManager cacheManager;
    private HttpServer server;

    public ProxyServer(int port, String originUrl, CacheManager cacheManager) {
        this.port = port;
        this.originForwarder = new OriginForwarder(originUrl);
        this.cacheManager = cacheManager;
    }

    public void start() throws IOException {
        server = HttpServer.create(new InetSocketAddress(port), 0);
        // Sử dụng Virtual Threads từ Java 21 cho hiệu năng cao
        server.setExecutor(Executors.newVirtualThreadPerTaskExecutor());

        server.createContext("/", new ProxyHandler());
        server.start();

        // Ghi port ra file để tiến trình CLI --clear-cache biết port của server
        try {
            Files.writeString(PORT_FILE, String.valueOf(port));
        } catch (IOException ignored) {}

        // Tự động xóa file khi server dừng (Ctrl+C)
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            try {
                Files.deleteIfExists(PORT_FILE);
            } catch (IOException ignored) {}
        }));

        System.out.println("=================================================");
        System.out.println(" Caching Proxy Server is running!");
        System.out.println(" Listening on port:  " + port);
        System.out.println(" Forwarding to:      " + originForwarder.getOriginUrl());
        System.out.println(" Press Ctrl+C to stop.");
        System.out.println("=================================================");
    }

    private class ProxyHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            try {
                // Xử lý lệnh xóa cache từ CLI (--clear-cache)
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

                // Chỉ thực hiện Cache với các phương thức idempotent như GET
                boolean isCacheableMethod = "GET".equalsIgnoreCase(method);

                Optional<CachedResponse> cachedOpt = isCacheableMethod ? cacheManager.get(cacheKey) : Optional.empty();

                if (cachedOpt.isPresent()) {
                    // CACHE HIT
                    CachedResponse cached = cachedOpt.get();
                    sendResponse(exchange, cached, CACHE_HIT);
                } else {
                    // CACHE MISS
                    byte[] requestBody = exchange.getRequestBody().readAllBytes();
                    Map<String, List<String>> requestHeaders = exchange.getRequestHeaders();

                    CachedResponse originResponse = originForwarder.forward(method, pathAndQuery, requestBody,
                            requestHeaders);

                    if (isCacheableMethod && originResponse.statusCode() >= 200 && originResponse.statusCode() < 400) {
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

            // Sao chép headers từ response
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

            // Gắn header nhận diện Cache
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
        return port;
    }
}
