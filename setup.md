# Setup Guide

This guide explains how to run `factory-monitor` locally from scratch.

## 1) Prerequisites

- Java 17 installed
- Maven 3.9+ installed
- macOS/Linux/Windows terminal

Check versions:

```bash
java -version
mvn -version
```

## 2) Move to project folder

```bash
cd factory-monitor
```

## 3) Run the application

```bash
mvn spring-boot:run
```

Expected startup behavior:
- Spring Boot starts on port `8080`
- SQLite datasource is initialized
- Tables are created from `src/main/resources/schema.sql`

## 4) Open and test

- UI: [http://localhost:8080](http://localhost:8080)
- Dashboard summary API: [http://localhost:8080/api/dashboard/summary](http://localhost:8080/api/dashboard/summary)

Quick API smoke tests:

```bash
curl "http://localhost:8080/api/dashboard/summary"
curl "http://localhost:8080/api/alerts/active"
```

Example sensor ingest:

```bash
curl -X POST "http://localhost:8080/api/sensor/data" \
  -H "Content-Type: application/json" \
  -d '{
    "conveyorId": "conveyor_a",
    "itemCount": 120,
    "vibrationLevel": 48.2,
    "currentDraw": 5.7
  }'
```

## 5) Build jar (optional)

```bash
mvn clean package
java -jar target/factory-monitor-0.0.1-SNAPSHOT.jar
```

## 6) Configuration

Default configuration lives in:

- `src/main/resources/application.properties`

Current key values:
- `spring.datasource.url=jdbc:sqlite:factory_monitor.db`
- `server.port=8080`

To change port, update `server.port`.

## 7) Troubleshooting

- Port already in use:
  - Change `server.port` or stop the process using `8080`.
- Java version mismatch:
  - Ensure Java 17 is active (`java -version`).
- Maven command not found:
  - Install Maven and restart terminal.
- Database issues:
  - Stop app, remove `factory_monitor.db`, restart to recreate schema.

## 8) Clean run

```bash
rm -f factory_monitor.db
mvn clean spring-boot:run
```
