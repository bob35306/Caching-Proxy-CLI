package com.cachingproxy.server;

import com.cachingproxy.proxy.ProxyEngine;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import java.io.IOException;
import java.io.OutputStream;
import java.util.List;
import java.util.Map;

/**
 * Handles incoming HTTP requests and delegates to ProxyEngine.
 */
public class ProxyHttpHandler implements HttpHandler {
    private final ProxyEngine proxyEngine;

    public ProxyHttpHandler(ProxyEngine proxyEngine) {
        this.proxyEngine = proxyEngine;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        try {
            String method = exchange.getRequestMethod();
            String pathAndQuery = exchange.getRequestURI().toString();
            byte[] requestBody = exchange.getRequestBody().readAllBytes();
            Map<String, List<String>> requestHeaders = exchange.getRequestHeaders();

            ProxyEngine.ProxyResult result = proxyEngine.handleRequest(method, pathAndQuery, requestBody, requestHeaders);

            result.response().headers().forEach((key, values) -> {
                if (key != null && !key.equalsIgnoreCase("Content-Length") && !key.equalsIgnoreCase("Transfer-Encoding")) {
                    for (String v : values) {
                        exchange.getResponseHeaders().add(key, v);
                    }
                }
            });

            exchange.getResponseHeaders().set(ProxyEngine.CACHE_HEADER, result.cacheStatus());

            byte[] body = result.response().body();
            exchange.sendResponseHeaders(result.response().statusCode(), body.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(body);
            }
        } catch (Exception e) {
            System.err.println("Proxy request error: " + e.getMessage());
            byte[] errorBytes = ("502 Bad Gateway: " + e.getMessage()).getBytes();
            exchange.sendResponseHeaders(502, errorBytes.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(errorBytes);
            }
        }
    }
}
