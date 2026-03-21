package com.zomato.kafka.service;

import com.zomato.kafka.model.Order;
import com.zomato.kafka.model.OrderStatus;
import com.zomato.kafka.producer.OrderProducer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Core business logic for Zomato order lifecycle.
 * In-memory store used (replace with DB in production).
 */
@Service
public class OrderService {

    private static final Logger log = LoggerFactory.getLogger(OrderService.class);

    // In-memory order store (orderId -> Order)
    private final Map<String, Order> orderStore = new ConcurrentHashMap<>();

    @Autowired
    private OrderProducer orderProducer;

    // -------------------------------------------------------
    // Place a new order
    // -------------------------------------------------------
    public Order placeOrder(Order order) {
        String orderId = "ZOM-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        order.setOrderId(orderId);
        order.setStatus(OrderStatus.PLACED);
        order.setOrderTime(LocalDateTime.now());
        order.setUpdatedAt(LocalDateTime.now());

        orderStore.put(orderId, order);

        log.info("🛒 Order placed: {}", orderId);
        orderProducer.publishOrderPlaced(order);

        return order;
    }

    // -------------------------------------------------------
    // Restaurant confirms order
    // -------------------------------------------------------
    public Order confirmOrder(String orderId) {
        Order order = getOrderOrThrow(orderId);
        order.setStatus(OrderStatus.CONFIRMED);
        order.setUpdatedAt(LocalDateTime.now());

        log.info("✅ Order confirmed: {}", orderId);
        orderProducer.publishOrderConfirmed(order);
        return order;
    }

    // -------------------------------------------------------
    // Restaurant starts preparing
    // -------------------------------------------------------
    public Order startPreparing(String orderId) {
        Order order = getOrderOrThrow(orderId);
        order.setStatus(OrderStatus.PREPARING);
        order.setUpdatedAt(LocalDateTime.now());

        log.info("🍳 Order being prepared: {}", orderId);
        orderProducer.publishOrderPreparing(order);
        return order;
    }

    // -------------------------------------------------------
    // Delivery partner picks up order
    // -------------------------------------------------------
    public Order outForDelivery(String orderId) {
        Order order = getOrderOrThrow(orderId);
        order.setStatus(OrderStatus.OUT_FOR_DELIVERY);
        order.setUpdatedAt(LocalDateTime.now());

        log.info("🚴 Order out for delivery: {}", orderId);
        orderProducer.publishOutForDelivery(order);
        return order;
    }

    // -------------------------------------------------------
    // Mark order as delivered
    // -------------------------------------------------------
    public Order deliverOrder(String orderId) {
        Order order = getOrderOrThrow(orderId);
        order.setStatus(OrderStatus.DELIVERED);
        order.setUpdatedAt(LocalDateTime.now());

        log.info("🎉 Order delivered: {}", orderId);
        orderProducer.publishOrderDelivered(order);
        return order;
    }

    // -------------------------------------------------------
    // Cancel order
    // -------------------------------------------------------
    public Order cancelOrder(String orderId, String reason) {
        Order order = getOrderOrThrow(orderId);

        if (order.getStatus() == OrderStatus.DELIVERED) {
            throw new IllegalStateException("Cannot cancel a delivered order.");
        }

        order.setStatus(OrderStatus.CANCELLED);
        order.setRemarks(reason);
        order.setUpdatedAt(LocalDateTime.now());

        log.info("❌ Order cancelled: {} | reason: {}", orderId, reason);
        orderProducer.publishOrderCancelled(order);
        return order;
    }

    // -------------------------------------------------------
    // Get single order
    // -------------------------------------------------------
    public Order getOrder(String orderId) {
        return getOrderOrThrow(orderId);
    }

    // -------------------------------------------------------
    // Get all orders
    // -------------------------------------------------------
    public Collection<Order> getAllOrders() {
        return orderStore.values();
    }

    // -------------------------------------------------------
    // Helper
    // -------------------------------------------------------
    private Order getOrderOrThrow(String orderId) {
        Order order = orderStore.get(orderId);
        if (order == null) {
            throw new RuntimeException("Order not found: " + orderId);
        }
        return order;
    }
}
