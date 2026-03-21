package com.zomato.kafka;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * ╔══════════════════════════════════════════════════╗
 * ║   ZOMATO KAFKA ORDER SERVICE                    ║
 * ║   Java 8 + kafka_2.12-3.2.3                     ║
 * ║   Spring Boot 2.7.x + Spring Kafka              ║
 * ╚══════════════════════════════════════════════════╝
 *
 * How to run:
 *   1. Start Zookeeper:  bin/zookeeper-server-start.sh config/zookeeper.properties
 *   2. Start Kafka:      bin/kafka-server-start.sh config/server.properties
 *   3. Run JAR:          java -jar zomato-kafka-order-service-1.0.0.jar
 *   4. API base URL:     http://localhost:8080/api/orders
 */
@SpringBootApplication
public class ZomatoKafkaOrderServiceApplication {

    private static final Logger log = LoggerFactory.getLogger(ZomatoKafkaOrderServiceApplication.class);

    public static void main(String[] args) {
        SpringApplication.run(ZomatoKafkaOrderServiceApplication.class, args);
        log.info("=================================================");
        log.info("  Zomato Kafka Order Service STARTED");
        log.info("  API: http://localhost:8080/api/orders");
        log.info("  Quick demo: POST http://localhost:8080/api/orders/demo");
        log.info("  Full flow:  POST http://localhost:8080/api/orders/demo/full-flow");
        log.info("=================================================");
    }
}
