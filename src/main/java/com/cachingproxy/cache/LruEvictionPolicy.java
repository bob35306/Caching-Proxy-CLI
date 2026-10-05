package com.cachingproxy.cache;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Least-Recently-Used (LRU) eviction policy implemented with a Doubly-Linked List and HashMap.
 *
 * @param <K> Key type
 */
public class LruEvictionPolicy<K> implements EvictionPolicy<K> {

    private static class Node<T> {
        final T key;
        Node<T> prev;
        Node<T> next;

        Node(T key) {
            this.key = key;
        }
    }

    private final Map<K, Node<K>> nodeMap = new HashMap<>();
    private final Node<K> head;
    private final Node<K> tail;

    public LruEvictionPolicy() {
        head = new Node<>(null);
        tail = new Node<>(null);
        head.next = tail;
        tail.prev = head;
    }

    @Override
    public synchronized void keyAccessed(K key) {
        Node<K> node = nodeMap.get(key);
        if (node != null) {
            detachNode(node);
            attachToHead(node);
        }
    }

    @Override
    public synchronized void keyAdded(K key) {
        Node<K> existing = nodeMap.get(key);
        if (existing != null) {
            detachNode(existing);
        }
        Node<K> newNode = new Node<>(key);
        attachToHead(newNode);
        nodeMap.put(key, newNode);
    }

    @Override
    public synchronized Optional<K> evictKey() {
        if (tail.prev == head) {
            return Optional.empty();
        }
        Node<K> lruNode = tail.prev;
        detachNode(lruNode);
        nodeMap.remove(lruNode.key);
        return Optional.ofNullable(lruNode.key);
    }

    @Override
    public synchronized void keyRemoved(K key) {
        Node<K> node = nodeMap.remove(key);
        if (node != null) {
            detachNode(node);
        }
    }

    @Override
    public synchronized void clear() {
        nodeMap.clear();
        head.next = tail;
        tail.prev = head;
    }

    private void attachToHead(Node<K> node) {
        node.next = head.next;
        node.prev = head;
        head.next.prev = node;
        head.next = node;
    }

    private void detachNode(Node<K> node) {
        node.prev.next = node.next;
        node.next.prev = node.prev;
    }
}
