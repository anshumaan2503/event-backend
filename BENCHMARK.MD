# BENCHMARK.md

This document contains the benchmark details for the batch ingestion endpoint as required in the assignment.

---

##  Benchmark Goal

Measure the time taken to ingest **one batch of 1000 events** using:

- `POST /events/batch`

Target: **< 1 second** on a standard laptop (as per assignment).

---

##  Test Environment (Laptop Specs)

### Primary Laptop (Main Benchmark System)
- **CPU:** AMD Ryzen 5 5600H with Radeon Graphics (3.30 GHz)
- **RAM:** 16 GB (3200 MT/s)
- **Storage:** ~477 GB SSD
- **OS:** Windows 11 (primary development machine)

### Secondary Laptop (Reference / Support System)
- **CPU:** Intel Core i3-5005U @ 2.00 GHz
- **RAM:** 12 GB
- **System Type:** 64-bit OS, x64-based processor
- **OS:** Windows 10 Enterprise

> Note: Benchmarks are primarily recorded on the **Primary Laptop**.  
> The Secondary Laptop was used only for additional support/testing.

---

##  Command Used (Run Application)

Run the Spring Boot backend using Maven:

```
mvn spring-boot:run
```

Application base URL:
http://localhost:8080

 Benchmark Method (Ingest 1000 Events)

Approach:
1. Start the backend application.
2. Send a batch request to POST /events/batch containing 1000 events.
3. Measure total ingestion time using Postman response timing and/or local logs.
---
## Test Request

Endpoint:
POST /events/batch

Header:
Content-Type: application/json

Payload Notes:
- 1000 JSON objects inside an array
- Each object includes:
    - eventId
    - eventTime
    - receivedTime
    - machineId
    - durationMs
    - defectCount
---
## Measured Timing

Primary Laptop Result:
- Batch size: 1000 events
- Measured time:
  Initial benchmark results (before optimization):

```txt
Run 1: 3.18 s  (accepted: 997, updated: 3)
Run 2: 2.55 s  (accepted: 1000, updated: 0)
Status: FAIL (target < 1 second)
```
Improvements applied:
1) Reduced database round-trips during ingestion
  - replaced per-event findByEventId() calls with a single batch lookup
  - used findAllByEventIdIn(...) to fetch existing records in one query
  - inserted new events using saveAll(...) instead of saving one-by-one

2) Enabled Hibernate JDBC batching
  - hibernate.jdbc.batch_size=1000
  - order_inserts=true
  - order_updates=true
  - batch_versioned_data=true

3) Reduced logging overhead
  - disabled show-sql and format_sql during benchmark runs
  - disabled H2 console during benchmark runs

Final benchmark result (after optimizations):
``` text
Batch size: 1000 events
Measured time: 999 ms (0.999 sec)
Status: PASS (target < 1 second)

```
##  Proof (Screenshot):
![Benchmark 999ms](docs/screenshots/benchmark-999ms.png)
- Status: PASS 
---
 ## Optimizations Attempted
- Used efficient batch processing logic in the service layer
- Avoided unnecessary computations during ingestion
- Performed filtering/aggregation only in stats endpoints
- Kept DTO-to-entity mapping minimal
- Used database queries optimized for time-window filtering
---
## Notes / Limitations
- The project uses H2 in-memory database, so data resets after restart.
- Benchmark should be run immediately after starting the application.
- If the same eventId is sent again, it may trigger deadup/update logic which can affect timing.
