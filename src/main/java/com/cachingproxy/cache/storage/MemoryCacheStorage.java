package com.cachingproxy.cache.storage;

import java.util.Optional;

/**
 * In-memory thread-safe cache storage.
 *
 * Gợi ý: Sử dụng ConcurrentHashMap để lưu trữ key - value an toàn đa luồng.
 *
 * @param <K> Key type
 * @param <V> Value type
 */
public class MemoryCacheStorage<K, V> implements CacheStorage<K, V> {

    // TODO: Khai báo ConcurrentHashMap<K, V>

    @Override
    public Optional<V> read(K key) {
        // TODO: Đọc value từ map theo key
        throw new UnsupportedOperationException("TODO: Implement read");
    }

    @Override
    public void write(K key, V value) {
        // TODO: Ghi key-value vào map
        throw new UnsupportedOperationException("TODO: Implement write");
    }

    @Override
    public void delete(K key) {
        // TODO: Xóa key khỏi map
        throw new UnsupportedOperationException("TODO: Implement delete");
    }

    @Override
    public void clearAll() {
        // TODO: Xóa sạch toàn bộ map
        throw new UnsupportedOperationException("TODO: Implement clearAll");
    }

    @Override
    public int size() {
        // TODO: Trả về số lượng phần tử hiện có trong map
        return 0;
    }
}
