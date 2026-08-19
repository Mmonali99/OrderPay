# OrderPay

A containerized, event-driven e-commerce backend built with **Java 17, Spring Boot microservices, Apache Kafka, MySQL, Redis, and Spring Cloud Gateway**.

## Architecture

```text
                        ┌─────────────────┐
                        │   API Gateway   │
                        │     :8080       │
                        └────────┬────────┘
                                 │
       ┌───────────────┬─────────┼─────────┬───────────────┐
       ↓               ↓         ↓         ↓               ↓
  User Service    Product     Inventory   Order         Payment
     :8085         :8081        :8082      :8083          :8084
                                           │
                                           ↓
                                      Apache Kafka
                                           │
                    ┌──────────────────────┼───────────────────┐
                    ↓                      ↓                   ↓
               Fulfillment            Notification           Audit
                  :8086                   :8087               :8088
```

## Services

| Service | Responsibility | Port |
|---|---|---:|
| API Gateway | Routes client requests | 8080 |
| User Service | User CRUD and JWT authentication | 8085 |
| Product Service | Product management | 8081 |
| Inventory Service | Stock management and reservation | 8082 |
| Order Service | Order creation and lifecycle | 8083 |
| Payment Service | Payment processing and Redis idempotency | 8084 |
| Fulfillment Service | Fulfillment/shipment processing | 8086 |
| Notification Service | Payment/order notifications | 8087 |
| Audit Service | Audit event logging | 8088 |

## Tech Stack

- **Java 17**
- **Spring Boot**
- **Spring Cloud Gateway**
- **Spring Security + JWT**
- **Spring Data JPA / Hibernate**
- **Apache Kafka**
- **MySQL 8**
- **Redis 7**
- **Docker / Docker Compose**
- **Maven**
- **Git / GitHub**

## Event-Driven Flow

```text
ORDER_CREATED
      ↓
Inventory Service
      ↓
INVENTORY_RESERVED
      ↓
Payment Service
      ↓
PAYMENT_SUCCESS
      ↓
Order Service
      ↓
ORDER_CONFIRMED
      ↓
Fulfillment
      ↓
Notification
      ↓
Audit
```

### Kafka Topics

| Topic | Purpose |
|---|---|
| `order-created-events` | Order creation events |
| `inventory-events` | Inventory reservation events |
| `payment-events` | Payment result events |
| `order-confirmed-events` | Confirmed order events |

## Key Design Highlights

- Microservices with clear business boundaries
- Event-driven communication using Kafka
- Database-per-service architecture
- JWT-based authentication
- Redis-backed payment idempotency
- Kafka consumer groups for independent processing
- Order status transition validation
- Dedicated Notification and Audit services
- Dockerized local development environment

## Database

Each business service uses a separate MySQL database:

```text
orderpay_user
orderpay_product
orderpay_inventory
orderpay_order
orderpay_payment
orderpay_fulfillment
orderpay_notification
orderpay_audit
```

## Running Locally

### Prerequisites

- Java 17+
- Maven
- Docker Desktop
- Git

### Start the platform

```bash
docker compose up -d
```

### Check services

```bash
docker compose ps
```

### API Gateway

```text
http://localhost:8080
```

### Example APIs

```http
POST /api/users/login
POST /api/users
GET  /api/users
POST /api/orders
```

## Authentication

Login:

```http
POST /api/users/login
Content-Type: application/json
```

```json
{
  "email": "user@example.com",
  "password": "********"
}
```

Use the returned JWT as a **Bearer token** for protected APIs.

## Project Structure

```text
OrderPay/
├── api-gateway/
├── user-service/
├── product-service/
├── inventory-service/
├── order-service/
├── payment-service/
├── fulfillment-service/
├── notification-service/
├── audit-service/
├── docker/
├── docker-compose.yml
└── pom.xml
```

## Skills Demonstrated

- Java 17
- Spring Boot microservices
- REST API development
- Spring Cloud Gateway
- Spring Security and JWT
- JPA / Hibernate
- MySQL
- Apache Kafka producers and consumers
- Kafka topics and consumer groups
- Redis idempotency
- Docker and Docker Compose
- Maven
- Git / GitHub
- Event-driven architecture
- Business state transition handling

## Validation

The implemented flow was tested end-to-end:

```text
Order Created          ✅
Inventory Reserved     ✅
Payment Successful     ✅
Order Confirmed        ✅
Fulfillment Consumed   ✅
Notification Created   ✅
Audit Saved             ✅
Authenticated API      ✅
```

## Author

**Monali Misro**

## License

This project is intended for educational, portfolio, and interview demonstration purposes.
