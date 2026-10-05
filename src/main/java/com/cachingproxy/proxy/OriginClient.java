package com.cachingproxy.proxy;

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
 * Forwards HTTP requests to the target origin server.
 */
public class OriginClient {
    private static final Set<String> RESTRICTED_HEADERS = Set.of(
        "connection", "content-length", "date", "expect", "from", "host", "upgrade", "via"
    );

    private final String originBaseUrl;
    private final HttpClient httpClient;

    public OriginClient(String originBaseUrl) {
        this.originBaseUrl = originBaseUrl.endsWith("/")
            ? originBaseUrl.substring(0, originBaseUrl.length() - 1)
            : originBaseUrl;
        this.httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .followRedirects(HttpClient.Redirect.NORMAL)
            .build();
    }

    public CachedResponse forward(String method, String pathAndQuery, byte[] requestBody, Map<String, List<String>> headers)
            throws IOException, InterruptedException {
        String targetUrl = originBaseUrl + pathAndQuery;
        HttpRequest.Builder requestBuilder = HttpRequest.newBuilder()
            .uri(URI.create(targetUrl))
            .timeout(Duration.ofSeconds(15));

        if (headers != null) {
            headers.forEach((key, values) -> {
                if (key != null && !RESTRICTED_HEADERS.contains(key.toLowerCase()) && values != null) {
                    values.forEach(v -> requestBuilder.header(key, v));
                }
            });
        }

        HttpRequest.BodyPublisher bodyPublisher = (requestBody != null && requestBody.length > 0)
            ? HttpRequest.BodyPublishers.ofByteArray(requestBody)
            : HttpRequest.BodyPublishers.noBody();

        requestBuilder.method(method, bodyPublisher);

        HttpResponse<byte[]> response = httpClient.send(requestBuilder.build(), HttpResponse.BodyHandlers.ofByteArray());
        return new CachedResponse(response.statusCode(), response.headers().map(), response.body(), System.currentTimeMillis());
    }
}
