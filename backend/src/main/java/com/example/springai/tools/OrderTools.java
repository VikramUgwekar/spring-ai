package com.example.springai.tools;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * Use case: tool (function) calling. Spring AI turns every {@code @Tool} method into a schema the
 * model can invoke; the framework executes the call and feeds the result back into the conversation.
 */
@Component
public class OrderTools {

    private static final Map<String, Order> ORDERS = Map.of(
            "A-1001", new Order("A-1001", "SHIPPED", LocalDate.of(2026, 3, 14), List.of("Keyboard", "Mouse")),
            "A-1002", new Order("A-1002", "PROCESSING", LocalDate.of(2026, 3, 21), List.of("Monitor")),
            "A-1003", new Order("A-1003", "CANCELLED", null, List.of("Docking station")));

    @Tool(description = "Look up the status, delivery date and items of a customer order by its id")
    Order getOrder(@ToolParam(description = "Order id, for example A-1001") String orderId) {
        Order order = ORDERS.get(orderId.trim().toUpperCase());
        if (order == null) {
            throw new IllegalArgumentException("Unknown order id: " + orderId);
        }
        return order;
    }

    @Tool(description = "List the ids of all known orders")
    List<String> listOrderIds() {
        return ORDERS.keySet().stream().sorted().toList();
    }

    @Tool(description = "Return today's date, use it whenever the user asks about relative dates")
    LocalDate today() {
        return LocalDate.now();
    }

    public record Order(String id, String status, LocalDate expectedDelivery, List<String> items) {
    }
}
