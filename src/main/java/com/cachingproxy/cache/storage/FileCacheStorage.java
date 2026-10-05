package com.cachingproxy.cache.storage;

import com.cachingproxy.model.CachedResponse;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.Optional;

/**
 * File-based persistent cache storage, enabling cross-process cache clearing via CLI.
 */
public class FileCacheStorage implements CacheStorage<String, CachedResponse> {
    private final Path storageDirectory;

    public FileCacheStorage(String directoryPath) {
        this.storageDirectory = Path.of(directoryPath);
        try {
            Files.createDirectories(this.storageDirectory);
        } catch (IOException e) {
            System.err.println("Warning: Could not create cache directory: " + e.getMessage());
        }
    }

    @Override
    public Optional<CachedResponse> read(String key) {
        Path filePath = getFilePath(key);
        if (!Files.exists(filePath)) {
            return Optional.empty();
        }
        try (ObjectInputStream in = new ObjectInputStream(Files.newInputStream(filePath))) {
            return Optional.of((CachedResponse) in.readObject());
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    @Override
    public void write(String key, CachedResponse value) {
        Path filePath = getFilePath(key);
        try (ObjectOutputStream out = new ObjectOutputStream(Files.newOutputStream(filePath))) {
            out.writeObject(value);
        } catch (IOException e) {
            System.err.println("Failed to write cache entry to disk: " + e.getMessage());
        }
    }

    @Override
    public void delete(String key) {
        try {
            Files.deleteIfExists(getFilePath(key));
        } catch (IOException ignored) {}
    }

    @Override
    public void clearAll() {
        if (!Files.exists(storageDirectory)) return;
        try (var stream = Files.walk(storageDirectory)) {
            stream.filter(Files::isRegularFile).forEach(path -> {
                try {
                    Files.delete(path);
                } catch (IOException ignored) {}
            });
        } catch (IOException e) {
            System.err.println("Failed to clear cache files: " + e.getMessage());
        }
    }

    @Override
    public int size() {
        if (!Files.exists(storageDirectory)) return 0;
        try (var stream = Files.list(storageDirectory)) {
            return (int) stream.count();
        } catch (IOException e) {
            return 0;
        }
    }

    private Path getFilePath(String key) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(key.getBytes());
            String fileName = HexFormat.of().formatHex(hash) + ".cache";
            return storageDirectory.resolve(fileName);
        } catch (Exception e) {
            return storageDirectory.resolve(Math.abs(key.hashCode()) + ".cache");
        }
    }
}
