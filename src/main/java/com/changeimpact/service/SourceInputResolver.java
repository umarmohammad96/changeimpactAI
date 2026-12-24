package com.changeimpact.service;

import com.changeimpact.api.dto.AnalyzeRequest;
import com.changeimpact.config.ChangeImpactProperties;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Resolves raw diff/code text or a sandboxed local file path into a bounded {@link SourceInput}.
 */
@Component
public class SourceInputResolver {

    private final Path allowedBaseDir;
    private final int maxInputChars;

    public SourceInputResolver(ChangeImpactProperties properties) {
        this.allowedBaseDir = properties.allowedBaseDir().toAbsolutePath().normalize();
        this.maxInputChars = properties.maxInputChars();
    }

    public SourceInput resolve(AnalyzeRequest request) {
        String context = hasText(request.context()) ? request.context().trim() : "None provided";

        if (hasText(request.diff())) {
            String label = hasText(request.sourceLabel()) ? request.sourceLabel().trim() : "inline-diff";
            return bounded(label, "DIFF", request.diff(), context);
        }

        if (hasText(request.sourceCode())) {
            String label = hasText(request.sourceLabel()) ? request.sourceLabel().trim() : "inline-source";
            return bounded(label, "SOURCE_CODE", request.sourceCode(), context);
        }

        if (hasText(request.filePath())) {
            Path resolved = resolveSandboxedPath(request.filePath().trim());
            String content = readFile(resolved);
            String label = hasText(request.sourceLabel())
                    ? request.sourceLabel().trim()
                    : allowedBaseDir.relativize(resolved).toString();
            return bounded(label, "LOCAL_FILE", content, context);
        }

        throw new IllegalArgumentException("Provide exactly one of 'diff', 'sourceCode', or 'filePath'");
    }

    private Path resolveSandboxedPath(String rawPath) {
        Path candidate = allowedBaseDir.resolve(rawPath).toAbsolutePath().normalize();
        if (!candidate.startsWith(allowedBaseDir)) {
            throw new IllegalArgumentException("filePath must stay within the configured allowed-base-dir");
        }
        if (!Files.exists(candidate) || !Files.isRegularFile(candidate)) {
            throw new IllegalArgumentException("filePath does not exist or is not a regular file");
        }
        return candidate;
    }

    private String readFile(Path path) {
        try {
            long sizeBytes = Files.size(path);
            if (sizeBytes > maxInputChars * 4L) {
                throw new IllegalArgumentException("File exceeds maximum allowed size for Stage 0 analysis");
            }
            return Files.readString(path, StandardCharsets.UTF_8);
        } catch (IOException ex) {
            throw new IllegalArgumentException("Failed to read file: " + path.getFileName(), ex);
        }
    }

    private SourceInput bounded(String label, String sourceType, String content, String context) {
        if (content.length() > maxInputChars) {
            throw new IllegalArgumentException(
                    "Input exceeds maxInputChars limit of " + maxInputChars + " characters"
            );
        }
        return new SourceInput(label, sourceType, content, context);
    }

    private static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
