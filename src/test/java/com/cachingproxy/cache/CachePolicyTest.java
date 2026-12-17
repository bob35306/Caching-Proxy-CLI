package com.cachingproxy.cache;

import com.cachingproxy.model.CachedResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import java.util.List;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

class CachePolicyTest {
    @Test
    void allowsPublicGetAndPublic200Response() {
        assertTrue(CachePolicy.canReadCache("GET", Map.of()));
        assertTrue(CachePolicy.canStoreResponse(response(200, Map.of())));
    }

    @ParameterizedTest
    @ValueSource(strings = {"Authorization", "aUtHoRiZaTiOn", "Cookie", "COOKIE", "Range",
            "If-Match", "If-None-Match", "If-Modified-Since", "If-Unmodified-Since", "If-Range"})
    void bypassesSensitiveAndConditionalHeaders(String header) {
        assertFalse(CachePolicy.canReadCache("GET", Map.of(header, List.of("value"))));
    }

    @ParameterizedTest
    @ValueSource(strings = {"POST", "PUT", "DELETE", "HEAD", "PATCH"})
    void bypassesNonGetMethods(String method) {
        assertFalse(CachePolicy.canReadCache(method, Map.of()));
    }

    @ParameterizedTest
    @ValueSource(strings = {"no-cache", "public, NO-STORE", "max-age=10, no-cache=\"field\""})
    void bypassesRequestCacheDirectives(String directive) {
        assertFalse(CachePolicy.canReadCache("GET", Map.of("cache-control", List.of(directive))));
    }

    @ParameterizedTest
    @CsvSource({"Set-Cookie, session=a", "set-cookie, session=b", "Vary, Accept-Language",
            "vary, *", "Cache-Control, private", "cache-control, NO-STORE",
            "Cache-Control, no-cache", "Cache-Control, private=\"Set-Cookie\""})
    void rejectsPrivateOrVariantResponses(String name, String value) {
        assertFalse(CachePolicy.canStoreResponse(response(200, Map.of(name, List.of(value)))));
    }

    @Test
    void checksAllCacheControlValuesAndCombinedDirectives() {
        assertFalse(CachePolicy.canStoreResponse(response(200,
                Map.of("Cache-Control", List.of("public, max-age=60", " PRIVATE ")))));
    }

    @ParameterizedTest
    @ValueSource(ints = {201, 204, 206, 301, 304, 400, 404, 500})
    void rejectsNon200Status(int status) {
        assertFalse(CachePolicy.canStoreResponse(response(status, Map.of())));
    }

    private CachedResponse response(int status, Map<String, List<String>> headers) {
        return new CachedResponse(status, headers, new byte[0]);
    }
}
