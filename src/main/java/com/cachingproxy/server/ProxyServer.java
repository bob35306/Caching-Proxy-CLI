package com.cachingproxy.server;

import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.concurrent.Executors;

/**
 * Manages the embedded HTTP server lifecycle.
 */
public class ProxyServer {
    private final int port;
    private final ProxyHttpHandler handler;
    private HttpServer server;

    public ProxyServer(int port, ProxyHttpHandler handler) {
        this.port = port;
        this.handler = handler;
    }

    public void start() throws IOException {
        server = HttpServer.create(new InetSocketAddress(port), 0);
        server.setExecutor(Executors.newVirtualThreadPerTaskExecutor());
        server.createContext("/", handler);
        server.start();
    }

    public void stop(int delaySeconds) {
        if (server != null) {
            server.stop(delaySeconds);
        }
    }

    public int getPort() {
        return port;
    }
}
