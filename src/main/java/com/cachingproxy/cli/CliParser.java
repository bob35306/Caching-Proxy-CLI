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
            String originUrl) {
    }

    public CliOptions parse(String[] args) {
        if (args == null || args.length == 0)
            throw new IllegalArgumentException("No arguments provided");
        boolean isClearCache = false;
        Integer port = null;
        String originUrl = null;

        for (int i = 0; i < args.length; i++) {
            if ("--clear-cache".equals(args[i])) {
                isClearCache = true;
            }
            if ("--port".equals(args[i])) {
                if (i + 1 < args.length) {
                    port = Integer.parseInt(args[++i]);
                    if (port < 1 || port > 65535) {
                        throw new IllegalArgumentException("Invalid port");
                    }
                } else
                    throw new IllegalArgumentException("Missing value for port");
            }
            if ("--origin".equals(args[i])) {
                if (i + 1 < args.length) {
                    originUrl = args[++i].trim();
                    if (!originUrl.startsWith("http://") && !originUrl.startsWith("https://")) {
                        throw new IllegalArgumentException("Origin URL must start with http:// or https://");
                    }
                } else
                    throw new IllegalArgumentException("Missing value for URL");
            }
        }

        if (isClearCache)
            return new CliOptions(true, port, null);

        if (port == null || originUrl == null)
            throw new IllegalArgumentException("Both port and URL are required");

        return new CliOptions(false, port, originUrl);

    }
}
