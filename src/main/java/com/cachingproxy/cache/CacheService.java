package com.cachingproxy.cache;

import com.cachingproxy.cache.storage.CacheStorage;
import java.util.Optional;

/**
 * Điều phối giữa CacheStorage và EvictionPolicy.
 * Đảm bảo dung lượng cache không vượt quá maxCapacity.
 *
 * @param <K> Key type
 * @param <V> Value type
 */
public class CacheService<K, V> implements Cache<K, V> {
    private final CacheStorage<K, V> storage;
    private final EvictionPolicy<K> evictionPolicy;
    private final int maxCapacity;

    public CacheService(CacheStorage<K, V> storage, EvictionPolicy<K> evictionPolicy, int maxCapacity) {
        this.storage = storage;
        this.evictionPolicy = evictionPolicy;
        this.maxCapacity = maxCapacity;
    }

    @Override
    public synchronized Optional<V> get(K key) {
        // TODO: Đọc từ storage, nếu tìm thấy thì gọi evictionPolicy.keyAccessed(key)
        throw new UnsupportedOperationException("TODO: Implement get");
    }

    @Override
    public synchronized void put(K key, V value) {
        // TODO: Nếu kích thước >= maxCapacity, gọi evictionPolicy.evictKey() và xóa khỏi storage.
        // Sau đó lưu value mới vào storage và gọi evictionPolicy.keyAdded(key).
        throw new UnsupportedOperationException("TODO: Implement put");
    }

    @Override
    public synchronized void remove(K key) {
        // TODO: Xóa khỏi storage và thông báo cho evictionPolicy.keyRemoved(key)
        throw new UnsupportedOperationException("TODO: Implement remove");
    }

    @Override
    public synchronized void clear() {
        // TODO: Xóa sạch cả storage và evictionPolicy
        throw new UnsupportedOperationException("TODO: Implement clear");
    }

    @Override
    public synchronized int size() {
        // TODO: Trả về số lượng phần tử
        return 0;
    }
}
