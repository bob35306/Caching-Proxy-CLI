package com.cachingproxy.server;

import com.cachingproxy.cache.CacheManager;
import java.io.IOException;

/**
 * Khởi động HTTP Server nội bộ và điều phối luồng dữ liệu:
 * Client -> ProxyServer -> CacheManager (HIT) / OriginForwarder (MISS) -> Client.
 */
public class ProxyServer {
    public static final String HEADER_CACHE = "X-Cache";
    public static final String CACHE_HIT = "HIT";
    public static final String CACHE_MISS = "MISS";

    private final int port;
    private final OriginForwarder originForwarder;
    private final CacheManager cacheManager;

    public ProxyServer(int port, String originUrl, CacheManager cacheManager) {
        this.port = port;
        this.originForwarder = new OriginForwarder(originUrl);
        this.cacheManager = cacheManager;
    }

    public void start() throws IOException {
        // TODO: 1. Khởi tạo com.sun.net.httpserver.HttpServer tại port cấu hình
        // TODO: 2. Đăng ký Handler xử lý request tại context root "/"
        // TODO: 3. Trong Handler:
        //          a. Đọc method, pathAndQuery, headers, body từ HttpExchange
        //          b. Tạo cacheKey = method + ":" + pathAndQuery
        //          c. Kiểm tra cacheManager.get(cacheKey):
        //              - Nếu có (HIT): Lấy response từ cache, gắn header "X-Cache: HIT"
        //              - Nếu chưa có (MISS): Gọi originForwarder.forward(...), lưu vào cacheManager, gắn header "X-Cache: MISS"
        //          d. Gửi headers và body về lại cho client qua exchange
        // TODO: 4. Gọi server.start() và in thông báo sẵn sàng ra màn hình console
        throw new UnsupportedOperationException("TODO: Implement start()");
    }

    public int getPort() {
        return port;
    }
}
