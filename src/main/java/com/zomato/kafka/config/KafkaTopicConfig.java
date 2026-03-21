package com.zomato.kafka.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

/**
 * Auto-creates all Zomato order Kafka topics on startup.
 */
@Configuration
public class KafkaTopicConfig {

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

    @Bean
    public NewTopic orderPlacedTopic() {
        return TopicBuilder.name(orderPlacedTopic)
                .partitions(3)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic orderConfirmedTopic() {
        return TopicBuilder.name(orderConfirmedTopic)
                .partitions(3)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic orderPreparingTopic() {
        return TopicBuilder.name(orderPreparingTopic)
                .partitions(3)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic orderOutForDeliveryTopic() {
        return TopicBuilder.name(orderOutForDeliveryTopic)
                .partitions(3)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic orderDeliveredTopic() {
        return TopicBuilder.name(orderDeliveredTopic)
                .partitions(3)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic orderCancelledTopic() {
        return TopicBuilder.name(orderCancelledTopic)
                .partitions(3)
                .replicas(1)
                .build();
    }
}
