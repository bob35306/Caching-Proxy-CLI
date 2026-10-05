package com.cachingproxy;

import com.cachingproxy.cache.CacheManager;
import com.cachingproxy.cli.CliParser;
import com.cachingproxy.server.ProxyServer;

/**
 * Điểm bắt đầu của ứng dụng Caching Proxy CLI.
 */
public class Main {
    private static final CacheManager CACHE_MANAGER = new CacheManager(100);

    public static void main(String[] args) {
        // TODO: 1. Khởi tạo CliParser và phân tích args:
        //          CliParser parser = new CliParser();
        //          CliParser.CliOptions options = parser.parse(args);
        //
        // TODO: 2. Xử lý theo options:
        //          - Nếu options.isClearCache() -> gọi CACHE_MANAGER.clear() và in thông báo
        //          - Nếu chạy server -> khởi tạo ProxyServer(options.port(), options.originUrl(), CACHE_MANAGER)
        //                               và gọi server.start()
        //
        // TODO: 3. Bắt lỗi (IllegalArgumentException, Exception) và in hướng dẫn sử dụng nếu nhập sai cú pháp.
    }

    public static void printUsage() {
        System.out.println("Usage:");
        System.out.println("  caching-proxy --port <number> --origin <url>");
        System.out.println("  caching-proxy --clear-cache");
        System.out.println();
        System.out.println("Example:");
        System.out.println("  caching-proxy --port 3000 --origin http://dummyjson.com");
    }
}
