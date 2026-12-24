package com.changeimpact.service;

import com.changeimpact.api.dto.AnalyzeRequest;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;

@Service
public class FileReaderService {

    public String readContent(AnalyzeRequest request) {
        if (request == null || (!hasText(request.content()) && !hasText(request.filePath()))) {
            throw new IllegalArgumentException("Either 'content' or 'filePath' must be provided.");
        }

        if (hasText(request.content())) {
            return request.content();
        }

        Path path = resolvePath(request.filePath().trim());
        if (!Files.exists(path) || !Files.isRegularFile(path)) {
            throw new IllegalArgumentException("Path does not exist or is not a regular file: " + path);
        }

        try {
            return Files.readString(path, StandardCharsets.UTF_8);
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to read file: " + path, ex);
        }
    }

    private Path resolvePath(String rawPath) {
        try {
            Path raw = Path.of(rawPath);
            for (Path segment : raw) {
                if ("..".equals(segment.toString())) {
                    throw new IllegalArgumentException("Path traversal ('..') is not allowed: " + rawPath);
                }
            }
            return raw.normalize();
        } catch (InvalidPathException ex) {
            throw new IllegalArgumentException("Invalid file path: " + rawPath, ex);
        }
    }

    private static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
