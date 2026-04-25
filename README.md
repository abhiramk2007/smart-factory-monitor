# Factory Monitor

Factory Monitor is a Spring Boot application for tracking conveyor sensor data, worker NFC events, and operational alerts in a small factory environment.

It uses:
- Java 17
- Spring Boot 3
- SQLite (via JDBC)
- Maven

## Features

- Ingest sensor data (items, vibration, current) by conveyor
- Record worker check-in/check-out events
- Compute daily and weekly summaries
- Generate and resolve alerts
- Download PDF reports for a date range
- Serve a basic dashboard UI from static resources

## Project Structure

- `src/main/java/com/factory/monitor/controller` - REST APIs
- `src/main/java/com/factory/monitor/service` - business logic
- `src/main/java/com/factory/monitor/repository` - SQL/JDBC access
- `src/main/java/com/factory/monitor/model` - domain models
- `src/main/resources/application.properties` - app configuration
- `src/main/resources/schema.sql` - SQLite schema
- `src/main/resources/static` - dashboard frontend assets

## Quick Start

1. Install Java 17 and Maven
2. From `factory-monitor`, run:

```bash
mvn spring-boot:run
```

3. Open:
- Dashboard/UI: [http://localhost:8080](http://localhost:8080)
- API base: `http://localhost:8080/api`

## API Endpoints

### Sensor
- `POST /api/sensor/data`
- `GET /api/sensor/today?conveyorId=conveyor_a`
- `GET /api/sensor/weekly?conveyorId=conveyor_a`
- `GET /api/sensor/all`

### Worker
- `POST /api/worker/nfc-event`
- `GET /api/worker/status`
- `GET /api/worker/weekly-summary`

### Dashboard and Alerts
- `GET /api/dashboard/summary`
- `GET /api/alerts/active`
- `POST /api/alerts/resolve/{alertId}`

### Reports
- `GET /api/report/generate?from=YYYY-MM-DD&to=YYYY-MM-DD`

## Data Storage

By default, SQLite database file is created in the project directory:

- `factory_monitor.db`

Tables are auto-created from `schema.sql` at startup.

## Next

See `setup.md` for detailed setup, verification, and troubleshooting steps.
