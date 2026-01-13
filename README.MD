# Event Backend Assignment (Spring Boot)

A Spring Boot backend service to ingest factory sensor events (batch), validate + deduplicate/update records, and expose APIs for defect statistics and top defect lines.

---

## 1) Architecture

This project follows a clean layered architecture:

- **Controller Layer**
    - REST endpoints for ingestion and statistics queries.

- **Service Layer**
    - Core business rules:
        - validation & rejection reasons
        - dedup/update logic
        - stats computation
        - top defect lines aggregation

- **Repository Layer**
    - Spring Data JPA repositories for database operations.

- **Database**
    - Default: **H2 in-memory database**
    - Note: data resets on every application restart.

---

## 2) Dedup / Update Logic

Events are uniquely identified by `eventId`.

On ingestion:

- If `eventId` is new → **Accepted**
- If `eventId` already exists:
    - If incoming record is effectively the same → **Deduped**
    - If different:
        - compare `receivedTime`
        - the record with the **newer receivedTime wins** → **Updated**
        - otherwise ignore older data

This ensures idempotency and correct handling of repeated batches.

---

## 3) Thread-safety

Designed to handle concurrent ingestion (multiple parallel requests):

- Database uniqueness on `eventId`
- Deterministic update winner rule (newer `receivedTime`)
- Repository operations executed safely under concurrent traffic

---

## 4) Data Model

Each event includes:

- `eventId` (unique)
- `eventTime`
- `receivedTime`
- `machineId`
- `durationMs`
- `defectCount`

---

## 5) Performance Strategy

To satisfy the performance requirement (batch ingestion under 1 second):

- batch processing is optimized for minimal overhead
- efficient database lookups for existing eventIds
- indexed reads for time-window queries
- aggregation performed using repository query for top defect lines

Benchmark notes are documented in `BENCHMARK.md`.

---

## 6) Edge Cases & Assumptions

- **eventTime cannot be in the future**
    - rejected with `EVENT_TIME_IN_FUTURE`

- **defectCount = -1**
    - allowed in ingestion
    - ignored in `/stats` defect sum

- **time window rule**
    - start is inclusive, end is exclusive
    - eventTime must satisfy:
        - `eventTime >= start`
        - `eventTime < end`

- **empty result windows**
    - stats return zero counts with `Healthy` status

---

## 7) Setup & Run

### Requirements
- Java 17
- Maven 3+

### Run tests
```
mvn clean test
```
### Start the server
````
mvn spring-boot:run
````
### Base URL:
````
http://localhost:8080
````

##  8) API Examples (Postman-ready)

### A) Ingest Batch Events

```http
POST /events/batch
Content-Type: application/json
```
````
[
  {
    "eventId": "E-1",
    "eventTime": "2020-01-01T10:10:00.000Z",
    "receivedTime": "2020-01-01T10:10:01.000Z",
    "machineId": "M-001",
    "durationMs": 1000,
    "defectCount": 1
  },
  {
    "eventId": "E-2",
    "eventTime": "2020-01-01T10:20:00.000Z",
    "receivedTime": "2020-01-01T10:20:01.000Z",
    "machineId": "M-002",
    "durationMs": 1000,
    "defectCount": 5
  },
  {
    "eventId": "E-3",
    "eventTime": "2020-01-01T10:30:00.000Z",
    "receivedTime": "2020-01-01T10:30:01.000Z",
    "machineId": "M-003",
    "durationMs": 1000,
    "defectCount": 2
  }
]
````
Response:
```
{
  "accepted": 3,
  "deduped": 0,
  "updated": 0,
  "rejected": 0,
  "rejections": []
}

```
### B) Query Stats (Machine)
```http
GET /stats
http://localhost:8080/stats?machineId=M-001&start=2019-12-31T00:00:00Z&end=2020-01-03T00:00:00Z

```
```
{
  "machineId": "M-001",
  "start": "2019-12-31T00:00:00Z",
  "end": "2020-01-03T00:00:00Z",
  "eventsCount": 1,
  "defectsCount": 1,
  "avgDefectRate": 0.01,
  "status": "Healthy"
}

```

### C) Top Defect Lines
```http
GET /stats/top-defect-lines
http://localhost:8080/stats/top-defect-lines?factoryId=F01&from=2019-12-31T00:00:00Z&to=2020-01-03T00:00:00Z&limit=10

```
```
[
  {
    "lineId": "M-002",
    "totalDefects": 5,
    "eventCount": 1,
    "defectsPercent": 500.0
  },
  {
    "lineId": "M-003",
    "totalDefects": 2,
    "eventCount": 1,
    "defectsPercent": 200.0
  },
  {
    "lineId": "M-001",
    "totalDefects": 1,
    "eventCount": 1,
    "defectsPercent": 100.0
  }
]

```
> Note:
>  DefectsPercent is defects per 100 events, so values > 100 are valid.
## What I would improve with more time

- Add Swagger UI (OpenAPI) for interactive API testing
- Add a persistent database (PostgreSQL) so data survives restarts
- Add proper `factoryId → machineId` mapping and filtering in `/stats/top-defect-lines`
- Add structured logging + request tracing (log correlation IDs)
- Add more integration tests (Testcontainers) and load/concurrency tests
- Add better validation error responses (standard error JSON format)
- Add pagination/filtering for large stats queries (if data grows)
- Add Docker support (Dockerfile + docker-compose) for easy setup
- Add metrics/monitoring (Actuator) for production readiness

