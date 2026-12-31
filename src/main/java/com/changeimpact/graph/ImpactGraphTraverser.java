package com.changeimpact.graph;

import org.springframework.stereotype.Component;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Queue;
import java.util.Set;

/**
 * Traverses a {@link DependencyGraph} in reverse (callee -> callers) using
 * iterative Breadth-First Search up to a bounded depth.
 */
@Component
public class ImpactGraphTraverser {

    public List<ImpactedNode> findImpactedCallers(DependencyGraph graph, String startNodeId, int maxDepth) {
        if (graph == null) {
            throw new IllegalArgumentException("DependencyGraph must not be null.");
        }
        if (startNodeId == null || startNodeId.isBlank() || maxDepth <= 0) {
            return List.of();
        }

        Queue<NodeDepth> queue = new ArrayDeque<>();
        Set<String> visited = new HashSet<>();
        List<ImpactedNode> impacted = new ArrayList<>();

        queue.add(new NodeDepth(startNodeId, 0));
        visited.add(startNodeId);

        while (!queue.isEmpty()) {
            NodeDepth current = queue.poll();
            if (current.depth() >= maxDepth) {
                continue;
            }

            int nextDepth = current.depth() + 1;
            for (String callerId : graph.getDirectCallers(current.nodeId())) {
                if (visited.add(callerId)) {
                    queue.add(new NodeDepth(callerId, nextDepth));
                    impacted.add(new ImpactedNode(callerId, nextDepth, graph.getNode(callerId)));
                }
            }
        }

        return List.copyOf(impacted);
    }

    public record ImpactedNode(
            String nodeId,
            int depth,
            Optional<DependencyNode> node
    ) {
    }

    private record NodeDepth(String nodeId, int depth) {
    }
}
