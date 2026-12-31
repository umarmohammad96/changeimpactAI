package com.changeimpact.api;

import org.junit.jupiter.api.Test;

import com.changeimpact.graph.DependencyGraph;
import com.changeimpact.graph.DependencyNode;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class DependencyGraphTest {

    @Test
    void tracksReverseCallEdgesAndGuardsEdgeCases() {
        DependencyGraph graph = new DependencyGraph();

        // 1. Register three nodes in a typical Spring Boot call chain:
        // OrderController#createOrder -> OrderService#placeOrder ->
        // InventoryService#reserveInventory
        DependencyNode controller = new DependencyNode(
                "com.acme.OrderController#createOrder",
                "com.acme.OrderController",
                "createOrder",
                "src/main/java/com/acme/OrderController.java");
        DependencyNode service = new DependencyNode(
                "com.acme.OrderService#placeOrder",
                "com.acme.OrderService",
                "placeOrder",
                "src/main/java/com/acme/OrderService.java");
        DependencyNode inventory = new DependencyNode(
                "com.acme.InventoryService#reserveInventory",
                "com.acme.InventoryService",
                "reserveInventory",
                "src/main/java/com/acme/InventoryService.java");

        graph.addNode(controller);
        graph.addNode(service);
        graph.addNode(inventory);

        // 2. Wire forward calls (caller -> callee). Internally stored as callee ->
        // callers.
        graph.addCallEdge(controller.id(), service.id());
        graph.addCallEdge(service.id(), inventory.id());

        // Self-loop and blank edge should be silently ignored
        graph.addCallEdge(inventory.id(), inventory.id());
        graph.addCallEdge("  ", inventory.id());

        // 3. Verify reverse lookup: who directly calls reserveInventory?
        Set<String> inventoryCallers = graph.getDirectCallers(inventory.id());
        assertEquals(Set.of(service.id()), inventoryCallers);

        // 4. Verify immutability: external code cannot mutate internal graph state
        assertThrows(UnsupportedOperationException.class, () -> inventoryCallers.add("fake#caller"));

        // 5. Verify unknown callee returns empty set (never null)
        assertTrue(graph.getDirectCallers("com.acme.Unknown#method").isEmpty());
    }
}
