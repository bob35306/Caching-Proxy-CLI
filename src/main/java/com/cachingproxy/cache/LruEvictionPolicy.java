package com.cachingproxy.cache;

import java.util.Optional;

/**
 * Least-Recently-Used (LRU) eviction policy.
 *
 * Gợi ý: Dùng Doubly-Linked List + HashMap để đạt độ phức tạp O(1).
 * Xem chi tiết thuật toán tại Phase 2 trong GUIDE.md.
 *
 * @param <K> Key type
 */
public class LruEvictionPolicy<K> implements EvictionPolicy<K> {

    // TODO: Định nghĩa cấu trúc Node cho Doubly-Linked List (prev, next, key)

    // TODO: Khai báo HashMap để tra cứu Node theo Key

    // TODO: Khởi tạo Head và Tail giả (dummy nodes)

    public LruEvictionPolicy() {
        // TODO: Khởi tạo danh sách liên kết đôi rỗng (Head <-> Tail)
    }

    @Override
    public synchronized void keyAccessed(K key) {
        // TODO: Khi một key được truy cập, di chuyển Node của nó lên đầu danh sách (Head)
        throw new UnsupportedOperationException("TODO: Implement keyAccessed");
    }

    @Override
    public synchronized void keyAdded(K key) {
        // TODO: Tạo node mới, đưa lên đầu danh sách và lưu vào map
        throw new UnsupportedOperationException("TODO: Implement keyAdded");
    }

    @Override
    public synchronized Optional<K> evictKey() {
        // TODO: Lấy và xóa phần tử ở cuối danh sách (ngay trước Tail) - đây là phần tử ít dùng nhất
        throw new UnsupportedOperationException("TODO: Implement evictKey");
    }

    @Override
    public synchronized void keyRemoved(K key) {
        // TODO: Xóa node tương ứng khỏi danh sách và map
        throw new UnsupportedOperationException("TODO: Implement keyRemoved");
    }

    @Override
    public synchronized void clear() {
        // TODO: Xóa toàn bộ dữ liệu trong map và reset Head <-> Tail
        throw new UnsupportedOperationException("TODO: Implement clear");
    }
}
