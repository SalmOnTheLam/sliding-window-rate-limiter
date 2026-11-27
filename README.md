# Sliding-Window Rate Limiter
A thread-safe Java HTTP service implementing a per-user sliding-window rate limiter with Prometheus violation alerting. Includes deterministic unit/concurrency tests.

## Running the Service & Tests
In the folder with the POM.xml file, run the following commands:
```bash
mvn clean install
java -jar ./target/sliding-window-rate-limiter-1.0-SNAPSHOT.jar
```

### Endpoints
- **Resource Endpoint:** `GET http://localhost:8080/api/resource?userId=alice`
  - Returns:
    - `200 OK` when within quota,
    - `429 Too Many Requests` when rate-limited,
    - `400 Bad Request` when `userId` is missing, and
    - `405 Method Not Allowed` when a non-GET method is used.
- **Prometheus Metrics:** `GET http://localhost:9400/metrics`

## Production Trade-Offs & Future Improvements
- **Memory Eviction:** Currently stores per-user buckets in an unbounded `ConcurrentHashMap`. In production, this would be backed by a bounded cache (e.g., Caffeine with `expireAfterAccess`).
