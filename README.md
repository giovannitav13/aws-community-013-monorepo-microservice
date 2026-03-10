# Roulette Microservices

Three microservices implementing a simplified roulette game (numbers 0–13), designed to run on AWS Fargate with ECS Service Connect for internal communication.

## Architecture

```
                    ┌──────────────┐
                    │   Frontend   │
                    └──────┬───────┘
                           │ HTTPS
                    ┌──────┴───────┐
                    │     ALB      │
                    └──┬───────┬───┘
          /api/service-a/*   /api/service-c/*
                   │               │
            ┌──────┴──────┐ ┌──────┴──────┐
            │  Service A  │ │  Service C  │
            │ Order (Java)│ │ Stats (Java)│
            └──┬──────┬───┘ └──────┬──────┘
               │      │            │
   Service Connect    │            │
               │      │ publish    │ consume
        ┌──────┴───┐  │           │
        │ Service B │  │    ┌─────┴─────┐
        │History(Py)│  └───►│ SNS Topic │
        └──────────┘       └──┬─────┬──┘
             ▲                │     │
             │          subscribe  subscribe
        consume SQS         │     │
             │         ┌────┴┐   ┌┴────┐
             └─────────┤alfa │   │beta │──► Service C
                       └─────┘   └─────┘

            All services ──► PostgreSQL (Service Connect)
```

## Tech Stack

| Service | Language | Framework | Port | DB Schema |
|---------|----------|-----------|------|-----------|
| A — Order | Java 21 | Spring Boot 3.4 | 8080 | `service_a` |
| B — History | Python 3.11 | FastAPI | 8000 | `service_b` |
| C — Stats | Java 21 | Spring Boot 3.4 | 8080 | `service_c` |

All services share a single PostgreSQL instance but use isolated schemas.

---

## Service A — Order Service

Handles roulette bets. Publicly exposed via ALB.

**Endpoints:**

`POST /api/service-a/giocata`
```json
// Request
{ "username": "mario", "numeriSelezionati": [1, 5, 9], "importoTotale": 9.00 }

// Response
{ "numeroVincente": 5, "haVinto": true, "importoVinto": 39.00 }
```

Logic:
1. Extracts a random winning number (0–13)
2. Splits the total amount equally across selected numbers
3. If the winning number is in the selection: payout = `amount per number × 13`
4. Saves the bet to DB (`service_a.giocate`)
5. Publishes the full result to SNS

`GET /api/service-a/ultimi-numeri`
- Calls Service B internally via Service Connect (`http://service-b:8000/numeri-estratti`)
- Returns the last 20 winning numbers

**DB table:** `service_a.giocate` — id, username, numeri_giocati, importo_totale, numero_vincente, importo_vinto, created_at

**IAM permissions:** SNS Publish, Secrets Manager Read

---

## Service B — History Service

Tracks extracted winning numbers. Internal only — not exposed via ALB, reachable only through Service Connect.

**SQS Consumer:**
- Polls `SQS-alfa` (subscribed to SNS topic) in a background thread
- For each message: saves the winning number and username to DB

**Endpoint (private):**

`GET /numeri-estratti`
```json
{ "numeri": [5, 0, 13, 2, 7, 11, ...] }
```
Returns the last 20 winning numbers, ordered by most recent.

**DB table:** `service_b.numeri_estratti` — id, numero_vincente, username, created_at

**IAM permissions:** SQS Consume, Secrets Manager Read

---

## Service C — Stats Service

Aggregates player statistics. Publicly exposed via ALB.

**SQS Consumer:**
- Polls `SQS-beta` (subscribed to SNS topic) in a background thread
- For each message: saves a stats record with amounts played and won

**Endpoint:**

`GET /api/service-c/{username}`
```json
{
  "username": "mario",
  "totaleGiocato": 150.00,
  "totaleVinto": 39.00,
  "oggiGiocato": 27.00,
  "oggiVinto": 0.00
}
```

**DB table:** `service_c.statistiche_utente` — id, username, data_giocata, importo_giocato, importo_vinto, created_at

**IAM permissions:** SQS Consume, Secrets Manager Read

---

## Local Development

Prerequisites: Docker and Docker Compose.

```bash
docker compose up --build
```

This starts:
- **PostgreSQL** on port 5432
- **LocalStack** with SNS + SQS (auto-configured via `localstack-init.sh`)
- **Service A** on `http://localhost:8080`
- **Service B** on `http://localhost:8000`
- **Service C** on `http://localhost:8081`

Test a bet:
```bash
curl -X POST http://localhost:8080/api/service-a/giocata \
  -H "Content-Type: application/json" \
  -d '{"username":"mario","numeriSelezionati":[1,5,9],"importoTotale":9.00}'
```

Check last numbers:
```bash
curl http://localhost:8080/api/service-a/ultimi-numeri
```

Check stats:
```bash
curl http://localhost:8081/api/service-c/mario
```

---

## AWS Deployment

The services run on ECS Fargate. CI/CD pipelines build Docker images, push to ECR, and update task definitions. Environment variables (DB credentials, queue URLs, topic ARN) are injected from Secrets Manager via the Fargate task definition.

Internal communication between Service A and Service B uses ECS Service Connect (DNS: `service-b:8000`). External traffic reaches Service A and C through the ALB with path-based routing.
