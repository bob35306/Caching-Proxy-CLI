package com.cachingproxy.model;

import java.util.List;
import java.util.Map;

/**
 * Đại diện cho dữ liệu phản hồi (Response) được lưu trong Cache.
 * Dùng Java Record (bất biến - immutable).
 */
public record CachedResponse(
    int statusCode,
    Map<String, List<String>> headers,
    byte[] body
) {}
