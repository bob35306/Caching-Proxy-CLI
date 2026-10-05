package com.cachingproxy.cache;

import java.util.Optional;

/**
 * Generic Cache abstraction.
 *
 * @param <K> Key type
 * @param <V> Value type
 */
public interface Cache<K, V> {
    Optional<V> get(K key);
    void put(K key, V value);
    void remove(K key);
    void clear();
    int size();
}
