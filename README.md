# Orders Event-Driven Service (Java 25 + Spring Boot 4.2.1 + Apache Kafka 4.4.0 KRaft)

Portfolio project demonstrating production-ready Event-Driven Architecture without paid cloud infrastructure.

## Stack
- **Java 25 LTS** + **Spring Boot 4.2.1**
- **Apache Kafka 4.4.0** (KRaft mode — no ZooKeeper)
- **PostgreSQL 16** + **OpenAPI 3.2.1** (`openapi.yaml`)
- **Non-Blocking Retry Topics & DLQ** (`@RetryableTopic` + `@DltHandler`)
- **Testcontainers** (`KafkaContainer` + `PostgreSQLContainer`)

## Quick Start (Local)
```bash
docker compose up -d
mvn spring-boot:run
```
- **Kafka UI:** http://localhost:8085
- **Test Endpoint:**
```bash
curl -X POST http://localhost:8080/api/v1/orders \
  -H "Content-Type: application/json" \
  -d '{"orderId":"ord-100","customerId":"cust-42","amount":99.50}'
```

## Run TDD/BDD Integration Tests
```bash
mvn test
```
