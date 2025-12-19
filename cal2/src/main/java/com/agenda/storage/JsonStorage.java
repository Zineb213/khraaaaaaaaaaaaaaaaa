package com.agenda.storage;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Minimal helper to read/write JSON files as raw text.
 * Higher-level parsing/serialization is implemented in model classes.
 */
public final class JsonStorage {
    private JsonStorage() {}

    public static String readRaw(String relativePath) throws IOException {
        Path p = ensureFile(relativePath);
        return Files.readString(p, StandardCharsets.UTF_8);
    }

    public static void writeRaw(String relativePath, String content) throws IOException {
        Path p = ensureFile(relativePath);
        Files.writeString(p, content, StandardCharsets.UTF_8);
    }

    private static Path ensureFile(String relativePath) throws IOException {
        Path p = Paths.get(relativePath);
        if (!Files.exists(p)) {
            // create parent directories if needed
            if (p.getParent() != null && !Files.exists(p.getParent())) {
                Files.createDirectories(p.getParent());
            }
            Files.writeString(p, "[]", StandardCharsets.UTF_8);
        }
        return p;
    }
}
