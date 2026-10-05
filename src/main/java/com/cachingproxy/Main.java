package com.cachingproxy;

import com.cachingproxy.cli.CliParser;
import com.cachingproxy.cli.Command;

/**
 * Main entry point for the Caching Proxy CLI application.
 */
public class Main {
    public static void main(String[] args) {
        try {
            CliParser parser = new CliParser();
            Command command = parser.parse(args);
            command.execute();
        } catch (IllegalArgumentException e) {
            System.err.println("Error: " + e.getMessage());
            printHelp();
            System.exit(1);
        } catch (InterruptedException e) {
            System.out.println("\nServer shutting down...");
            Thread.currentThread().interrupt();
        } catch (Exception e) {
            System.err.println("Execution failed: " + e.getMessage());
            e.printStackTrace();
            System.exit(2);
        }
    }

    private static void printHelp() {
        System.out.println();
        System.out.println("Usage:");
        System.out.println("  caching-proxy --port <number> --origin <url>");
        System.out.println("  caching-proxy --clear-cache");
        System.out.println();
        System.out.println("Example:");
        System.out.println("  caching-proxy --port 3000 --origin http://dummyjson.com");
    }
}
