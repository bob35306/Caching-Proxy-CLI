package com.cachingproxy.cache;

import com.cachingproxy.model.CachedResponse;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/** Chỉ cho phép cache dùng chung với request và response không mang dữ liệu cá nhân. */
public final class CachePolicy {
    private static final Set<String> BYPASS_HEADERS = Set.of(
            "authorization", "cookie", "range", "if-match", "if-none-match",
            "if-modified-since", "if-unmodified-since", "if-range");

    private CachePolicy() {}

    /** Kiểm tra trước khi tra cache để request cá nhân không lấy nhầm entry công khai. */
    public static boolean canReadCache(String method, Map<String, List<String>> headers) {
        return "GET".equalsIgnoreCase(method)
                && headers.keySet().stream().noneMatch(name ->
                        BYPASS_HEADERS.contains(name.toLowerCase(Locale.ROOT)))
                && !hasDirective(headers, "no-store", "no-cache");
    }

    public static boolean canStoreResponse(CachedResponse response) {
        return response.statusCode() == 200
                && !hasHeader(response.headers(), "Set-Cookie")
                && !hasHeader(response.headers(), "Vary")
                && !hasDirective(response.headers(), "private", "no-store", "no-cache");
    }

    private static boolean hasHeader(Map<String, List<String>> headers, String name) {
        return headers.keySet().stream().anyMatch(name::equalsIgnoreCase);
    }

    private static boolean hasDirective(Map<String, List<String>> headers, String... directives) {
        for (var header : headers.entrySet()) {
            if (!"Cache-Control".equalsIgnoreCase(header.getKey())) {
                continue;
            }
            for (String value : header.getValue()) {
                for (String part : value.split(",")) {
                    String name = part.split("=", 2)[0].trim();
                    for (String directive : directives) {
                        if (directive.equalsIgnoreCase(name)) {
                            return true;
                        }
                    }
                }
            }
        }
        return false;
    }
}
