package com.cachingproxy.cache.storage;

import java.util.Optional;

/**
 * Storage abstraction for persisting cached entries.
 *
 * @param <K> Key type
 * @param <V> Value type
 */
public interface CacheStorage<K, V> {
    Optional<V> read(K key);
    void write(K key, V value);
    void delete(K key);
    void clearAll();
    int size();
}
