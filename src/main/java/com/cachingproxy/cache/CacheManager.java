package com.cachingproxy.cache;

import com.cachingproxy.model.CachedResponse;
import java.util.Optional;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Quản lý bộ nhớ đệm (Cache) và thuật toán loại bỏ phần tử cũ nhất (LRU Eviction).
 *
 * Gợi ý: Có thể sử dụng LinkedHashMap của Java với accessOrder = true
 * và ghi đè phương thức removeEldestEntry() để tự động xóa phần tử ít dùng nhất khi đạt capacity!
 */
public class CacheManager {
    private final int capacity;
    private final Map<String, CachedResponse> cacheMap;
    // TODO: Khai báo cấu trúc dữ liệu lưu cache (Map<String, CachedResponse>)

    public CacheManager(int capacity) {
        this.capacity = capacity;
        // TODO: Khởi tạo cache (ví dụ: Collections.synchronizedMap(new LinkedHashMap<>(...)))
        LinkedHashMap<String, CachedResponse> lruMap = new LinkedHashMap<>(capacity, 0.75f, true) {
            @Override
            protected boolean removeEldestEntry(Map.Entry<String, CachedResponse> eldest) {
                return size() > capacity;
            }
        };
        // Đồng bộ hóa để an toàn trong môi trường đa luồng
        this.cacheMap = Collections.synchronizedMap(lruMap);
    }

    public CacheManager() {
        this(100); // Mặc định lưu tối đa 100 response
    }

    public Optional<CachedResponse> get(String key) {
        return Optional.ofNullable(cacheMap.get(key));
    }

    public void put(String key, CachedResponse response) {
        cacheMap.put(key, response);
    }

    public void clear() {
        cacheMap.clear();
    }

    public int size() {
        return cacheMap.size();
    }

    public int getCapacity() {
        return capacity;
    }
}
