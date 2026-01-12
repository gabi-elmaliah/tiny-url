# TinyURL – URL Shortener Backend

A production-style URL shortener backend built with **Spring Boot**, **PostgreSQL**, **Redis**, and **Docker**.

The project demonstrates clean backend architecture, caching with Redis, persistence with PostgreSQL, and full containerization using Docker Compose.

---

## Features

- Create short URLs from long URLs
- Redirect short URLs to the original destination
- Persistent storage using PostgreSQL
- Redis caching for fast URL resolution
- URL expiration support
- REST API with OpenAPI / Swagger documentation
- Fully containerized (App + Postgres + Redis)
- Ready to run with a single command

---

## Tech Stack

- **Java 17**
- **Spring Boot**
- **Spring Data JPA**
- **JUnit 5**
- **Mockito**
- **PostgreSQL**
- **Redis**
- **Docker & Docker Compose**
- **Swagger / OpenAPI**

---

## Caching Strategy

The application uses a **cache-aside pattern**:

- URLs are first looked up in Redis
- If not found, the database is queried
- The result is cached in Redis for subsequent requests
- PostgreSQL remains the source of truth

This approach improves performance and reduces database load.

---

## Getting Started

### Prerequisites

- Docker
- Docker Compose

No local installation of Java, PostgreSQL, or Redis is required.

---

## Running the Application

From the project root, run:

```bash
docker-compose up
```

Docker Compose will:

- Pull the application image from Docker Hub
- Start PostgreSQL
- Start Redis
- Start the Spring Boot application

The application will be available at:

- `http://localhost:8080`

---

## API Documentation (Swagger)

Once the application is running, open:

- `http://localhost:8080/swagger-ui.html`

This page contains full API documentation and allows testing endpoints directly from the browser.

---

## API Endpoints

### Create a Short URL

**Request**
```http
POST /api/urls
```

**Request body example**
```json
{
  "longUrl": "https://example.com",
  "expiresAt": "2026-01-10T08:46:07"
}
```

**Response example**
```json
{
  "shortUrl": "http://localhost:8080/abc123"
}
```

---

### Redirect to Original URL

**Request**
```http
GET /{shortCode}
```

**Example**
```http
GET /abc123
```

**Response**
- HTTP **302 Found**
- Redirects to the original URL

---

## Inspect Redis Cache (Optional)

To inspect cached values in Redis:

```bash
docker exec -it tinyurl-redis redis-cli
```

Then run:

```bash
KEYS *
GET <shortCode>
```

---

## 🐳 Docker Image

The application image is published on Docker Hub:

- `gabriel210299/tinyurl-app:latest`


