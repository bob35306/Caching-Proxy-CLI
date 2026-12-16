package com.cachingproxy;

import com.cachingproxy.cache.CacheManager;
import com.cachingproxy.cli.CliParser;
import com.cachingproxy.server.ProxyServer;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;

public class Main {
    private static final CacheManager CACHE_MANAGER = new CacheManager(100);

    public static void main(String[] args) {
        CliParser parser = new CliParser();

        try {
            CliParser.CliOptions options = parser.parse(args);

            if (options.isClearCache()) {
                if (!clearRunningServerCache(options.port())) {
                    System.exit(1);
                }
                return;
            }

            ProxyServer server = new ProxyServer(options.port(), options.originUrl(), CACHE_MANAGER);
            server.start();

        } catch (IllegalArgumentException e) {
            System.err.println("Configuration Error: " + e.getMessage());
            System.out.println();
            printUsage();
            System.exit(1);
        } catch (Exception e) {
            System.err.println("Fatal Server Error: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }

    /** Gửi lệnh đến tiến trình server; chỉ báo thành công khi nhận HTTP 200. */
    private static boolean clearRunningServerCache(Integer port) {
        int targetPort = (port != null) ? port : readSavedPortOrDefault(3000);
        try {
            HttpClient client = HttpClient.newBuilder()
                    .connectTimeout(Duration.ofSeconds(2))
                    .build();
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("http://localhost:" + targetPort + "/__admin/clear-cache"))
                    .POST(HttpRequest.BodyPublishers.noBody())
                    .timeout(Duration.ofSeconds(3))
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() == 200) {
                System.out.println("Cache has been cleared successfully (on port " + targetPort + ").");
                return true;
            } else {
                System.err.println("Failed to clear cache: server returned HTTP " + response.statusCode());
            }
        } catch (Exception e) {
            if (e instanceof InterruptedException) {
                Thread.currentThread().interrupt();
            }
            System.err.println("Failed to clear cache on port " + targetPort + ": " + e);
        }
        return false;
    }

    private static int readSavedPortOrDefault(int defaultPort) {
        Path portFile = ProxyServer.PORT_FILE;
        if (Files.exists(portFile)) {
            try {
                String content = Files.readString(portFile).trim();
                return Integer.parseInt(content);
            } catch (Exception ignored) {}
        }
        return defaultPort;
    }

    public static void printUsage() {
        System.out.println("Usage:");
        System.out.println("  caching-proxy --port <number> --origin <url>");
        System.out.println("  caching-proxy --clear-cache [--port <number>]");
        System.out.println();
        System.out.println("Example:");
        System.out.println("  caching-proxy --port 3000 --origin http://dummyjson.com");
    }
}
