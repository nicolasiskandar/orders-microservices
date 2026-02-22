# Orders Microservices (RabbitMQ)

This project is an event-driven microservices sample composed of:

- `apigateway` (port `8080`)
- `order-service` (port `8081`)
- `payment-service` (port `8082`)
- `notification-service` (port `8083`)
- shared libraries: `clients`, `amqp`

RabbitMQ and Postgres are provided via `docker-compose.yml`.
Jaeger (OpenTelemetry backend) is also provided for distributed tracing.

## Event flow

1. `POST /api/v1/orders` to `order-service` (or through API gateway).
2. `order-service` stores the order and publishes `order.created`.
3. `payment-service` consumes `order.created`, processes payment, publishes `payment.processed`.
4. `order-service` consumes `payment.processed` and updates order status.
5. `notification-service` consumes `payment.processed` and logs notification sending.

## RabbitMQ topology

- Exchange: `orders.exchange` (topic)
- Routing keys:
  - `order.created`
  - `payment.processed`
- Queues:
  - `payment.order-created.queue`
  - `order.payment-processed.queue`
  - `notification.payment-processed.queue`

## Run locally

1. Start infra:

```bash
docker compose up -d
```

2. Build:

```bash
mvn clean package
```

3. Run services (4 terminals):

```bash
mvn -pl order-service spring-boot:run
mvn -pl payment-service spring-boot:run
mvn -pl notification-service spring-boot:run
mvn -pl apigateway spring-boot:run
```

4. Create an order:

```bash
curl -X POST http://localhost:8080/api/v1/orders \
  -H "Content-Type: application/json" \
  -d '{"customerEmail":"alice@example.com","amount":42.50}'
```

5. List orders:

```bash
curl http://localhost:8080/api/v1/orders
```

RabbitMQ UI: `http://localhost:15672` (`guest` / `guest`).
Jaeger UI: `http://localhost:16686`.

## Distributed tracing

This project uses Spring Boot 4 OpenTelemetry support (`spring-boot-starter-opentelemetry`) across:

- `apigateway`
- `order-service`
- `payment-service`
- `notification-service`

Trace context is propagated across both HTTP and RabbitMQ message flow.
Rabbit listeners use the shared `rabbitListenerContainerFactory` from the `amqp` module, with observation enabled for producer and consumer paths.

You can tune tracing with environment variables:

- `OTEL_EXPORTER_OTLP_ENDPOINT` (default: `http://localhost:4318/v1/traces`)
- `TRACING_SAMPLING_PROBABILITY` (default: `1.0`)

These map to service configuration:

- `management.opentelemetry.tracing.export.otlp.endpoint`
- `management.tracing.sampling.probability`
- `logging.pattern.correlation` (`%correlationId`)
