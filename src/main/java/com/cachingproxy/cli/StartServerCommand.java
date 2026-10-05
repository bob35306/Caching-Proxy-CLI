package com.cachingproxy.cli;

import com.cachingproxy.cache.CacheService;
import com.cachingproxy.cache.LruEvictionPolicy;
import com.cachingproxy.cache.storage.FileCacheStorage;
import com.cachingproxy.model.CachedResponse;
import com.cachingproxy.model.ProxyConfig;
import com.cachingproxy.proxy.OriginClient;
import com.cachingproxy.proxy.ProxyEngine;
import com.cachingproxy.server.ProxyHttpHandler;
import com.cachingproxy.server.ProxyServer;

/**
 * Command to initialize and start the caching proxy server.
 */
public class StartServerCommand implements Command {
    private final ProxyConfig config;

    public StartServerCommand(ProxyConfig config) {
        this.config = config;
    }

    @Override
    public void execute() throws Exception {
        var storage = new FileCacheStorage(config.cacheDirectory());
        var evictionPolicy = new LruEvictionPolicy<String>();
        var cache = new CacheService<String, CachedResponse>(storage, evictionPolicy, config.maxCapacity());

        var originClient = new OriginClient(config.originUrl());
        var proxyEngine = new ProxyEngine(originClient, cache);
        var handler = new ProxyHttpHandler(proxyEngine);
        var server = new ProxyServer(config.port(), handler);

        server.start();

        System.out.println("=================================================");
        System.out.println("Caching Proxy Server started successfully!");
        System.out.println("Listening on Port : " + config.port());
        System.out.println("Forwarding Origin : " + config.originUrl());
        System.out.println("Cache Directory   : " + config.cacheDirectory());
        System.out.println("Press Ctrl+C to terminate the server.");
        System.out.println("=================================================");

        Thread.currentThread().join();
    }
}
