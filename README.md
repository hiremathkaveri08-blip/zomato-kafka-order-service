# 🍔 Zomato Kafka Order Service

A Spring Boot microservice simulating a **Zomato-like food order system** with **Apache Kafka** event streaming.

---

## 📋 Tech Stack

| Component        | Version          |
|-----------------|-----------------|
| Java            | 1.8             |
| Spring Boot     | 2.7.18          |
| Spring Kafka    | 2.9.x (bundled) |
| Apache Kafka    | kafka_2.12-3.2.3|
| Maven           | 3.x             |

---

## 🗂️ Project Structure

```
zomato-kafka-order-service/
├── src/main/java/com/zomato/kafka/
│   ├── ZomatoKafkaOrderServiceApplication.java  ← Main class
│   ├── config/
│   │   └── KafkaTopicConfig.java               ← Auto-creates topics
│   ├── model/
│   │   ├── Order.java
│   │   ├── OrderItem.java
│   │   ├── OrderEvent.java
│   │   └── OrderStatus.java (enum)
│   ├── producer/
│   │   └── OrderProducer.java                  ← Publishes events
│   ├── consumer/
│   │   └── OrderConsumer.java                  ← Listens to events
│   ├── service/
│   │   └── OrderService.java                   ← Business logic
│   └── controller/
│       └── OrderController.java                ← REST APIs
├── src/main/resources/
│   └── application.properties
└── pom.xml
```

---

## 🚀 Setup & Run

### Step 1: Start Kafka (kafka_2.12-3.2.3)

```bash
# Terminal 1 — Start Zookeeper
cd kafka_2.12-3.2.3
bin/zookeeper-server-start.sh config/zookeeper.properties

# Terminal 2 — Start Kafka Broker
bin/kafka-server-start.sh config/server.properties
```

> **Windows users:**
> ```
> bin\windows\zookeeper-server-start.bat config\zookeeper.properties
> bin\windows\kafka-server-start.bat config\server.properties
> ```

### Step 2: Import into STS (Spring Tool Suite)

1. Open **STS** → `File` → `Import` → `Maven` → `Existing Maven Projects`
2. Browse to the `zomato-kafka-order-service` folder
3. Click **Finish** — STS will download dependencies automatically
4. Right-click project → `Run As` → `Spring Boot App`

### Step 3: Or run the JAR directly

```bash
# Build the JAR
mvn clean package -DskipTests

# Run it
java -jar target/zomato-kafka-order-service-1.0.0.jar
```

---

## 📡 Kafka Topics Created Automatically

| Topic                            | Description                        |
|---------------------------------|------------------------------------|
| `zomato-order-placed`           | New order placed by customer       |
| `zomato-order-confirmed`        | Restaurant confirmed the order     |
| `zomato-order-preparing`        | Kitchen started cooking            |
| `zomato-order-out-for-delivery` | Delivery partner picked up         |
| `zomato-order-delivered`        | Order delivered to customer        |
| `zomato-order-cancelled`        | Order was cancelled                |

---

## 🌐 REST API Endpoints

Base URL: `http://localhost:8080/api/orders`

| Method | Endpoint                          | Description               |
|--------|----------------------------------|---------------------------|
| POST   | `/api/orders`                     | Place a new order         |
| GET    | `/api/orders`                     | Get all orders            |
| GET    | `/api/orders/{orderId}`           | Get specific order        |
| PUT    | `/api/orders/{orderId}/confirm`   | Confirm order             |
| PUT    | `/api/orders/{orderId}/prepare`   | Start preparing           |
| PUT    | `/api/orders/{orderId}/dispatch`  | Out for delivery          |
| PUT    | `/api/orders/{orderId}/deliver`   | Mark as delivered         |
| PUT    | `/api/orders/{orderId}/cancel`    | Cancel order              |
| POST   | `/api/orders/demo`                | Quick demo order          |
| POST   | `/api/orders/demo/full-flow`      | Run full lifecycle demo   |

---

## 🧪 Quick Test

### Option 1: Quick Demo (single click)
```bash
curl -X POST http://localhost:8080/api/orders/demo
```

### Option 2: Full lifecycle demo
```bash
curl -X POST http://localhost:8080/api/orders/demo/full-flow
```

### Option 3: Manual flow
```bash
# 1. Place order
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -d '{
    "customerId": "CUST-001",
    "customerName": "Amit Kumar",
    "customerPhone": "+91-9876543210",
    "deliveryAddress": "MG Road, Bangalore",
    "restaurantId": "REST-001",
    "restaurantName": "Barbeque Nation",
    "paymentMode": "ONLINE",
    "items": [
      {"itemId":"I1","itemName":"Paneer Tikka","quantity":2,"price":350.0,"customization":""},
      {"itemId":"I2","itemName":"Butter Naan","quantity":4,"price":50.0,"customization":""}
    ],
    "totalAmount": 900.0
  }'

# Copy the orderId from response, e.g. ZOM-ABC12345
# 2. Confirm
curl -X PUT http://localhost:8080/api/orders/ZOM-ABC12345/confirm
# 3. Prepare
curl -X PUT http://localhost:8080/api/orders/ZOM-ABC12345/prepare
# 4. Dispatch
curl -X PUT http://localhost:8080/api/orders/ZOM-ABC12345/dispatch
# 5. Deliver
curl -X PUT http://localhost:8080/api/orders/ZOM-ABC12345/deliver
```

### Watch Kafka topic in terminal
```bash
bin/kafka-console-consumer.sh \
  --bootstrap-server localhost:9092 \
  --topic zomato-order-placed \
  --from-beginning
```

---

## 🏗️ Order Lifecycle (Kafka Flow)

```
Customer → POST /api/orders
              ↓
         OrderService.placeOrder()
              ↓
         OrderProducer → [zomato-order-placed] → OrderConsumer → 📲 Notification
              ↓
         PUT /confirm → [zomato-order-confirmed] → OrderConsumer
              ↓
         PUT /prepare → [zomato-order-preparing] → OrderConsumer
              ↓
         PUT /dispatch → [zomato-order-out-for-delivery] → OrderConsumer
              ↓
         PUT /deliver → [zomato-order-delivered] → OrderConsumer
```
