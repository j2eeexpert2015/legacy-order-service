# Legacy Order Service

A sample Spring Boot 2.7 application built with Java 11, designed to demonstrate Java 21 migration challenges.

## Tech Stack

- Java 11
- Spring Boot 2.7.18
- Spring Security 5.7
- Spring Data JPA
- H2 Database
- Maven

## Migration Issues Demonstrated

| Issue | File | Detection Tool |
|-------|------|----------------|
| `WebSecurityConfigurerAdapter` | SecurityConfig.java | Compile warning |
| `javax.persistence.*` | Order.java | Spring Boot 3 |
| `javax.validation.*` | Order.java | Spring Boot 3 |
| `AccessController.doPrivileged()` | LegacyUtils.java | jdeprscan |
| `finalize()` method | LegacyUtils.java | jdeprscan |
| `new URL(String)` | LegacyUtils.java | jdeprscan |
| `Thread.stop()` | LegacyUtils.java | jdeprscan |
| Legacy `instanceof` | OrderService.java | Manual review |
| Traditional `switch` | OrderService.java | Manual review |
| `list.get(0)` / `list.get(size-1)` | OrderService.java | Manual review |
| `ThreadPoolExecutor` | ThreadPoolConfig.java | Manual review |

## Quick Start

```bash
# Build
mvn clean install

# Run
mvn spring-boot:run

# Access
http://localhost:8080/api/public/health
```

## Credentials

- User: `user` / `password`
- Admin: `admin` / `admin`

## API Endpoints

| Method | Endpoint | Auth | Description |
|--------|----------|------|-------------|
| GET | /api/public/health | No | Health check |
| GET | /api/public/info | No | App info |
| GET | /api/orders | Yes | List orders |
| POST | /api/orders | Yes | Create order |
| GET | /api/orders/{id} | Yes | Get order |
| PATCH | /api/orders/{id}/status | Yes | Update status |
| DELETE | /api/orders/{id} | Yes | Delete order |

## Migration Analysis

```bash
# Run with JDK 21
jdeprscan --release 21 target/legacy-order-service-1.0.0.jar
```
