package com.cachingproxy;

import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import static org.junit.jupiter.api.Assertions.*;

class MainTest {
    @TempDir Path temp;
    private HttpServer server;

    @AfterEach
    void stopServer() {
        if (server != null) server.stop(0);
    }

    @Test
    void clearSuccessUsesPostAndSavedPort() throws Exception {
        AtomicBoolean receivedPost = new AtomicBoolean();
        server = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
        server.createContext("/__admin/clear-cache", exchange -> {
            receivedPost.set("POST".equals(exchange.getRequestMethod()));
            exchange.sendResponseHeaders(200, -1);
            exchange.close();
        });
        server.start();
        Files.writeString(temp.resolve(".caching-proxy-port"), "" + server.getAddress().getPort());
        Result result = runCli();
        assertEquals(0, result.exitCode());
        assertTrue(result.output().contains("successfully"));
        assertTrue(receivedPost.get());
    }

    @ParameterizedTest
    @ValueSource(ints = {403, 500})
    void non200ResponseReturnsFailure(int status) throws Exception {
        server = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
        server.createContext("/__admin/clear-cache", exchange -> {
            exchange.sendResponseHeaders(status, -1);
            exchange.close();
        });
        server.start();
        Result result = runCli("--port", "" + server.getAddress().getPort());
        assertEquals(1, result.exitCode());
        assertTrue(result.output().contains("HTTP " + status));
        assertFalse(result.output().contains("successfully"));
    }

    @Test
    void connectionFailureDoesNotReportSuccess() throws Exception {
        int port;
        try (var socket = new ServerSocket(0)) {
            port = socket.getLocalPort();
        }
        Result result = runCli("--port", "" + port);
        assertEquals(1, result.exitCode());
        assertTrue(result.output().contains("Failed to clear cache"));
        assertFalse(result.output().contains("successfully"));
    }

    private Result runCli(String... arguments) throws Exception {
        String javaExecutable = Path.of(System.getProperty("java.home"), "bin",
                System.getProperty("os.name").startsWith("Windows") ? "java.exe" : "java").toString();
        String classes = Path.of(Main.class.getProtectionDomain().getCodeSource().getLocation().toURI()).toString();
        var command = new java.util.ArrayList<>(java.util.List.of(
                javaExecutable, "-cp", classes, "com.cachingproxy.Main", "--clear-cache"));
        command.addAll(java.util.List.of(arguments));
        Process process = new ProcessBuilder(command).directory(temp.toFile()).redirectErrorStream(true).start();
        try {
            assertTrue(process.waitFor(15, TimeUnit.SECONDS), "CLI did not finish");
            return new Result(process.exitValue(), new String(process.getInputStream().readAllBytes(),
                    java.nio.charset.StandardCharsets.UTF_8));
        } finally {
            if (process.isAlive()) process.destroyForcibly();
        }
    }

    private record Result(int exitCode, String output) {}
}
