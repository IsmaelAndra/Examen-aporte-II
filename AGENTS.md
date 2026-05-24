# AGENTS.md

This is a collection of **6 independent Spring Boot microservices** (not a Gradle multi-project). Each has its own `build.gradle`, `settings.gradle`, and `gradlew` — build and run them individually from their own directory.

## Services

| Directory | Role | Port | Key Dependencies |
|-----------|------|------|-----------------|
| `eureka/` | Discovery Server (Eureka) | 8761 | `eureka-server` |
| `gateway/` | API Gateway (Spring Cloud Gateway) | 8080 | `gateway-server-webmvc`, `eureka-client` |
| `clientes/` | Clientes CRUD | 8081 | JPA, Validation, WebMVC, Lombok, PostgreSQL, Eureka Client |
| `productos/` | Productos CRUD + Kafka stock consumer | 8082 | JPA, Validation, WebMVC, Lombok, PostgreSQL, Eureka Client, Kafka |
| `pedidos/` | Pedidos CRUD + Kafka producer | 8083 | JPA, Validation, WebMVC, Lombok, PostgreSQL, Eureka Client, Kafka, OpenFeign |
| `notificaciones/` | Notificaciones (Kafka consumer only) | 8084 | WebMVC, Eureka Client, Kafka |

## Architecture

```
Cliente → API Gateway (8080)
              ├── /api/clientes/**  → clientes-service (8081)
              ├── /api/productos/** → productos-service (8082)
              └── /api/pedidos/**   → pedidos-service (8083)

pedidos-service → Kafka (pedidos-topic) → notificaciones-service (log)
pedidos-service → Kafka (pedidos-topic) → productos-service (descuenta stock)
```

All services register with Eureka (8761). Pedidos validates clientes/productos via OpenFeign.

## Tech stack

- **Java 17**, Spring Boot **4.0.6**, Spring Cloud **2025.1.1**
- **PostgreSQL** — 3 databases (`clientes_db`, `productos_db`, `pedidos_db`) on single instance
- **Apache Kafka** — Confluent 7.7.0 (Zookeeper + Kafka), topic: `pedidos-topic`
- **Lombok** — annotationProcessor + compileOnly declared
- **JUnit 5** via `tasks.named('test') { useJUnitPlatform() }`

## Docker

```bash
docker compose build    # build all images
docker compose up       # start everything
docker compose up -d    # start in background
```

Single `docker-compose.yml` at root orchestrates: postgres → zookeeper → kafka → eureka → clientes/productos/pedidos/notificaciones → gateway.

Docker Compose env vars override `application.properties` with Docker hostnames. For local dev (`./gradlew bootRun`), properties use `localhost`.

## Commands (run inside each service dir)

```bash
./gradlew build          # compile + test
./gradlew test           # run tests
./gradlew bootRun        # start locally (needs infra running)
```

## Architecture layers (present in clientes, productos, pedidos)

Each CRUD service follows:
```
controller → service → repository → entity
              ↓
          exception/  (ResourceNotFoundException + GlobalExceptionHandler)
          dto/        (Request + Response with validation)
          config/     (Kafka config where applicable)
```

## Key implementation details

- **Eureka**: `@EnableEurekaServer` on `EurekaApplication.java`. Self-registration disabled.
- **Gateway**: Routes defined in `application.yml` using `lb://` (load-balanced via Eureka).
- **Feign**: `@EnableFeignClients` on `PedidosApplication`. `ClienteClient` and `ProductoClient` validate existence via REST before creating orders.
- **Kafka**: Pedidos publishes `PedidoEvent` → `pedidos-topic`. Productos consumes to decrement stock; Notificaciones consumes to log.
- **Exception handling**: `@RestControllerAdvice` with `GlobalExceptionHandler` per service (404, validation, 500).
- **No** `@EnableEurekaClient` / `@EnableDiscoveryClient` — Spring Cloud auto-config handles it when Eureka dependency + property are present.

## Stock update (bonus)

When a pedido is created, productos-service automatically consumes the Kafka event and decrements `producto.stock`. Logs both on success and on insufficient stock.

## API Inventory

| Method | Endpoint | Service |
|--------|----------|---------|
| POST | `/api/clientes` | Crear cliente |
| GET | `/api/clientes` | Listar clientes |
| GET | `/api/clientes/{id}` | Buscar cliente |
| DELETE | `/api/clientes/{id}` | Eliminar cliente |
| POST | `/api/productos` | Crear producto |
| GET | `/api/productos` | Listar productos |
| GET | `/api/productos/{id}` | Buscar producto |
| PUT | `/api/productos/{id}` | Actualizar producto |
| POST | `/api/pedidos` | Registrar pedido (dispara Kafka) |
| GET | `/api/pedidos` | Listar pedidos |
| GET | `/api/pedidos/{id}` | Buscar pedido |
