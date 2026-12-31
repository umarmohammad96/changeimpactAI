package com.changeimpact.graph;

/**
 * Immutable node representing a Java class or method discovered during AST parsing.
 */
public record DependencyNode(
        String id,
        String className,
        String methodName,
        String filePath
) {
    public DependencyNode {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("DependencyNode id must not be null or blank.");
        }
    }
}
