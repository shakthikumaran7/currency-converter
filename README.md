# Currency Converter API

A REST API built with Spring Boot that converts currencies using live exchange rates, stores each user's conversion history, and protects every endpoint with API key authentication and a per-user rate limiter.

## Features

- Convert an amount between any two supported currencies using live rates from [ExchangeRate-API](https://www.exchangerate-api.com/)
- Per-user conversion history stored in an H2 database
- List of supported currency codes
- API key authentication through the `X-API-Key` header, with keys stored in the database
- Per-user rate limiting using a hand-written sliding window algorithm (5 requests per 10 seconds)
- Clean error responses: `400` for an unsupported currency, `401` for a missing or invalid key, `429` when the rate limit is exceeded

## Tech Stack

- Java 21
- Spring Boot 4 (Spring Web MVC, Spring Data JPA)
- H2 (in-memory database)
- `RestClient` for calling the external exchange rate API
- Maven

## Getting Started

### Prerequisites

- Java 21 or higher
- A free API key from [exchangerate-api.com](https://www.exchangerate-api.com/)

### Run it

```bash
git clone https://github.com/shakthikumaran7/currency-converter.git
cd currency-converter

cp src/main/resources/application.properties.example src/main/resources/application.properties
# open application.properties and set exchange.api.key to your own key

./mvnw spring-boot:run
```

The server starts on `http://localhost:8080`.

### Demo users

Two users are seeded at startup so you can try the API right away:

| User | API key |
|---|---|
| shakthi | `test-key-123` |
| friend | `key-456` |

These are demo values for an in-memory database. They are reset on every restart.

## API

Every request must include the `X-API-Key` header.

### Convert

```bash
curl -H "X-API-Key: test-key-123" \
  "http://localhost:8080/convert?from=USD&to=INR&amount=100"
```

```json
{
  "from": "USD",
  "to": "INR",
  "amount": 100.0,
  "rate": 92.8132,
  "result": 9281.32
}
```

### History (the calling user's conversions only)

```bash
curl -H "X-API-Key: test-key-123" http://localhost:8080/history
```

```json
[
  {
    "from": "USD",
    "to": "INR",
    "amount": 100.0,
    "rate": 92.8132,
    "result": 9281.32,
    "createdAt": "2026-12-08T23:20:25.520404"
  }
]
```

### Supported currencies

```bash
curl -H "X-API-Key: test-key-123" http://localhost:8080/currencies
```

### Error responses

| Status | When |
|---|---|
| `400` | Unsupported currency code, for example `to=XYZ` |
| `401` | Missing or unknown `X-API-Key` |
| `429` | More than 5 requests in 10 seconds from the same user (includes a `Retry-After` header) |

## How It Works

```
request -> ApiKeyFilter -> RateLimitFilter -> Controller -> Service -> ExchangeRate-API
              |                 |                              |
            401               429                        H2 (history)
```

1. **ApiKeyFilter** reads the `X-API-Key` header and looks the key up in the `app_user` table. An unknown key gets `401`. A valid key attaches the user's id to the request.
2. **RateLimitFilter** runs second and uses that user id to decide whether the request is within the limit.
3. **CurrencyController** handles the request and delegates to **CurrencyService**, which fetches live rates with `RestClient`.
4. Each successful conversion is saved as a `ConversionHistory` row linked to the user.

### The rate limiter

The limiter uses a **sliding window log**. Each user has a deque of timestamps for their allowed requests. On every request it:

1. removes timestamps that are older than the window (10 seconds),
2. counts what is left,
3. allows the request and records its timestamp if the count is under the limit, otherwise rejects it.

Because the window always ends at "now", it avoids the burst-at-the-edge problem of fixed-window counters. Each user's limiter is stored in a `ConcurrentHashMap`, and the limiter itself is `synchronized` so concurrent requests from one user take turns.

## Project Structure

```
src/main/java/com/shakthi/converter/
  controller/   REST endpoints
  service/      exchange rate lookup
  filter/       API key and rate limit filters
  ratelimit/    sliding window limiter
  entity/       JPA entities (AppUser, ConversionHistory)
  repository/   Spring Data repositories
  dto/          request and response objects
  config/       startup data seeding
```

## Limitations and Next Steps

- The database is in-memory, so data is lost on restart.
- The rate limiter keeps its state in one JVM. Running several instances would need a shared store such as Redis.
- Money is currently handled with `double`. Switching to `BigDecimal` would remove floating-point artifacts.
- Input validation (for example rejecting negative amounts) and automated tests are still to be added.
