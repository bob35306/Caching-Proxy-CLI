package com.cachingproxy.cache;

import com.cachingproxy.cache.storage.CacheStorage;
import java.util.Optional;

/**
 * Coordinates CacheStorage and EvictionPolicy to enforce capacity constraints.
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
        Optional<V> value = storage.read(key);
        value.ifPresent(v -> evictionPolicy.keyAccessed(key));
        return value;
    }

    @Override
    public synchronized void put(K key, V value) {
        if (storage.size() >= maxCapacity) {
            evictionPolicy.evictKey().ifPresent(storage::delete);
        }
        storage.write(key, value);
        evictionPolicy.keyAdded(key);
    }

    @Override
    public synchronized void remove(K key) {
        storage.delete(key);
        evictionPolicy.keyRemoved(key);
    }

    @Override
    public synchronized void clear() {
        storage.clearAll();
        evictionPolicy.clear();
    }

    @Override
    public synchronized int size() {
        return storage.size();
    }
}
