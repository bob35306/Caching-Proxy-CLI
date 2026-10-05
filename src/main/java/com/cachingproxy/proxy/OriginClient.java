package com.cachingproxy.proxy;

import com.cachingproxy.model.CachedResponse;
import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * Chuyển tiếp (Forward) HTTP request từ Proxy đến Origin Server thật.
 * Xem chi tiết tại Phase 4 trong GUIDE.md.
 */
public class OriginClient {
    private final String originBaseUrl;

    public OriginClient(String originBaseUrl) {
        this.originBaseUrl = originBaseUrl;
        // TODO: Khởi tạo java.net.http.HttpClient
    }

    public CachedResponse forward(String method, String pathAndQuery, byte[] requestBody, Map<String, List<String>> headers)
            throws IOException, InterruptedException {
        // TODO: 1. Xây dựng java.net.http.HttpRequest trỏ tới (originBaseUrl + pathAndQuery)
        // TODO: 2. Chuyển tiếp headers (loại trừ các header cấm như Host, Content-Length)
        // TODO: 3. Gửi request qua HttpClient.send()
        // TODO: 4. Đóng gói HttpResponse nhận được thành đối tượng CachedResponse và trả về
        throw new UnsupportedOperationException("TODO: Implement forward in OriginClient");
    }
}
