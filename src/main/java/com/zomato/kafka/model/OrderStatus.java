package com.zomato.kafka.model;

/**
 * Lifecycle states of a Zomato order.
 */
public enum OrderStatus {

    PLACED,             // Customer placed the order
    CONFIRMED,          // Restaurant confirmed
    PREPARING,          // Restaurant is preparing food
    OUT_FOR_DELIVERY,   // Delivery partner picked up
    DELIVERED,          // Order delivered to customer
    CANCELLED           // Order cancelled
}
