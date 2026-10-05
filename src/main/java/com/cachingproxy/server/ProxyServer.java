package com.cachingproxy.server;

import java.io.IOException;

/**
 * Quản lý vòng đời khởi động / tắt của HTTP Server.
 */
public class ProxyServer {
    private final int port;
    private final ProxyHttpHandler handler;

    public ProxyServer(int port, ProxyHttpHandler handler) {
        this.port = port;
        this.handler = handler;
    }

    public void start() throws IOException {
        // TODO: Khởi tạo com.sun.net.httpserver.HttpServer tại port cấu hình
        // TODO: Gắn Executor (Virtual Threads: Executors.newVirtualThreadPerTaskExecutor())
        // TODO: Đăng ký handler tại context "/" và gọi server.start()
        throw new UnsupportedOperationException("TODO: Implement start in ProxyServer");
    }

    public void stop(int delaySeconds) {
        // TODO: Dừng server nếu đang chạy
    }

    public int getPort() {
        return port;
    }
}
