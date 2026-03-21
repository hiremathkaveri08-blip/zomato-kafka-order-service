package com.zomato.kafka.producer;

import com.zomato.kafka.model.Order;
import com.zomato.kafka.model.OrderEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;
import org.springframework.util.concurrent.ListenableFuture;
import org.springframework.util.concurrent.ListenableFutureCallback;

import java.util.UUID;

/**
 * Kafka Producer - publishes order events to various Zomato topics.
 */
@Service
public class OrderProducer {

	private static final Logger log = LoggerFactory.getLogger(OrderProducer.class);

	@Value("${zomato.kafka.topic.order-placed}")
	private String orderPlacedTopic;

	@Value("${zomato.kafka.topic.order-confirmed}")
	private String orderConfirmedTopic;

	@Value("${zomato.kafka.topic.order-preparing}")
	private String orderPreparingTopic;

	@Value("${zomato.kafka.topic.order-out-for-delivery}")
	private String orderOutForDeliveryTopic;

	@Value("${zomato.kafka.topic.order-delivered}")
	private String orderDeliveredTopic;

	@Value("${zomato.kafka.topic.order-cancelled}")
	private String orderCancelledTopic;

	@Autowired
	private KafkaTemplate<String, OrderEvent> kafkaTemplate;

	// -------------------------------------------------------
	// Publish order-placed event
	// -------------------------------------------------------
	public void publishOrderPlaced(Order order) {
		OrderEvent event = new OrderEvent(UUID.randomUUID().toString(), "ORDER_PLACED", order, "order-service");
		sendEvent(orderPlacedTopic, order.getOrderId(), event);
	}

	// -------------------------------------------------------
	// Publish order-confirmed event
	// -------------------------------------------------------
	public void publishOrderConfirmed(Order order) {
		OrderEvent event = new OrderEvent(UUID.randomUUID().toString(), "ORDER_CONFIRMED", order, "restaurant-service");
		sendEvent(orderConfirmedTopic, order.getOrderId(), event);
	}

	// -------------------------------------------------------
	// Publish order-preparing event
	// -------------------------------------------------------
	public void publishOrderPreparing(Order order) {
		OrderEvent event = new OrderEvent(UUID.randomUUID().toString(), "ORDER_PREPARING", order, "restaurant-service");
		sendEvent(orderPreparingTopic, order.getOrderId(), event);
	}

	// -------------------------------------------------------
	// Publish out-for-delivery event
	// -------------------------------------------------------
	public void publishOutForDelivery(Order order) {
		OrderEvent event = new OrderEvent(UUID.randomUUID().toString(), "ORDER_OUT_FOR_DELIVERY", order,
				"delivery-service");
		sendEvent(orderOutForDeliveryTopic, order.getOrderId(), event);
	}

	// -------------------------------------------------------
	// Publish order-delivered event
	// -------------------------------------------------------
	public void publishOrderDelivered(Order order) {
		OrderEvent event = new OrderEvent(UUID.randomUUID().toString(), "ORDER_DELIVERED", order, "delivery-service");
		sendEvent(orderDeliveredTopic, order.getOrderId(), event);
	}

	// -------------------------------------------------------
	// Publish order-cancelled event
	// -------------------------------------------------------
	public void publishOrderCancelled(Order order) {
		OrderEvent event = new OrderEvent(UUID.randomUUID().toString(), "ORDER_CANCELLED", order, "order-service");
		sendEvent(orderCancelledTopic, order.getOrderId(), event);
	}

	// -------------------------------------------------------
	// Internal send with async callback
	// -------------------------------------------------------
	private void sendEvent(String topic, String key, OrderEvent event) {
		log.info(">>> Sending [{}] to topic [{}] | orderId={}", event.getEventType(), topic, key);

		ListenableFuture<SendResult<String, OrderEvent>> future = kafkaTemplate.send(topic, key, event);

		future.addCallback(new ListenableFutureCallback<SendResult<String, OrderEvent>>() {
			@Override
			public void onSuccess(SendResult<String, OrderEvent> result) {
				log.info("✅ Published [{}] | topic={} | partition={} | offset={}", event.getEventType(),
						result.getRecordMetadata().topic(), result.getRecordMetadata().partition(),
						result.getRecordMetadata().offset());
			}

			@Override
			public void onFailure(Throwable ex) {
				log.error("❌ Failed to publish [{}] | error={}", event.getEventType(), ex.getMessage());
			}
		});
	}
}
