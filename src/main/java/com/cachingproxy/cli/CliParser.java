package com.cachingproxy.cli;

/**
 * Phân tích đối số dòng lệnh (args[]) thành Command tương ứng.
 */
public class CliParser {

    public Command parse(String[] args) {
        // TODO: Duyệt qua mảng args[]:
        // - Nếu có "--clear-cache" -> trả về new ClearCacheCommand()
        // - Nếu có "--port <number>" và "--origin <url>" -> trả về new StartServerCommand(...)
        // - Nếu thiếu hoặc sai cú pháp -> ném ra IllegalArgumentException kèm thông báo
        throw new UnsupportedOperationException("TODO: Implement parse in CliParser");
    }
}
