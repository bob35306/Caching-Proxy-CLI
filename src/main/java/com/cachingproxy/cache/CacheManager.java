package com.cachingproxy.cache;

import com.cachingproxy.model.CachedResponse;
import java.time.Duration;
import java.util.Optional;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.LongSupplier;

/**
 * Cache LRU an toàn đa luồng, với TTL tính từ lần lưu response.
 */
public class CacheManager {
    private final int capacity;
    private final long ttlNanos;
    private final Map<String, CacheEntry> cacheMap;
    private final LongSupplier nanoTime;

    private record CacheEntry(CachedResponse response, long createdAtNanos) {}

    public CacheManager(int capacity) {
        this(capacity, Duration.ofSeconds(60));
    }

    public CacheManager(int capacity, Duration ttl) {
        this(capacity, ttl, System::nanoTime);
    }

    CacheManager(int capacity, Duration ttl, LongSupplier nanoTime) {
        if (capacity <= 0 || ttl.isZero() || ttl.isNegative()) {
            throw new IllegalArgumentException("Capacity and TTL must be positive");
        }
        this.capacity = capacity;
        this.ttlNanos = ttl.toNanos();
        this.nanoTime = Objects.requireNonNull(nanoTime);
        this.cacheMap = new LinkedHashMap<>(capacity, 0.75f, true) {
            @Override
            protected boolean removeEldestEntry(Map.Entry<String, CacheEntry> eldest) {
                return size() > capacity;
            }
        };
    }

    public CacheManager() {
        this(100);
    }

    /** Trả MISS và xóa entry nếu TTL đã hết; HIT không gia hạn TTL. */
    public synchronized Optional<CachedResponse> get(String key) {
        CacheEntry entry = cacheMap.get(key);
        if (entry == null) {
            return Optional.empty();
        }
        if (nanoTime.getAsLong() - entry.createdAtNanos() >= ttlNanos) {
            cacheMap.remove(key);
            return Optional.empty();
        }
        return Optional.of(entry.response());
    }

    public synchronized void put(String key, CachedResponse response) {
        removeExpiredEntries();
        cacheMap.put(key, new CacheEntry(response, nanoTime.getAsLong()));
    }

    public synchronized void clear() {
        cacheMap.clear();
    }

    public synchronized int size() {
        removeExpiredEntries();
        return cacheMap.size();
    }

    private void removeExpiredEntries() {
        long now = nanoTime.getAsLong();
        cacheMap.values().removeIf(entry -> now - entry.createdAtNanos() >= ttlNanos);
    }

    public int getCapacity() {
        return capacity;
    }
}
