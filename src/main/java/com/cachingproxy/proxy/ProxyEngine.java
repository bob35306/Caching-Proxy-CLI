package com.cachingproxy.proxy;

import com.cachingproxy.cache.Cache;
import com.cachingproxy.model.CachedResponse;
import java.util.List;
import java.util.Map;

/**
 * Trái tim của Caching Proxy (Proxy Pattern):
 * 1. Tạo Cache Key từ HTTP Method + Path.
 * 2. Kiểm tra Cache -> Nếu có: Cache HIT.
 * 3. Nếu chưa có: Cache MISS -> Gọi OriginClient -> Lưu vào Cache -> Trả kết quả.
 */
public class ProxyEngine {
    public static final String CACHE_HEADER = "X-Cache";
    public static final String CACHE_HIT = "HIT";
    public static final String CACHE_MISS = "MISS";

    private final OriginClient originClient;
    private final Cache<String, CachedResponse> cache;

    public ProxyEngine(OriginClient originClient, Cache<String, CachedResponse> cache) {
        this.originClient = originClient;
        this.cache = cache;
    }

    public record ProxyResult(CachedResponse response, String cacheStatus) {}

    public ProxyResult handleRequest(String method, String pathAndQuery, byte[] requestBody, Map<String, List<String>> headers)
            throws Exception {
        // TODO: 1. Tạo cacheKey = method + ":" + pathAndQuery
        // TODO: 2. Kiểm tra cache (thường chỉ cache phương thức GET/HEAD)
        // TODO: 3. Nếu tìm thấy: trả về new ProxyResult(cachedResponse, CACHE_HIT)
        // TODO: 4. Nếu không thấy (MISS): gọi originClient.forward(...)
        // TODO: 5. Lưu response hợp lệ vào cache và trả về new ProxyResult(originResponse, CACHE_MISS)
        throw new UnsupportedOperationException("TODO: Implement handleRequest in ProxyEngine");
    }
}
