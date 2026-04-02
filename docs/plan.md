# Technical Plan: ChefsKnife Lab — React Frontend

## Architecture Overview

The system remains a **Spring Boot** monolith exposing **REST** under `/api/v1`, with a new **React SPA** as the primary lab UI. **Thymeleaf/HTMX** pages stay mounted for backward compatibility.

- **Development:** the SPA runs on the Vite dev server; HTTP requests to `/api` are **proxied** to Spring (default `http://localhost:8080`), avoiding CORS during local work.
- **Production (target):** static assets from `npm run build` are served **from the same origin** as the API (Spring `ResourceHandler` for `classpath:/static/` or a reverse proxy), so browsers call `/api/v1/...` without cross-origin configuration in the common case.
- **Backend extensions** are limited to new read/list/discovery endpoints, file retrieval, experiment attachment persistence, wiring optional relations on experiment create, and optional CORS bean if split-origin deployment is required.

```mermaid
flowchart LR
  subgraph dev [Development]
    Vite[Vite dev server]
    Spring[Spring Boot :8080]
    Vite -->|proxy /api| Spring
  end
  subgraph prod [Production target]
    User[Browser]
    Origin[Same host]
    User --> Origin
    Origin --> SPA[Static SPA]
    Origin --> API["/api/v1"]
  end
```

## Tech Stack

| Layer | Technology | Reason |
|-------|-----------|--------|
| SPA shell | **React 19** + **TypeScript** | Matches spec; typed props and API models reduce integration bugs. |
| Build / dev | **Vite 6** | Fast HMR, simple proxy config, standard for new React apps. |
| Routing | **React Router 7** | Layout routes for nav shell; deep links to experiment detail, etc. |
| Server state | **TanStack Query** | Caching, retries, loading/error states for REST calls. |
| HTTP client | **fetch** + thin wrapper | No extra dependency; central place for base URL and error mapping. |
| Charts | **Recharts** (or **uPlot** if bundle size matters) | Time-series from `TelemetryPointDto` (`time` + `value`); Recharts is straightforward for MVP. |
| Forms / UX | **React Hook Form** + light validation | Create experiment, receive batch, equipment create — fewer re-renders. |
| Styling | **CSS modules** or **Tailwind 4** | Pick one in implementation; Tailwind pairs well with a small component set and responsive lab layouts. |
| Backend | **Spring Boot 4** / Java 25 (existing) | Unchanged stack; add controllers/service methods only. |
| API docs | **springdoc-openapi** (existing) | Regenerate or hand-maintain TS types; optional **openapi-typescript** in a later task. |
| Storage | **MinIO / S3** (existing) | Upload already implemented; download via presigned URL or proxied GET. |

## System Components

### Component 1: Spring REST API (extensions)

- **Responsibility:** Expose list/discovery/file/attachment operations required by the spec; fix experiment create to persist optional FKs when DTO provides IDs.
- **Interfaces:** JSON REST under `/api/v1`; OpenAPI annotations for discoverability.

### Component 2: React SPA (`frontend/`)

- **Responsibility:** Pages for experiments (list, detail, create, start/finish), recipes, inventory, equipment, calibration alerts, telemetry charts, file upload/download UI.
- **Interfaces:** HTTP to `/api/v1`; uses `import.meta.env.VITE_API_BASE_URL` in production builds when not same-origin (optional escape hatch).

### Component 3: Integration / deployment

- **Responsibility:** Vite proxy config, production static resource mapping, README run instructions.
- **Interfaces:** Documented ports and env vars.

## Data Models

TypeScript types should mirror backend DTOs (names illustrative — align with Java DTOs during implementation).

```typescript
// Experiment (subset for list row)
type ExperimentSummary = {
  id: string;
  humanReadableId: string;
  status: string;
  recipeName?: string;
  executionDate?: string;
};

// Telemetry point (matches TelemetryPointDto)
type TelemetryPoint = {
  time: string; // ISO instant from API
  metricName: string;
  value: number;
  eventAnnotation?: string;
};

// Finish flow — attachments persisted via dedicated PATCH (see API Design)
type ExperimentAttachmentsPatch = {
  attachmentUrls: string[];
};
```

## API Design

### Existing (unchanged behavior unless noted)

- Experiments: `GET/POST /api/v1/experiments`, `POST /{id}/start`, `POST /{id}/finish`, `GET /analytics/top`
- Recipes: `GET /{id}`, `POST`, `PATCH /{id}/status`
- Ingredients, batches, equipment, telemetry timeline as in spec

### New / extended (backend — v1)

| Method | Path | Description |
|--------|------|-------------|
| `GET` | `/api/v1/experiments` | Paginated list (e.g. `page`, `size`, optional `status`); returns summary DTOs with id, humanReadableId, status, recipe name, executionDate, createdAt. |
| `GET` | `/api/v1/recipes` | List recipe summaries: `id`, `name`, `status` (no heavy steps payload). |
| `GET` | `/api/v1/projects` | Optional: `id`, `name` for experiment create picker. |
| `GET` | `/api/v1/test-methods` | Optional: `id`, `name` for experiment create picker. |
| `GET` | `/api/v1/experiments/{experimentId}/telemetry/metric-names` | Returns `string[]` distinct metric names for that experiment (JPQL `SELECT DISTINCT t.id.metricName ...`). |
| `GET` | `/api/v1/files/download` | Query param: URL-encoded `s3Uri` or `key`; streams file or returns **presigned URL** JSON `{ "url": "..." }` — choose one approach and document (presigned is simpler for large files). |
| `PATCH` | `/api/v1/experiments/{id}/attachments` | Body: `{ "attachmentUrls": string[] }` **replaces** or **appends** (specify **append** for v1 to match incremental upload UX); validates experiment exists. |

### Experiment create (service fix)

- **Extend** `ExperimentService.createExperiment` to resolve and set `testMethod`, `equipment`, `project` when corresponding UUIDs are present in `ExperimentCreateDto` (nullable FKs on entity).

### Finish experiment + attachments (backward compatibility)

- Keep existing `POST /{id}/finish?success=` + JSON `results` for HTMX and any existing callers.
- **Attachments:** UI uploads files → receives `s3://...` URLs → **`PATCH .../attachments`** to persist → then **`POST .../finish`** as today. Avoids breaking the current finish contract.

## Key Technical Decisions

| Decision | Options Considered | Chosen | Reason |
|----------|-------------------|--------|--------|
| Attachment persistence | Extend finish body vs separate PATCH | **PATCH attachments** + existing finish | Preserves current finish API for Thymeleaf; clear separation. |
| File download | Direct MinIO URL vs Spring-proxied vs presigned | **Presigned GET** (or short-lived URL JSON) | Browser download without loading large files through JVM; MinIO/S3 SDK supports presigning. |
| Experiment list shape | Full `ExperimentResponseDto` vs summary DTO | **Summary DTO** + existing detail GET | Smaller payloads; faster table rendering. |
| Recipe list | Include steps vs summary only | **Summary only** for list | Picker use case; detail page uses existing `GET /recipes/{id}`. |
| State management | Redux vs TanStack Query | **TanStack Query** | Server state is the hard part; less boilerplate than Redux for CRUD. |
| Same-origin prod | Spring static vs nginx | **Spring serves `frontend/dist`** (configurable) | Single artifact/deploy story for small teams; nginx remains valid alternative. |

## Risks & Mitigations

| Risk | Likelihood | Impact | Mitigation |
|------|------------|--------|------------|
| OpenAPI and TS types drift | Med | Med | Generate types from OpenAPI in a follow-up task; until then, central `api/` TS module and manual updates. |
| HTMX + new API semantics | Low | Med | Do not remove query-param finish; attachments only via PATCH. |
| Timescale/telemetry DB unavailable in dev | Low | High | Document docker-compose; chart page handles empty/error states. |
| Presigned URLs and MinIO clock skew | Low | Low | Use reasonable expiry; document NTP on servers. |
| Large experiment lists | Med | Med | Pagination defaults (e.g. 20/page); optional status filter. |

## Open Questions for Implementation

- Exact **pagination** contract (Spring `Pageable` vs custom `limit/offset`) — pick `Pageable` for consistency with Spring Data.
- **Append vs replace** for `PATCH attachments` — plan recommends **append** with de-duplication by URL string.
- Whether **recipe list** should filter to `ACTIVE` only for the experiment-create picker (likely yes — confirm with product).
- **Branding / theme** (colors, logo) — not specified; use neutral lab-friendly palette in implementation.
