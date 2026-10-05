package com.cachingproxy.cli;

import com.cachingproxy.model.ProxyConfig;

/**
 * Lệnh khởi động Caching Proxy Server.
 */
public class StartServerCommand implements Command {
    private final ProxyConfig config;

    public StartServerCommand(ProxyConfig config) {
        this.config = config;
    }

    @Override
    public void execute() throws Exception {
        // TODO: 1. Khởi tạo Storage (FileCacheStorage hoặc MemoryCacheStorage)
        // TODO: 2. Khởi tạo EvictionPolicy (LruEvictionPolicy)
        // TODO: 3. Khởi tạo CacheService
        // TODO: 4. Khởi tạo OriginClient và ProxyEngine
        // TODO: 5. Khởi tạo ProxyServer và gọi server.start()
        // TODO: 6. In thông báo sẵn sàng ra màn hình console và chờ
        throw new UnsupportedOperationException("TODO: Implement execute in StartServerCommand");
    }

    public ProxyConfig getConfig() {
        return config;
    }
}
