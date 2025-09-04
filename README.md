# OpenBanking Test App
Simple OpenBanking API demo project (PSD2-style).

## Features
- Java 17, Spring Boot 3  
- H2 in-memory DB (easy to run)  
- JPA/Hibernate  
- WebClient → calls mock external bank API (`/mock/bank`)  
- Payment handling: `PENDING` → `COMPLETED` / `FAILED` (idempotent via header)  
- Swagger API docs  

---

## Endpoints

### Get account balance
UA***7890:
```bash
curl -X GET "http://localhost:8080/api/accounts/UA123456789012345678901234567890/balance"
```
UA***7892:
```bash
curl -X GET "http://localhost:8080/api/accounts/UA123456789012345678901234567892/balance"
```

### Get last 10 transactions
UA***7890:
```bash
curl -X GET "http://localhost:8080/api/accounts/UA123456789012345678901234567890/transactions"
```
UA***7892:
```bash
curl -X GET "http://localhost:8080/api/accounts/UA123456789012345678901234567892/transactions"
```

### Initiate payment
```bash
curl -X POST "http://localhost:8080/api/payments/initiate"   -H "Content-Type: application/json"   -H "Idempotency-Key: demo-idem-1"   -d '{
    "debtorIban": "UA123456789012345678901234567892",
    "creditorIban": "UA123456789012345678901234567890",
    "amount": 100.00,
    "currency": "EUR"
  }'
```

> ⚙️ Seed accounts in the mock bank:  
> - `UA123456789012345678901234567892` → **1000.00 EUR**  
> - `UA123456789012345678901234567890` → **0.00 EUR**

---

## Run locally

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=local,mock
```

App runs with H2 in-memory DB by default.  

- Swagger UI: [http://localhost:8080/swagger](http://localhost:8080/swagger-ui/index.html)  

---

## Run tests

```bash
mvn -q -DskipITs=false verify
```

Covers:
- Unit tests (types, services)  
- Web-slice tests (controllers, validation)  
- End-to-end integration tests (payment, balance, idempotency)

---

## Notes
⚠️ This is a demo/test project.  

In production, we would use:
- PostgreSQL instead of H2  
- Vault/KMS for secrets  
- Real OAuth2 (client credentials) instead of mock  
- Better error handling & retries  
- Standardized error codes (e.g., Berlin Group style)  
