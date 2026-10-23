package com.cachingproxy.server;

import com.cachingproxy.model.CachedResponse;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Chịu trách nhiệm chuyển tiếp (Forward) HTTP request từ Proxy đến Origin
 * Server thật.
 * Sử dụng java.net.http.HttpClient có sẵn từ Java 11+.
 */
public class OriginForwarder {
    private static final Set<String> RESTRICTED_HEADERS = Set.of(
            "host", "content-length", "connection", "upgrade", "expect", "transfer-encoding");

    private final String originUrl;
    private final HttpClient httpClient;

    public OriginForwarder(String originUrl) {
        this.originUrl = originUrl.endsWith("/") ? originUrl.substring(0, originUrl.length() - 1) : originUrl;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .followRedirects(HttpClient.Redirect.NORMAL)
                .build();
    }

    public CachedResponse forward(String method, String pathAndQuery, byte[] requestBody,
            Map<String, List<String>> headers)
            throws IOException, InterruptedException {
        String targetUri = originUrl + pathAndQuery;
        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create(targetUri))
                .timeout(Duration.ofSeconds(30));

        HttpRequest.BodyPublisher bodyPublisher;
        if ("GET".equalsIgnoreCase(method) || "HEAD".equalsIgnoreCase(method) || requestBody == null
                || requestBody.length == 0) {
            bodyPublisher = HttpRequest.BodyPublishers.noBody();
        } else {
            bodyPublisher = HttpRequest.BodyPublishers.ofByteArray(requestBody);
        }
        builder.method(method.toUpperCase(), bodyPublisher);

        // Chuyển tiếp các request headers (lọc bỏ các restricted headers)
        if (headers != null) {
            for (Map.Entry<String, List<String>> entry : headers.entrySet()) {
                String headerName = entry.getKey();
                if (headerName == null || RESTRICTED_HEADERS.contains(headerName.toLowerCase())) {
                    continue;
                }
                for (String headerValue : entry.getValue()) {
                    builder.header(headerName, headerValue);
                }
            }
        }

        HttpResponse<byte[]> response = httpClient.send(builder.build(), HttpResponse.BodyHandlers.ofByteArray());

        // Đóng gói thành CachedResponse
        return new CachedResponse(response.statusCode(), response.headers().map(), response.body());
    }

    public String getOriginUrl() {
        return originUrl;
    }
}
