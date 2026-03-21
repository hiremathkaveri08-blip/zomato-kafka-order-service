package com.zomato.kafka.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Kafka event wrapping an Order with event metadata.
 */
public class OrderEvent implements Serializable {

    private static final long serialVersionUID = 1L;

    private String eventId;
    private String eventType;   // ORDER_PLACED, ORDER_CONFIRMED, etc.
    private Order order;
    private String source;      // which service published this

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime eventTime;

    public OrderEvent() {}

    public OrderEvent(String eventId, String eventType, Order order, String source) {
        this.eventId = eventId;
        this.eventType = eventType;
        this.order = order;
        this.source = source;
        this.eventTime = LocalDateTime.now();
    }

    // ---------- Getters & Setters ----------

    public String getEventId() { return eventId; }
    public void setEventId(String eventId) { this.eventId = eventId; }

    public String getEventType() { return eventType; }
    public void setEventType(String eventType) { this.eventType = eventType; }

    public Order getOrder() { return order; }
    public void setOrder(Order order) { this.order = order; }

    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }

    public LocalDateTime getEventTime() { return eventTime; }
    public void setEventTime(LocalDateTime eventTime) { this.eventTime = eventTime; }

    @Override
    public String toString() {
        return "OrderEvent{" +
                "eventId='" + eventId + '\'' +
                ", eventType='" + eventType + '\'' +
                ", orderId='" + (order != null ? order.getOrderId() : "null") + '\'' +
                ", eventTime=" + eventTime +
                '}';
    }
}
