package com.changeimpact.graph;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * In-memory dependency graph storing discovered Java symbols and reverse edges
 * (calleeId -> callerIds) for O(V + E) reverse BFS impact traversal.
 */
public class DependencyGraph {

    private final Map<String, DependencyNode> nodes = new LinkedHashMap<>();
    private final Map<String, Set<String>> reverseEdges = new LinkedHashMap<>();

    public void addNode(DependencyNode node) {
        if (node == null) {
            throw new IllegalArgumentException("DependencyNode must not be null.");
        }
        nodes.put(node.id(), node);
    }

    public void addCallEdge(String callerId, String calleeId) {
        if (!hasText(callerId) || !hasText(calleeId) || callerId.equals(calleeId)) {
            return;
        }
        reverseEdges.computeIfAbsent(calleeId, ignored -> new LinkedHashSet<>()).add(callerId);
    }

    public Optional<DependencyNode> getNode(String id) {
        if (!hasText(id)) {
            return Optional.empty();
        }
        return Optional.ofNullable(nodes.get(id));
    }

    public Set<String> getDirectCallers(String calleeId) {
        if (!hasText(calleeId)) {
            return Set.of();
        }
        Set<String> callers = reverseEdges.get(calleeId);
        if (callers == null || callers.isEmpty()) {
            return Set.of();
        }
        return Collections.unmodifiableSet(new LinkedHashSet<>(callers));
    }

    public Collection<DependencyNode> getAllNodes() {
        return Collections.unmodifiableCollection(nodes.values());
    }

    private static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
