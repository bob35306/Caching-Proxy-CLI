package com.cachingproxy;

import com.cachingproxy.cli.CliParser;
import com.cachingproxy.cli.Command;

/**
 * Điểm khởi đầu của chương trình CLI.
 */
public class Main {
    public static void main(String[] args) {
        // TODO: 1. Khởi tạo CliParser
        // TODO: 2. Gọi parser.parse(args) để lấy ra Command tương ứng
        // TODO: 3. Gọi command.execute()
        // TODO: 4. Bắt và xử lý ngoại lệ (in hướng dẫn sử dụng nếu args không hợp lệ)
    }

    public static void printHelp() {
        System.out.println("Usage:");
        System.out.println("  caching-proxy --port <number> --origin <url>");
        System.out.println("  caching-proxy --clear-cache");
    }
}
