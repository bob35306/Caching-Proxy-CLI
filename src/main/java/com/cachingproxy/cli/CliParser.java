package com.cachingproxy.cli;

/**
 * Đọc và phân tích các tham số dòng lệnh (CLI arguments).
 */
public class CliParser {

    /**
     * Chứa kết quả sau khi parse tham số dòng lệnh.
     */
    public record CliOptions(
        boolean isClearCache,
        Integer port,
        String originUrl
    ) {}

    public CliOptions parse(String[] args) {
        // TODO: 1. Kiểm tra args != null và args.length > 0
        // TODO: 2. Duyệt qua mảng args[]:
        //          - Nếu gặp "--clear-cache" -> đặt isClearCache = true
        //          - Nếu gặp "--port" -> lấy số ở phần tử kế tiếp
        //          - Nếu gặp "--origin" -> lấy url ở phần tử kế tiếp
        // TODO: 3. Kiểm tra tính hợp lệ:
        //          - Nếu là lệnh chạy server, bắt buộc phải có cả --port và --origin
        //          - Nếu thiếu hoặc sai, ném ra IllegalArgumentException kèm thông báo
        // TODO: 4. Trả về new CliOptions(...)
        throw new UnsupportedOperationException("TODO: Implement parse()");
    }
}
