package com.zomato.kafka.controller;

import com.zomato.kafka.model.Order;
import com.zomato.kafka.model.OrderItem;
import com.zomato.kafka.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

/**
 * REST Controller — exposes Zomato order endpoints.
 *
 * Base URL: http://localhost:8080/api/orders
 */
@RestController
@RequestMapping("/api/orders")
public class OrderController {

    @Autowired
    private OrderService orderService;

    // -------------------------------------------------------
    // POST /api/orders  — Place a new order
    // -------------------------------------------------------
    @PostMapping
    public ResponseEntity<Order> placeOrder(@RequestBody Order order) {
        Order placed = orderService.placeOrder(order);
        return ResponseEntity.status(HttpStatus.CREATED).body(placed);
    }

    // -------------------------------------------------------
    // GET /api/orders  — Get all orders
    // -------------------------------------------------------
    @GetMapping
    public ResponseEntity<Collection<Order>> getAllOrders() {
        return ResponseEntity.ok(orderService.getAllOrders());
    }

    // -------------------------------------------------------
    // GET /api/orders/{orderId}  — Get specific order
    // -------------------------------------------------------
    @GetMapping("/{orderId}")
    public ResponseEntity<Order> getOrder(@PathVariable String orderId) {
        return ResponseEntity.ok(orderService.getOrder(orderId));
    }

    // -------------------------------------------------------
    // PUT /api/orders/{orderId}/confirm
    // -------------------------------------------------------
    @PutMapping("/{orderId}/confirm")
    public ResponseEntity<Order> confirmOrder(@PathVariable String orderId) {
        return ResponseEntity.ok(orderService.confirmOrder(orderId));
    }

    // -------------------------------------------------------
    // PUT /api/orders/{orderId}/prepare
    // -------------------------------------------------------
    @PutMapping("/{orderId}/prepare")
    public ResponseEntity<Order> prepareOrder(@PathVariable String orderId) {
        return ResponseEntity.ok(orderService.startPreparing(orderId));
    }

    // -------------------------------------------------------
    // PUT /api/orders/{orderId}/dispatch
    // -------------------------------------------------------
    @PutMapping("/{orderId}/dispatch")
    public ResponseEntity<Order> dispatchOrder(@PathVariable String orderId) {
        return ResponseEntity.ok(orderService.outForDelivery(orderId));
    }

    // -------------------------------------------------------
    // PUT /api/orders/{orderId}/deliver
    // -------------------------------------------------------
    @PutMapping("/{orderId}/deliver")
    public ResponseEntity<Order> deliverOrder(@PathVariable String orderId) {
        return ResponseEntity.ok(orderService.deliverOrder(orderId));
    }

    // -------------------------------------------------------
    // PUT /api/orders/{orderId}/cancel
    // -------------------------------------------------------
    @PutMapping("/{orderId}/cancel")
    public ResponseEntity<Order> cancelOrder(
            @PathVariable String orderId,
            @RequestParam(defaultValue = "Customer requested cancellation") String reason) {
        return ResponseEntity.ok(orderService.cancelOrder(orderId, reason));
    }

    // -------------------------------------------------------
    // POST /api/orders/demo  — Create a sample order instantly
    // -------------------------------------------------------
    @PostMapping("/demo")
    public ResponseEntity<Order> placeDemo() {
        List<OrderItem> items = new ArrayList<>();
        items.add(new OrderItem("ITEM-001", "Butter Chicken", 2, 320.0, "Extra gravy"));
        items.add(new OrderItem("ITEM-002", "Garlic Naan", 4, 45.0, ""));
        items.add(new OrderItem("ITEM-003", "Mango Lassi", 2, 80.0, ""));

        double total = items.stream().mapToDouble(OrderItem::getSubtotal).sum();

        Order order = new Order(
                null,
                "CUST-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase(),
                "Rahul Sharma",
                "+91-9876543210",
                "Flat 404, Koramangala, Bangalore - 560034",
                "REST-001",
                "Punjab Grill",
                items,
                total,
                "ONLINE"
        );

        Order placed = orderService.placeOrder(order);
        return ResponseEntity.status(HttpStatus.CREATED).body(placed);
    }

    // -------------------------------------------------------
    // POST /api/orders/demo/full-flow — Run complete order lifecycle
    // -------------------------------------------------------
    @PostMapping("/demo/full-flow")
    public ResponseEntity<Map<String, Object>> runFullFlow() throws InterruptedException {
        // Place order
        List<OrderItem> items = new ArrayList<>();
        items.add(new OrderItem("ITEM-010", "Masala Dosa", 1, 150.0, "Crispy"));
        items.add(new OrderItem("ITEM-011", "Filter Coffee", 2, 60.0, ""));

        Order order = new Order(
                null,
                "CUST-DEMO",
                "Priya Patel",
                "+91-9000000001",
                "12, HSR Layout, Bangalore",
                "REST-002",
                "Saravana Bhavan",
                items,
                270.0,
                "COD"
        );

        Order placed = orderService.placeOrder(order);
        String id = placed.getOrderId();

        Thread.sleep(500);
        orderService.confirmOrder(id);
        Thread.sleep(500);
        orderService.startPreparing(id);
        Thread.sleep(500);
        orderService.outForDelivery(id);
        Thread.sleep(500);
        Order delivered = orderService.deliverOrder(id);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("message", "Full order lifecycle completed!");
        result.put("orderId", id);
        result.put("finalStatus", delivered.getStatus());
        result.put("customer", delivered.getCustomerName());
        result.put("totalAmount", "₹" + delivered.getTotalAmount());

        return ResponseEntity.ok(result);
    }
}
