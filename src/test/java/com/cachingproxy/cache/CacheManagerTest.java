package com.cachingproxy.cache;

import com.cachingproxy.model.CachedResponse;
import org.junit.jupiter.api.Test;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicLong;
import static org.junit.jupiter.api.Assertions.*;

class CacheManagerTest {
    private final AtomicLong time = new AtomicLong();
    private final CacheManager cache = new CacheManager(2, Duration.ofSeconds(60), time::get);
    private final CachedResponse response = new CachedResponse(200, Map.of(), new byte[]{1});

    @Test
    void missingKeyReturnsEmpty() {
        assertTrue(cache.get("missing").isEmpty());
    }

    @Test
    void expiresExactlyAtTtlWithoutRenewalOnHit() {
        cache.put("a", response);
        time.set(Duration.ofSeconds(59).toNanos());
        assertSame(response, cache.get("a").orElseThrow());
        time.set(Duration.ofSeconds(60).toNanos());
        assertTrue(cache.get("a").isEmpty());
        assertEquals(0, cache.size());
    }

    @Test
    void overwriteReplacesResponseAndRestartsTtl() {
        cache.put("a", response);
        time.set(Duration.ofSeconds(30).toNanos());
        CachedResponse replacement = new CachedResponse(200, Map.of(), new byte[]{2});
        cache.put("a", replacement);
        time.set(Duration.ofSeconds(60).toNanos());
        assertSame(replacement, cache.get("a").orElseThrow());
        assertEquals(1, cache.size());
        time.set(Duration.ofSeconds(90).toNanos());
        assertTrue(cache.get("a").isEmpty());
    }

    @Test
    void removesLeastRecentlyUsedEntry() {
        cache.put("a", response);
        cache.put("b", response);
        cache.get("a");
        cache.put("c", response);
        assertTrue(cache.get("b").isEmpty());
        assertTrue(cache.get("a").isPresent());
        assertTrue(cache.get("c").isPresent());
        assertEquals(2, cache.size());
    }

    @Test
    void purgesExpiredEntryBeforeEvictingLiveEntry() {
        cache.put("a", response);
        time.set(Duration.ofSeconds(30).toNanos());
        cache.put("b", response);
        cache.get("a");
        time.set(Duration.ofSeconds(60).toNanos());
        cache.put("c", response);
        assertTrue(cache.get("a").isEmpty());
        assertTrue(cache.get("b").isPresent());
        assertTrue(cache.get("c").isPresent());
    }

    @Test
    void sizeExcludesExpiredEntries() {
        cache.put("a", response);
        time.set(Duration.ofSeconds(60).toNanos());
        assertEquals(0, cache.size());
    }

    @Test
    void clearRemovesAllEntries() {
        cache.put("a", response);
        cache.put("b", response);
        cache.clear();
        assertEquals(0, cache.size());
        assertTrue(cache.get("a").isEmpty());
    }

    @Test
    void rejectsInvalidCapacityAndTtl() {
        assertThrows(IllegalArgumentException.class, () -> new CacheManager(0));
        assertThrows(IllegalArgumentException.class, () -> new CacheManager(-1));
        assertThrows(IllegalArgumentException.class, () -> new CacheManager(2, Duration.ZERO));
        assertThrows(IllegalArgumentException.class, () -> new CacheManager(2, Duration.ofSeconds(-1)));
    }

    @Test
    void concurrentOperationsPreserveCapacityAndMapIntegrity() throws Exception {
        try (var executor = Executors.newFixedThreadPool(8)) {
            var tasks = new ArrayList<Callable<Void>>();
            for (int thread = 0; thread < 8; thread++) {
                tasks.add(() -> {
                    for (int i = 0; i < 500; i++) {
                        cache.put("key-" + i, response);
                        cache.get("key-" + i);
                        assertTrue(cache.size() <= cache.getCapacity());
                        if (i % 10 == 0) cache.clear();
                    }
                    return null;
                });
            }
            for (var result : executor.invokeAll(tasks)) result.get();
        }
        assertTrue(cache.size() <= 2);
        cache.clear();
        cache.put("after", response);
        assertSame(response, cache.get("after").orElseThrow());
    }
}
