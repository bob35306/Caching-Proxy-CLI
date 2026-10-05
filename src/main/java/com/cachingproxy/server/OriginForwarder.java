package com.cachingproxy.server;

import com.cachingproxy.model.CachedResponse;
import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * Chịu trách nhiệm chuyển tiếp (Forward) HTTP request từ Proxy đến Origin Server thật.
 * Sử dụng java.net.http.HttpClient có sẵn từ Java 11+.
 */
public class OriginForwarder {
    private final String originUrl;

    public OriginForwarder(String originUrl) {
        this.originUrl = originUrl.endsWith("/") ? originUrl.substring(0, originUrl.length() - 1) : originUrl;
        // TODO: Khởi tạo java.net.http.HttpClient
    }

    public CachedResponse forward(String method, String pathAndQuery, byte[] requestBody, Map<String, List<String>> headers)
            throws IOException, InterruptedException {
        // TODO: 1. Tạo HttpRequest trỏ đến (originUrl + pathAndQuery)
        // TODO: 2. Chuyển tiếp các request headers (lọc bỏ headers bị cấm: host, content-length...)
        // TODO: 3. Gửi request qua HttpClient.send(...)
        // TODO: 4. Đóng gói kết quả HttpResponse thành CachedResponse và trả về
        throw new UnsupportedOperationException("TODO: Implement forward()");
    }

    public String getOriginUrl() {
        return originUrl;
    }
}
