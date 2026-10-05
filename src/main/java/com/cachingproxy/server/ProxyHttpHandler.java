package com.cachingproxy.server;

import com.cachingproxy.proxy.ProxyEngine;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import java.io.IOException;

/**
 * Tiếp nhận HTTP request gửi đến port của Proxy Server và chuyển cho ProxyEngine.
 */
public class ProxyHttpHandler implements HttpHandler {
    private final ProxyEngine proxyEngine;

    public ProxyHttpHandler(ProxyEngine proxyEngine) {
        this.proxyEngine = proxyEngine;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        // TODO: 1. Đọc method, URI, requestBody, requestHeaders từ exchange
        // TODO: 2. Gọi proxyEngine.handleRequest(...)
        // TODO: 3. Sao chép response headers và gắn thêm header "X-Cache: HIT" hoặc "X-Cache: MISS"
        // TODO: 4. Gửi status code và response body về cho client qua exchange
        throw new UnsupportedOperationException("TODO: Implement handle in ProxyHttpHandler");
    }
}
