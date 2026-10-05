package com.cachingproxy.cli;

import com.cachingproxy.model.ProxyConfig;

/**
 * Lệnh xóa dữ liệu cache.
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
        // TODO: Xóa sạch các file trong thư mục cacheDirectory và in thông báo
        throw new UnsupportedOperationException("TODO: Implement execute in ClearCacheCommand");
    }

    public String getCacheDirectory() {
        return cacheDirectory;
    }
}
