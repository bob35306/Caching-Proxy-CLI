package com.cachingproxy.cli;

import com.cachingproxy.model.ProxyConfig;

/**
 * Parses command-line arguments into executable Command instances.
 */
public class CliParser {

    public Command parse(String[] args) {
        if (args == null || args.length == 0) {
            throw new IllegalArgumentException("No arguments provided.");
        }

        Integer port = null;
        String origin = null;
        boolean clearCache = false;

        for (int i = 0; i < args.length; i++) {
            String arg = args[i];
            if ("--clear-cache".equalsIgnoreCase(arg)) {
                clearCache = true;
            } else if ("--port".equalsIgnoreCase(arg)) {
                if (i + 1 < args.length) {
                    try {
                        port = Integer.parseInt(args[++i]);
                    } catch (NumberFormatException e) {
                        throw new IllegalArgumentException("Port must be a valid integer.");
                    }
                } else {
                    throw new IllegalArgumentException("Missing value for --port.");
                }
            } else if ("--origin".equalsIgnoreCase(arg)) {
                if (i + 1 < args.length) {
                    origin = args[++i];
                } else {
                    throw new IllegalArgumentException("Missing value for --origin.");
                }
            }
        }

        if (clearCache) {
            return new ClearCacheCommand();
        }

        if (port == null || origin == null) {
            throw new IllegalArgumentException("Both --port and --origin are required to start the server.");
        }

        return new StartServerCommand(new ProxyConfig(port, origin));
    }
}
