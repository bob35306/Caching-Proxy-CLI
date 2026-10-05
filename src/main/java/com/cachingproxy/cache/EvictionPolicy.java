package com.cachingproxy.cache;

import java.util.Optional;

/**
 * Strategy pattern interface for cache eviction policies (e.g. LRU, FIFO, LFU).
 *
 * @param <K> Key type
 */
public interface EvictionPolicy<K> {
    void keyAccessed(K key);
    void keyAdded(K key);
    Optional<K> evictKey();
    void keyRemoved(K key);
    void clear();
}
