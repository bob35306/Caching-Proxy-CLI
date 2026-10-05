package com.cachingproxy.model;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

/**
 * Represents a cached HTTP response, including status code, headers, body bytes, and creation timestamp.
 */
public record CachedResponse(
    int statusCode,
    Map<String, List<String>> headers,
    byte[] body,
    long timestamp
) implements Serializable {

    public CachedResponse {
        headers = headers != null ? Map.copyOf(headers) : Map.of();
        body = body != null ? body.clone() : new byte[0];
    }

    @Override
    public byte[] body() {
        return body != null ? body.clone() : new byte[0];
    }
}
