package com.cachingproxy.proxy;

import com.cachingproxy.cache.Cache;
import com.cachingproxy.model.CachedResponse;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Core Proxy orchestration engine: checks cache, forwards on miss, stores response, adds X-Cache header.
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
        String cacheKey = buildCacheKey(method, pathAndQuery);

        boolean cacheable = "GET".equalsIgnoreCase(method) || "HEAD".equalsIgnoreCase(method);

        if (cacheable) {
            Optional<CachedResponse> cached = cache.get(cacheKey);
            if (cached.isPresent()) {
                return new ProxyResult(cached.get(), CACHE_HIT);
            }
        }

        CachedResponse originResponse = originClient.forward(method, pathAndQuery, requestBody, headers);

        if (cacheable && originResponse.statusCode() >= 200 && originResponse.statusCode() < 400) {
            cache.put(cacheKey, originResponse);
        }

        return new ProxyResult(originResponse, CACHE_MISS);
    }

    private String buildCacheKey(String method, String pathAndQuery) {
        return method.toUpperCase() + ":" + pathAndQuery;
    }
}
