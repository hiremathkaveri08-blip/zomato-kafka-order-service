package com.zomato.kafka.consumer;

import com.zomato.kafka.model.OrderEvent;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Service;

/**
 * Kafka Consumer - listens on all Zomato order topics and
 * simulates downstream services (notification, analytics, etc.)
 */
@Service
public class OrderConsumer {

    private static final Logger log = LoggerFactory.getLogger(OrderConsumer.class);

    // -------------------------------------------------------
    // Listen: ORDER PLACED
    // -------------------------------------------------------
    @KafkaListener(
            topics = "${zomato.kafka.topic.order-placed}",
            groupId = "zomato-order-group",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void consumeOrderPlaced(
            ConsumerRecord<String, OrderEvent> record,
            @Header(KafkaHeaders.RECEIVED_PARTITION_ID) int partition,
            @Header(KafkaHeaders.OFFSET) long offset) {

        OrderEvent event = record.value();
        log.info("📥 [ORDER_PLACED] orderId={} | customer={} | restaurant={} | amount=₹{} | partition={} | offset={}",
                event.getOrder().getOrderId(),
                event.getOrder().getCustomerName(),
                event.getOrder().getRestaurantName(),
                event.getOrder().getTotalAmount(),
                partition, offset);

        // Simulate: Send confirmation SMS / push notification
        simulateNotification(event, "Your order has been placed successfully! 🍔");
    }

    // -------------------------------------------------------
    // Listen: ORDER CONFIRMED
    // -------------------------------------------------------
    @KafkaListener(
            topics = "${zomato.kafka.topic.order-confirmed}",
            groupId = "zomato-order-group"
    )
    public void consumeOrderConfirmed(ConsumerRecord<String, OrderEvent> record) {
        OrderEvent event = record.value();
        log.info("📥 [ORDER_CONFIRMED] orderId={} | restaurant={}",
                event.getOrder().getOrderId(),
                event.getOrder().getRestaurantName());

        simulateNotification(event, "Restaurant confirmed your order! 🙌");
    }

    // -------------------------------------------------------
    // Listen: ORDER PREPARING
    // -------------------------------------------------------
    @KafkaListener(
            topics = "${zomato.kafka.topic.order-preparing}",
            groupId = "zomato-order-group"
    )
    public void consumeOrderPreparing(ConsumerRecord<String, OrderEvent> record) {
        OrderEvent event = record.value();
        log.info("📥 [ORDER_PREPARING] orderId={} | chef is cooking!",
                event.getOrder().getOrderId());

        simulateNotification(event, "Your food is being prepared! 🍳");
    }

    // -------------------------------------------------------
    // Listen: OUT FOR DELIVERY
    // -------------------------------------------------------
    @KafkaListener(
            topics = "${zomato.kafka.topic.order-out-for-delivery}",
            groupId = "zomato-order-group"
    )
    public void consumeOutForDelivery(ConsumerRecord<String, OrderEvent> record) {
        OrderEvent event = record.value();
        log.info("📥 [OUT_FOR_DELIVERY] orderId={} | on the way to {}",
                event.getOrder().getOrderId(),
                event.getOrder().getDeliveryAddress());

        simulateNotification(event, "Your order is out for delivery! 🚴");
    }
////////////////////////////////////////////////////////////////////////////////////
/// For Git changes
/// 
/// 
/// 
/// 
/// 
/// 
    // -------------------------------------------------------
    // Listen: ORDER DELIVERED
    // -------------------------------------------------------
    @KafkaListener(
            topics = "${zomato.kafka.topic.order-delivered}",
            groupId = "zomato-order-group"
    )
    public void consumeOrderDelivered(ConsumerRecord<String, OrderEvent> record) {
        OrderEvent event = record.value();
        log.info("📥 [ORDER_DELIVERED] orderId={} | DELIVERED to {}",
                event.getOrder().getOrderId(),
                event.getOrder().getCustomerName());

        simulateNotification(event, "Order delivered! Enjoy your meal 😋 Please rate us.");
    }

    // -------------------------------------------------------
    // Listen: ORDER CANCELLED
    // -------------------------------------------------------
    @KafkaListener(
            topics = "${zomato.kafka.topic.order-cancelled}",
            groupId = "zomato-order-group"
    )
    public void consumeOrderCancelled(ConsumerRecord<String, OrderEvent> record) {
        OrderEvent event = record.value();
        log.info("📥 [ORDER_CANCELLED] orderId={} | reason={}",
                event.getOrder().getOrderId(),
                event.getOrder().getRemarks());

        simulateNotification(event, "Your order has been cancelled. Refund will be processed shortly.");
    }

    // -------------------------------------------------------
    // Helper: Simulate notification dispatch
    // -------------------------------------------------------
    private void simulateNotification(OrderEvent event, String message) {
        log.info("📲 [NOTIFICATION] -> {} ({}): {}",
                event.getOrder().getCustomerName(),
                event.getOrder().getCustomerPhone(),
                message);
    }
}
