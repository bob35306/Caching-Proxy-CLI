package com.cachingproxy.cache;

import com.cachingproxy.model.CachedResponse;
import java.util.Optional;

/**
 * Quản lý bộ nhớ đệm (Cache) và thuật toán loại bỏ phần tử cũ nhất (LRU Eviction).
 *
 * Gợi ý: Có thể sử dụng LinkedHashMap của Java với accessOrder = true
 * và ghi đè phương thức removeEldestEntry() để tự động xóa phần tử ít dùng nhất khi đạt capacity!
 */
public class CacheManager {
    private final int capacity;

    // TODO: Khai báo cấu trúc dữ liệu lưu cache (Map<String, CachedResponse>)

    public CacheManager(int capacity) {
        this.capacity = capacity;
        // TODO: Khởi tạo cache (ví dụ: Collections.synchronizedMap(new LinkedHashMap<>(...)))
    }

    public CacheManager() {
        this(100); // Mặc định lưu tối đa 100 phần tử
    }

    public Optional<CachedResponse> get(String key) {
        // TODO: Lấy response từ cache theo key. Nếu có trả về Optional.of(response), không thì Optional.empty()
        throw new UnsupportedOperationException("TODO: Implement get()");
    }

    public void put(String key, CachedResponse response) {
        // TODO: Lưu response vào cache theo key
        throw new UnsupportedOperationException("TODO: Implement put()");
    }

    public void clear() {
        // TODO: Xóa sạch toàn bộ dữ liệu trong cache
        throw new UnsupportedOperationException("TODO: Implement clear()");
    }

    public int size() {
        // TODO: Trả về số lượng phần tử hiện có trong cache
        return 0;
    }

    public int getCapacity() {
        return capacity;
    }
}
