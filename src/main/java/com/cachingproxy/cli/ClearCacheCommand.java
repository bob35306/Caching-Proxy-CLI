package com.cachingproxy.cli;

import com.cachingproxy.cache.storage.FileCacheStorage;
import com.cachingproxy.model.ProxyConfig;

/**
 * Command to clear all cached responses from disk storage.
 */
public class ClearCacheCommand implements Command {
    private final String cacheDirectory;

    public ClearCacheCommand(String cacheDirectory) {
        this.cacheDirectory = cacheDirectory;
    }

    public ClearCacheCommand() {
        this(ProxyConfig.DEFAULT_CACHE_DIR);
    }

    @Override
    public void execute() {
        var storage = new FileCacheStorage(cacheDirectory);
        storage.clearAll();
        System.out.println("Cache cleared successfully from directory: " + cacheDirectory);
    }
}
