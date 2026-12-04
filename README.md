# QuickCart – Microservices + DevOps learning project

Four Spring Boot services: Customer (8081), Product (8082), Order (8083), Notification (8084).

## Prerequisites
Docker Desktop with Compose v2. Java 25 and Maven are needed for local builds.
Jenkins agent needs Git, Java 25, Maven, Docker CLI and Docker Compose.

## Start everything
From the root folder:
```bash
docker compose up --build -d
docker compose ps
```
First build downloads images and Maven dependencies and may take several minutes.

## APIs
- Customer: http://localhost:8081/api/customers
- Product: http://localhost:8082/api/products
- Order: http://localhost:8083/api/orders
- Notifications: http://localhost:8084/api/notifications
- Elasticsearch: http://localhost:9200
- Kibana: http://localhost:5601
- Prometheus: http://localhost:9090
- Grafana: http://localhost:3000 (local demo login admin/admin)

## End-to-end test
Create a customer:
```bash
curl -X POST http://localhost:8081/api/customers -H "Content-Type: application/json" -d '{"name":"Asha Rao","email":"asha@example.com"}'
```
Create a product:
```bash
curl -X POST http://localhost:8082/api/products -H "Content-Type: application/json" -d '{"name":"Wireless Mouse","price":799.00,"stock":20}'
```
Place an order (use the returned customer/product IDs):
```bash
curl -X POST http://localhost:8083/api/orders -H "Content-Type: application/json" -d '{"customerId":1,"productId":1,"quantity":2}'
```
Check notification:
```bash
curl http://localhost:8084/api/notifications
```

## Observability
- Actuator health: `/actuator/health` on each service.
- Prometheus metrics: `/actuator/prometheus` on each service.
- Grafana has Prometheus preconfigured as its datasource. Explore `up`, `jvm_memory_used_bytes`, and `http_server_requests_seconds_count`.
- Services emit structured JSON logs to console and Logstash TCP. Logstash stores them in Elasticsearch.
- In Kibana, create a data view named `quickcart-logs-*` and open Discover.

## Jenkins
Create a Pipeline or Multibranch Pipeline job pointing at this repository.
The Jenkinsfile runs Maven verification for all four services, builds Docker images,
and deploys when the branch is `main`. Configure credentials and Docker access securely.
A Jenkins agent running in Docker needs a safe Docker socket strategy.

## Stop
```bash
docker compose down
```
Remove data volumes too:
```bash
docker compose down -v
```

## Scope and limitations
This is a local learning baseline, not production-ready software. Notification is simulated
and stored in memory. Stock is checked but not decremented/reserved, so concurrent orders
can oversell. Order calls other services synchronously with REST. For production, add
request validation, consistent error handling, timeouts/retries/circuit breakers, auth,
Flyway migrations, transactional inventory reservation, an outbox plus Kafka for reliable
events, tracing, secrets, TLS, resource limits and access controls. Change demo passwords.
