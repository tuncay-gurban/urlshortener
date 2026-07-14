# URL Shortener

A URL shortening service built with **Spring Boot 4**, **PostgreSQL**, and **Redis**. Long URLs are shortened into compact codes, and Redis is used as a cache, click counter, and rate limiter.

> 🇦🇿 Azərbaycanca izah üçün aşağıya baxın → [Azərbaycanca](#azərbaycanca)

---

## Features

- **URL shortening** — a long URL is stored in PostgreSQL, its auto-generated `id` is converted into a short code via **Base62** encoding.
- **Redirection** — visiting the short link (`/{code}`) redirects to the original URL with an HTTP `302`.
- **Cache-Aside pattern** — redirects first check Redis; on a cache hit the response is served without touching PostgreSQL. On a miss, the value is read from PostgreSQL and written back to Redis with a **sliding TTL** (refreshed on every access).
- **Click counter** — each redirect atomically increments a per-link counter in Redis (`INCR`), free of race conditions.
- **Rate limiting** — each IP is limited to a fixed number of requests per minute using Redis `INCR` + a **fixed TTL** (`EXPIRE`). Exceeding the limit returns `429 Too Many Requests`.

## Tech Stack

| Layer | Technology |
|---|---|
| Language | Java 17 |
| Framework | Spring Boot 4.1 |
| Build tool | Gradle |
| Database | PostgreSQL |
| Cache / counter / rate limiter | Redis |
| ORM | Spring Data JPA (Hibernate) |
| Boilerplate | Lombok |

## Architecture

```
Client
  │
  ▼
Controller ──► Service ──► Repository ──► PostgreSQL
                  │
                  └──► Redis (cache · click counter · rate limit)
```

## How Redis Is Used

| Purpose | Redis command | TTL type |
|---|---|---|
| URL cache | `GET` / `SET ... EX` | Sliding (refreshed on access) |
| Click counter | `INCR` | None (persistent) |
| Rate limiting | `INCR` + `EXPIRE` | Fixed (expires after 1 minute) |

## API Endpoints

### Create a short URL

```http
POST /shorten
Content-Type: application/json

{
  "url": "https://www.example.com/very/long/path"
}
```

Response:

```json
{
  "id": 2,
  "longUrl": "https://www.example.com/very/long/path",
  "shortCode": "2"
}
```

### Use a short URL

```http
GET /{shortCode}
```

Redirects (`302`) to the original long URL. Rate limited per IP.

## Getting Started

### Prerequisites

- Java 17
- Docker (for Redis)
- PostgreSQL running locally on port `5432`

### 1. Start Redis (Docker)

```bash
docker run -d --name redis -p 6379:6379 redis:7-alpine
```

### 2. Create the PostgreSQL database

```sql
CREATE DATABASE urlshortener_db;
```

### 3. Configure `application.properties`

```properties
spring.data.redis.host=localhost
spring.data.redis.port=6379

spring.datasource.url=jdbc:postgresql://localhost:5432/urlshortener_db
spring.datasource.username=postgres
spring.datasource.password=YOUR_PASSWORD

spring.jpa.hibernate.ddl-auto=update
```

### 4. Run the application

```bash
./gradlew bootRun
```

The app starts on `http://localhost:8080`.

## Roadmap

- [ ] **Circuit breaker pattern** — protect against cascading failures when a downstream dependency becomes unavailable.
- [ ] Stats endpoint (`GET /stats/{code}`) to expose click counts over HTTP.
- [ ] Custom / vanity short codes.
- [ ] Link expiration dates.

---

# Azərbaycanca

**Spring Boot 4**, **PostgreSQL** və **Redis** ilə qurulmuş URL qısaltma xidməti. Uzun URL-lər qısa kodlara çevrilir, Redis isə cache, klik sayğacı və rate limiter kimi istifadə olunur.

## İmkanlar

- **URL qısaltma** — uzun URL PostgreSQL-ə yazılır, avtomatik yaranan `id` **Base62** ilə qısa koda çevrilir.
- **Yönləndirmə** — qısa linkə (`/{code}`) girəndə orijinal URL-ə HTTP `302` ilə yönləndirir.
- **Cache-Aside pattern** — yönləndirmə əvvəlcə Redis-ə baxır; cache hit olanda PostgreSQL-ə toxunmadan cavab verir. Miss olanda PostgreSQL-dən oxunur və **yenilənən TTL** ilə Redis-ə yazılır (hər girişdə TTL təzələnir).
- **Klik sayğacı** — hər yönləndirmədə linkin sayğacı Redis-də atomik artırılır (`INCR`), race condition olmadan.
- **Rate limiting** — hər IP dəqiqədə müəyyən sayda sorğu ilə məhdudlaşdırılır (`INCR` + **sabit TTL**). Limit aşılanda `429 Too Many Requests` qaytarılır.

## Redis-in istifadəsi

| Məqsəd | Redis əmri | TTL növü |
|---|---|---|
| URL cache | `GET` / `SET ... EX` | Yenilənən (girişdə təzələnir) |
| Klik sayğacı | `INCR` | Yoxdur (daimi) |
| Rate limiting | `INCR` + `EXPIRE` | Sabit (1 dəqiqədən sonra silinir) |

## İşə salmaq

### Tələblər

- Java 17
- Docker (Redis üçün)
- Lokal PostgreSQL (port `5432`)

### 1. Redis-i işə sal

```bash
docker run -d --name redis -p 6379:6379 redis:7-alpine
```

### 2. PostgreSQL bazası yarat

```sql
CREATE DATABASE urlshortener_db;
```

### 3. `application.properties`-i konfiqurasiya et

```properties
spring.data.redis.host=localhost
spring.data.redis.port=6379

spring.datasource.url=jdbc:postgresql://localhost:5432/urlshortener_db
spring.datasource.username=postgres
spring.datasource.password=SƏNİN_PAROLUN

spring.jpa.hibernate.ddl-auto=update
```

### 4. Tətbiqi işə sal

```bash
./gradlew bootRun
```

Tətbiq `http://localhost:8080` ünvanında işə düşür.

## Gələcək planlar

- [ ] **Circuit breaker pattern** — asılı olduğu xarici xidmət çökəndə zəncirvari xətaların qarşısını almaq.
- [ ] Stats endpoint (`GET /stats/{code}`) — klik sayını HTTP üzərindən göstərmək.
- [ ] Fərdi (vanity) qısa kodlar.
- [ ] Linklərə bitmə tarixi.
</file_text>