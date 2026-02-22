# Repository Guidelines

## Project Structure & Module Organization
This repository is a Maven multi-module Java project:
- `order-service/`: REST API + PostgreSQL persistence for orders.
- `payment-service/`: consumes `order.created` events and publishes payment results.
- `notification-service/`: consumes payment result events.
- `apigateway/`: Spring Cloud Gateway entrypoint.
- `amqp/`: shared RabbitMQ config and producer utilities.
- `clients/`: shared DTO/event contracts used across services.
- `docker-compose.yml`: local infrastructure (`postgres`, `rabbitmq`, `pgadmin`).

Source code lives in `*/src/main/java`, configuration in `*/src/main/resources`, and tests in `*/src/test/java`.

## Build, Test, and Development Commands
- `mvn clean install`: builds all modules and installs artifacts locally.
- `mvn test`: runs tests across all modules.
- `mvn -pl order-service spring-boot:run`: run one service locally (replace module name as needed).
- `docker compose up -d`: starts local infra (Postgres, RabbitMQ, pgAdmin).
- `curl http://localhost:8080/api/v1/orders`: example endpoint through API gateway.

## Coding Style & Naming Conventions
- Java 21, 4-space indentation, UTF-8 sources.
- Package naming: `com.example.<module>...`.
- Class names: `PascalCase`; methods/fields: `camelCase`; constants: `UPPER_SNAKE_CASE`.
- Keep DTOs/events in `clients` and AMQP topology constants in `amqp`.
- Prefer constructor injection (`@RequiredArgsConstructor`) over field injection.

## Testing Guidelines
- Use Spring Boot Test + JUnit (from `spring-boot-starter-test`).
- Test class names: `<ClassName>Test` (unit) and `<ClassName>IT` (integration).
- Focus coverage on:
  - event publish/consume flow,
  - order status transitions,
  - API contract behavior.
- Run module tests with `mvn -pl <module> test`.

## Commit & Pull Request Guidelines
- Existing repository history is limited; use clear, imperative commits.
- Recommended format: `type(scope): summary` (example: `feat(order): publish order.created event`).
- PRs should include:
  - purpose and change summary,
  - affected modules,
  - local verification steps (commands run),
  - sample request/response for API changes.

## Security & Configuration Tips
- Do not commit secrets; use environment variables (`DB_*`, `RABBITMQ_*`).
- Keep default local credentials only in `docker-compose.yml` for development use.
