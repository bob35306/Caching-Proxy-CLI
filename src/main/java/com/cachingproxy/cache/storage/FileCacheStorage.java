package com.cachingproxy.cache.storage;

import com.cachingproxy.model.CachedResponse;
import java.nio.file.Path;
import java.util.Optional;

/**
 * File-based persistent cache storage.
 *
 * Lưu trữ cache trên ổ đĩa để hỗ trợ xóa cache giữa các terminal qua lệnh CLI --clear-cache.
 * Xem hướng dẫn chi tiết tại Phase 3 trong GUIDE.md.
 */
public class FileCacheStorage implements CacheStorage<String, CachedResponse> {
    private final Path storageDirectory;

    public FileCacheStorage(String directoryPath) {
        this.storageDirectory = Path.of(directoryPath);
        // TODO: Tạo thư mục lưu trữ nếu chưa tồn tại
    }

    @Override
    public Optional<CachedResponse> read(String key) {
        // TODO: Tìm file tương ứng với key (ví dụ: băm SHA-256 của key làm tên file), đọc và deserialize CachedResponse
        throw new UnsupportedOperationException("TODO: Implement read");
    }

    @Override
    public void write(String key, CachedResponse value) {
        // TODO: Serialize và ghi CachedResponse ra file trong storageDirectory
        throw new UnsupportedOperationException("TODO: Implement write");
    }

    @Override
    public void delete(String key) {
        // TODO: Xóa file cache tương ứng với key nếu tồn tại
        throw new UnsupportedOperationException("TODO: Implement delete");
    }

    @Override
    public void clearAll() {
        // TODO: Xóa toàn bộ các file cache trong storageDirectory
        throw new UnsupportedOperationException("TODO: Implement clearAll");
    }

    @Override
    public int size() {
        // TODO: Đếm số lượng file cache hiện có trong thư mục
        return 0;
    }
}
