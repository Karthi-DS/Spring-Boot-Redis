# Product Service API

A Spring Boot REST API for managing products with PostgreSQL persistence and Redis caching, built with Java 25, Spring Boot 4.2.0, Spring Data JPA, Spring Data Redis, and Docker Compose.

## Tech Stack

- **Language:** Java 25
- **Framework:** Spring Boot 4.2.0 (`spring-boot-starter-webmvc`, `spring-boot-starter-data-jpa`, `spring-boot-starter-data-redis`)
- **Database:** PostgreSQL (`postgres:18` via Docker Compose)
- **Cache:** Redis (`redis/redis-stack:latest` via Docker Compose, with JSON serialization via Jackson)
- **Utilities:** Lombok, `jackson-datatype-jsr310`, Maven Wrapper (`mvnw` / `mvnw.cmd`)

## Project Structure

```text
product/
├── docker-compose.yml
├── pom.xml
└── src/
    ├── main/
    │   ├── java/com/karthi/product/
    │   │   ├── ProductApplication.java
    │   │   ├── config/
    │   │   │   └── RedisConfig.java
    │   │   ├── controller/
    │   │   │   └── ProductController.java
    │   │   ├── dao/
    │   │   │   └── ProductDao.java
    │   │   ├── dto/
    │   │   │   ├── ProductRequestDto.java
    │   │   │   └── ProductResponseDto.java
    │   │   ├── model/
    │   │   │   └── ProductModel.java
    │   │   └── service/
    │   │       └── ProductService.java
    │   └── resources/
    │       └── application.properties
    └── test/
        └── java/com/karthi/product/
            └── ProductApplicationTests.java
```

## Prerequisites

- Java 25 (JDK 25)
- Docker & Docker Compose (or local PostgreSQL and Redis instances)

## Getting Started

### 1. Start PostgreSQL and Redis

Start the PostgreSQL and Redis containers defined in `docker-compose.yml`:

```bash
docker compose up -d
```

This starts:

- **`product-postgres`** (`postgres:18`):

| Setting | Value |
| :--- | :--- |
| Database | `product_db` |
| Username | `postgres` |
| Password | `root` |
| Host Port | `5433` (mapped to container port `5432`) |

- **`product-redis`** (`redis/redis-stack:latest`):

| Service | Host Port |
| :--- | :--- |
| Redis | `6379` |
| RedisInsight UI | `8001` (`http://localhost:8001`) |

### 2. Run the Application

On **Windows**:

```cmd
mvnw.cmd spring-boot:run
```

On **macOS / Linux**:

```bash
./mvnw spring-boot:run
```

By default, the application connects to PostgreSQL at `jdbc:postgresql://localhost:5433/product_db` and Redis at `localhost:6379`, uses `spring.jpa.hibernate.ddl-auto=update` to manage the `products` table, and listens on port `8080`.

## Configuration

Key settings in `src/main/resources/application.properties`:

- `spring.datasource.url=jdbc:postgresql://localhost:5433/product_db`
- `spring.datasource.username=postgres`
- `spring.datasource.password=root`
- `spring.jpa.hibernate.ddl-auto=update`
- `spring.jpa.show-sql=true`
- `spring.jpa.properties.hibernate.format_sql=true`
- `spring.jpa.properties.hibernate.jdbc.time_zone=Asia/Kolkata`
- `spring.data.redis.host=localhost`
- `spring.data.redis.port=6379`
- `spring.cache.type=redis`

## Caching

Caching is enabled via `@EnableCaching` in `ProductApplication` and configured in `RedisConfig`:

- **Cache Manager:** `RedisCacheManager` with a default entry TTL of **10 minutes**.
- **Serialization:** `StringRedisSerializer` for keys and `GenericJacksonJsonRedisSerializer` (with polymorphic type validation for `com.karthi.product`, `java.util`, `java.time`, and `java.math`, plus null-value support) for values.
- **Cached Operations (`products` cache, keyed by product `id`):**
  - `GET /api/products/{id}` (`@Cacheable`): Caches the product response after the initial database fetch so subsequent reads return immediately without hitting the database.
  - `PUT /api/products/{id}` (`@CachePut`): Updates the cached entry when a product is modified.
  - `DELETE /api/products/{id}` (`@CacheEvict`): Removes the cached entry when a product is deleted.

> **Note:** `ProductService` includes a `simulateSlowDbCall()` helper that introduces a 1-second (`1000 ms`) delay on each database service call, making cache hits noticeably faster than cache misses.

## API Endpoints

Base path: `/api/products`

| Method | Endpoint | Description | Success Status |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/products` | Create a single product | `201 Created` |
| `POST` | `/api/products/list` | Create multiple products | `200 OK` |
| `GET` | `/api/products` | Retrieve all products | `200 OK` |
| `GET` | `/api/products/{id}` | Retrieve a product by ID | `200 OK` |
| `PUT` | `/api/products/{id}` | Update an existing product by ID | `200 OK` |
| `DELETE` | `/api/products/{id}` | Delete a product by ID | `204 No Content` |

### Request Body (`ProductRequestDto`)

`name` is non-nullable at the database column level.

```json
{
  "name": "Wireless Mouse",
  "description": "Ergonomic USB wireless mouse",
  "quantity": 25,
  "price": 29.99
}
```

### Response Body (`ProductResponseDto`)

```json
{
  "id": 1,
  "name": "Wireless Mouse",
  "description": "Ergonomic USB wireless mouse",
  "quantity": 25,
  "price": 29.99
}
```

### Bulk Create (`POST /api/products/list`)

Accepts a JSON array of `ProductRequestDto` objects and returns `"Products created successfully!"`.

## Running Tests

```cmd
mvnw.cmd test
```

Or on macOS / Linux:

```bash
./mvnw test
```
