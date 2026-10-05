package com.cachingproxy.cache.storage;

import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * In-memory thread-safe cache storage using ConcurrentHashMap.
 *
 * @param <K> Key type
 * @param <V> Value type
 */
public class MemoryCacheStorage<K, V> implements CacheStorage<K, V> {
    private final ConcurrentHashMap<K, V> map = new ConcurrentHashMap<>();

    @Override
    public Optional<V> read(K key) {
        return Optional.ofNullable(map.get(key));
    }

    @Override
    public void write(K key, V value) {
        map.put(key, value);
    }

    @Override
    public void delete(K key) {
        map.remove(key);
    }

    @Override
    public void clearAll() {
        map.clear();
    }

    @Override
    public int size() {
        return map.size();
    }
}
