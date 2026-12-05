# Product Service API

A Spring Boot REST API for managing products with PostgreSQL persistence, built with Java 25, Spring Boot 4.2.0, Spring Data JPA, and Docker Compose.

## Tech Stack

- **Language:** Java 25
- **Framework:** Spring Boot 4.2.0 (`spring-boot-starter-webmvc`, `spring-boot-starter-data-jpa`)
- **Database:** PostgreSQL (`postgres:18` via Docker Compose)
- **Utilities:** Lombok, Maven Wrapper (`mvnw` / `mvnw.cmd`)

## Project Structure

```text
product/
├── docker-compose.yml
├── pom.xml
└── src/
    ├── main/
    │   ├── java/com/karthi/product/
    │   │   ├── ProductApplication.java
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
- Docker & Docker Compose (or a local PostgreSQL instance)

## Getting Started

### 1. Start PostgreSQL

Start the PostgreSQL container defined in `docker-compose.yml`:

```bash
docker compose up -d
```

This starts a `postgres:18` container named `product-postgres` with:

| Setting | Value |
| :--- | :--- |
| Database | `product_db` |
| Username | `postgres` |
| Password | `root` |
| Host Port | `5433` (mapped to container port `5432`) |

### 2. Run the Application

On **Windows**:

```cmd
mvnw.cmd spring-boot:run
```

On **macOS / Linux**:

```bash
./mvnw spring-boot:run
```

By default, the application connects to `jdbc:postgresql://localhost:5433/product_db`, uses `spring.jpa.hibernate.ddl-auto=update` to manage the `products` table, and listens on port `8080`.

## Configuration

Key settings in `src/main/resources/application.properties`:

- `spring.datasource.url=jdbc:postgresql://localhost:5433/product_db`
- `spring.datasource.username=postgres`
- `spring.datasource.password=root`
- `spring.jpa.hibernate.ddl-auto=update`
- `spring.jpa.show-sql=true`
- `spring.jpa.properties.hibernate.format_sql=true`
- `spring.jpa.properties.hibernate.jdbc.time_zone=Asia/Kolkata`

> **Note:** `ProductService` includes a `simulateSlowDbCall()` helper that introduces a 1-second (`1000 ms`) delay on each CRUD service call.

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



```cmd
mvnw.cmd test
```

Or on macOS / Linux:

```bash
./mvnw test
```
