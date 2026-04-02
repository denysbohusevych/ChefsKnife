# ChefsKnife

Laboratory experiment tracking: **Spring Boot** API (`/api/v1/...`) plus **Thymeleaf/HTMX** pages and a **React** SPA under `frontend/`.

## Prerequisites

- Java 25, Maven 3.9+
- Node.js 20+ and npm
- PostgreSQL (app database), optional MinIO for file storage
- For telemetry time-series, the project expects the DB migrations (including Timescale-oriented scripts) applied via Flyway against PostgreSQL

## Backend

```bash
mvn spring-boot:run
```

Default API: `http://localhost:8080/api/v1`. Swagger UI is available via springdoc (see `/swagger-ui.html` or `/swagger-ui/index.html` depending on version).

### Tests (no local PostgreSQL required)

Tests use an in-memory H2 database (`src/test/resources/application-test.yaml`, profile `test`).

```bash
mvn test
```

### Optional CORS

If the browser loads the SPA from another origin **without** a dev proxy, set:

```yaml
app:
  cors:
    allowed-origins: "http://localhost:5173"
```

## Frontend (React)

```bash
cd frontend
npm install
npm run dev
```

Vite serves the app on `http://localhost:5173` and **proxies** `/api` to `http://localhost:8080`.

Production build:

```bash
cd frontend
npm run build
```

Serve `frontend/dist` with any static host; either keep the same origin as the API or configure CORS as above. The existing Thymeleaf dashboard remains on `/` of the Spring app—coordinate paths if you later embed the SPA into Spring static resources.

### Frontend tests

```bash
cd frontend
npm test
```
