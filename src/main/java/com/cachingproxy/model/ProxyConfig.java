package com.cachingproxy.model;

/**
 * Configuration options for the Caching Proxy Server.
 */
public record ProxyConfig(
    int port,
    String originUrl,
    int maxCapacity,
    String cacheDirectory
) {
    public static final int DEFAULT_PORT = 3000;
    public static final int DEFAULT_CAPACITY = 100;
    public static final String DEFAULT_CACHE_DIR = ".cache";

    public ProxyConfig(int port, String originUrl) {
        this(port, originUrl, DEFAULT_CAPACITY, DEFAULT_CACHE_DIR);
    }
}
