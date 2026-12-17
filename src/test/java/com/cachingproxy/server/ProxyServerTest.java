package com.cachingproxy.server;

import com.cachingproxy.cache.CacheManager;
import com.cachingproxy.cache.CacheTestSupport;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import static org.junit.jupiter.api.Assertions.*;

class ProxyServerTest {
    @TempDir Path temp;
    private final AtomicLong time = new AtomicLong();
    private final AtomicInteger originCalls = new AtomicInteger();
    private final CacheManager cache = CacheTestSupport.withClock(time);
    private HttpServer origin;
    private ProxyServer proxy;
    private HttpClient client;

    @BeforeEach
    void startServers() throws Exception {
        client = HttpClient.newHttpClient();
        origin = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
        origin.createContext("/", exchange -> {
            int call = originCalls.incrementAndGet();
            String path = exchange.getRequestURI().getPath();
            if (path.equals("/set-cookie")) exchange.getResponseHeaders().add("Set-Cookie", "session=synthetic");
            if (path.equals("/private")) exchange.getResponseHeaders().add("Cache-Control", "private");
            if (path.equals("/no-store")) exchange.getResponseHeaders().add("Cache-Control", "no-store");
            if (path.equals("/no-cache")) exchange.getResponseHeaders().add("Cache-Control", "no-cache");
            if (path.equals("/vary")) exchange.getResponseHeaders().add("Vary", "Accept-Language");
            int status = path.startsWith("/status/") ? Integer.parseInt(path.substring(8)) : 200;
            String identity = exchange.getRequestHeaders().getFirst("Authorization");
            if (identity == null) identity = exchange.getRequestHeaders().getFirst("Cookie");
            byte[] body = ((identity == null ? "anonymous" : identity) + ":" + call)
                    .getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(status, status == 304 ? -1 : body.length);
            if (status != 304) exchange.getResponseBody().write(body);
            exchange.close();
        });
        origin.start();
        proxy = new ProxyServer(0, "http://localhost:" + origin.getAddress().getPort(), cache,
                temp.resolve("port"));
        proxy.start();
    }

    @AfterEach
    void stopServers() {
        if (proxy != null) proxy.close();
        if (origin != null) origin.stop(0);
        if (client != null) client.close();
    }

    @Test
    void publicGetMissThenHitAndRefetchAfterTtl() throws Exception {
        var first = request("/public", "GET", Map.of());
        var second = request("/public", "GET", Map.of());
        assertCache(first, "MISS");
        assertCache(second, "HIT");
        assertEquals(first.body(), second.body());
        assertEquals(1, originCalls.get());
        time.set(Duration.ofSeconds(60).toNanos());
        var refreshed = request("/public", "GET", Map.of());
        assertCache(refreshed, "MISS");
        assertNotEquals(first.body(), refreshed.body());
        assertEquals(2, originCalls.get());
    }

    @ParameterizedTest
    @CsvSource({"Authorization, Bearer-A, Bearer-B", "Cookie, session=A, session=B"})
    void usersNeverSharePrivateResponses(String header, String a, String b) throws Exception {
        var userA = request("/profile", "GET", Map.of(header, a));
        var userB = request("/profile", "GET", Map.of(header, b));
        var anonymous = request("/profile", "GET", Map.of());
        assertCache(userA, "MISS");
        assertCache(userB, "MISS");
        assertCache(anonymous, "MISS");
        assertTrue(userA.body().startsWith(a + ":"));
        assertTrue(userB.body().startsWith(b + ":"));
        assertTrue(anonymous.body().startsWith("anonymous:"));
        assertEquals(3, originCalls.get());
        assertEquals(1, cache.size());
    }

    @ParameterizedTest
    @CsvSource({"Authorization, Bearer-A", "Cookie, session=A", "Range, bytes=0-2",
            "If-None-Match, synthetic-etag", "Cache-Control, no-cache", "Cache-Control, no-store"})
    void bypassDoesNotReadOrOverwriteExistingPublicEntry(String header, String value) throws Exception {
        var publicResponse = request("/public", "GET", Map.of());
        var bypassed = request("/public", "GET", Map.of(header, value));
        assertCache(bypassed, "MISS");
        assertNotEquals(publicResponse.body(), bypassed.body());
        var hit = request("/public", "GET", Map.of());
        assertCache(hit, "HIT");
        assertEquals(publicResponse.body(), hit.body());
        assertEquals(2, originCalls.get());
    }

    @ParameterizedTest
    @ValueSource(strings = {"/set-cookie", "/private", "/no-store", "/no-cache", "/vary"})
    void excludedResponsesAreNeverReplayed(String path) throws Exception {
        var first = request(path, "GET", Map.of());
        var second = request(path, "GET", Map.of());
        assertCache(first, "MISS");
        assertCache(second, "MISS");
        assertNotEquals(first.body(), second.body());
        assertEquals(2, originCalls.get());
        assertEquals(0, cache.size());
        if (path.equals("/set-cookie")) {
            assertEquals(List.of("session=synthetic"), first.headers().allValues("Set-Cookie"));
        }
    }

    @ParameterizedTest
    @ValueSource(ints = {206, 304, 404, 500})
    void non200ResponsesAreNotCached(int status) throws Exception {
        var first = request("/status/" + status, "GET", Map.of());
        var second = request("/status/" + status, "GET", Map.of());
        assertEquals(status, first.statusCode());
        assertEquals(status, second.statusCode());
        assertCache(first, "MISS");
        assertCache(second, "MISS");
        assertEquals(2, originCalls.get());
        assertEquals(0, cache.size());
    }

    @Test
    void postIsNotCached() throws Exception {
        request("/post", "POST", Map.of());
        request("/post", "POST", Map.of());
        assertEquals(2, originCalls.get());
        assertEquals(0, cache.size());
    }

    @Test
    void queryStringsHaveSeparateEntries() throws Exception {
        request("/products?limit=1", "GET", Map.of());
        request("/products?limit=2", "GET", Map.of());
        assertCache(request("/products?limit=1", "GET", Map.of()), "HIT");
        assertEquals(2, originCalls.get());
        assertEquals(2, cache.size());
    }

    @Test
    void clearEndpointRemovesCacheWithoutCallingOrigin() throws Exception {
        request("/public", "GET", Map.of());
        assertEquals(200, request("/__admin/clear-cache", "POST", Map.of()).statusCode());
        assertEquals(0, cache.size());
        assertCache(request("/public", "GET", Map.of()), "MISS");
        assertEquals(2, originCalls.get());
    }

    @Test
    void closeRemovesTemporaryPortFile() throws Exception {
        assertEquals(String.valueOf(proxy.getPort()), Files.readString(temp.resolve("port")));
        proxy.close();
        assertFalse(Files.exists(temp.resolve("port")));
    }

    private HttpResponse<String> request(String path, String method, Map<String, String> headers) throws Exception {
        var builder = HttpRequest.newBuilder(URI.create("http://localhost:" + proxy.getPort() + path))
                .timeout(Duration.ofSeconds(5)).method(method, HttpRequest.BodyPublishers.noBody());
        headers.forEach(builder::header);
        return client.send(builder.build(), HttpResponse.BodyHandlers.ofString());
    }

    private void assertCache(HttpResponse<?> response, String expected) {
        assertEquals(expected, response.headers().firstValue("X-Cache").orElseThrow());
    }
}
