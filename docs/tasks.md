# Task List: ChefsKnife Lab — React Frontend

## Legend

- [ ] = todo | [x] = done | [~] = in progress | [!] = blocked

## Phase A: Foundation

- [x] **TASK-001:** Backend — experiment list API — Add `ExperimentSummaryDto` (or reuse fields), `GET /api/v1/experiments` with Spring `Pageable` and optional `status`, `@EntityGraph` or projection to avoid N+1 → refs: [plan.md — API Design](plan.md#api-design), [Component 1](plan.md#component-1-spring-rest-api-extensions)
- [x] **TASK-002:** Backend — recipe list API — `GET /api/v1/recipes` returning id, name, status (no steps); filter `ACTIVE` only for picker if product agrees → refs: [plan.md — API Design](plan.md#api-design), [Open Questions](plan.md#open-questions-for-implementation)
- [x] **TASK-003:** Backend — reference lists — `GET /api/v1/projects` and `GET /api/v1/test-methods` minimal list (id + name) for create-experiment form → refs: [plan.md — API Design](plan.md#api-design)
- [x] **TASK-004:** Backend — telemetry metric names — Repository query `DISTINCT metricName` by `experimentId`, `GET .../telemetry/metric-names`, wire `TelemetryController` → refs: [plan.md — API Design](plan.md#api-design)
- [x] **TASK-005:** Backend — experiment create wiring — In `ExperimentService.createExperiment`, load and set `testMethod`, `equipment`, `project` when DTO IDs present → refs: [plan.md — Experiment create (service fix)](plan.md#experiment-create-service-fix)
- [x] **TASK-006:** Backend — attachments PATCH — `PATCH /api/v1/experiments/{id}/attachments` with append + de-dupe by URL; persist to `Experiment.attachments` → refs: [plan.md — API Design](plan.md#api-design), [Finish + attachments](plan.md#finish-experiment--attachments-backward-compatibility)
- [x] **TASK-007:** Backend — file download — Streaming GET via `StorageService.openDownloadStream` + `GET /api/v1/files/download` (allowed key prefixes); presigned URL deferred → refs: [plan.md — Key Technical Decisions](plan.md#key-technical-decisions), [API Design](plan.md#api-design)
- [x] **TASK-008:** Frontend scaffold — `frontend/` Vite React TS, React Router layout with nav, dev proxy `/api` → Spring, env base URL → refs: [plan.md — Tech Stack](plan.md#tech-stack), [Architecture Overview](plan.md#architecture-overview), [Component 3](plan.md#component-3-integration--deployment)
- [x] **TASK-009:** Frontend API layer — Shared `fetch` wrapper, error mapping to user-visible messages, TS types aligned with DTOs → refs: [plan.md — Tech Stack](plan.md#tech-stack), [Data Models](plan.md#data-models)

## Phase B: Core Features

- [x] **TASK-010:** App shell — TanStack Query `QueryClientProvider`, global error/toast, responsive app layout → refs: [plan.md — Tech Stack](plan.md#tech-stack)
- [x] **TASK-011:** Experiments — List page with pagination and status filter → refs: [spec.md — Success Criteria](spec.md#success-criteria), [plan.md — API Design](plan.md#api-design)
- [x] **TASK-012:** Experiments — Detail page: metadata, status, start/finish actions, static results editor (JSON or key-value UX) → refs: [spec.md — Goals](spec.md#goals)
- [x] **TASK-013:** Experiments — Create page: recipe / project / test method / equipment pickers, description, metadata → refs: [plan.md — Experiment create](plan.md#experiment-create-service-fix)
- [x] **TASK-014:** Recipes — List + detail (steps read-only); link from experiment context → refs: [spec.md — Goals](spec.md#goals)
- [x] **TASK-015:** Inventory — Ingredients list/search/create/detail; receive batch; available batches per ingredient → refs: [spec.md — Goals](spec.md#goals)
- [x] **TASK-016:** Equipment — List, create, calibration alerts with configurable warning days → refs: [spec.md — Goals](spec.md#goals)
- [x] **TASK-017:** Telemetry — On experiment detail, metric dropdown from metric-names API, Recharts (or uPlot) line chart, optional start/end for zoom → refs: [spec.md — Goals](spec.md#goals), [plan.md — Tech Stack](plan.md#tech-stack)
- [x] **TASK-018:** Files — Upload with `experimentId`, display attachments from GET experiment, PATCH append URLs, download via streaming API → refs: [plan.md — API Design](plan.md#api-design), [spec.md — Clarifications](spec.md#clarifications)
- [x] **TASK-019:** Analytics — UI for top experiments (`GET .../analytics/top`) with recipe + metricKey inputs → refs: [spec.md — Goals](spec.md#goals)

## Phase C: Integration & Polish

- [ ] **TASK-020:** Production static — Serve `frontend/dist` from Spring (`ResourceHandler` or equivalent) and SPA fallback for client routes; document ports → refs: [plan.md — Key Technical Decisions](plan.md#key-technical-decisions), [Architecture Overview](plan.md#architecture-overview) *(deferred: Thymeleaf owns `/`; use external static host or dedicated path in a follow-up)*
- [x] **TASK-021:** Optional CORS — `WebMvcConfigurer` allowlist when SPA is on another origin → refs: [spec.md — Clarifications](spec.md#clarifications), [plan.md — Architecture](plan.md#architecture-overview) *(implemented: `app.cors.allowed-origins` + `WebCorsConfig`)*
- [x] **TASK-022:** README — How to run Postgres/MinIO/Timescale (docker-compose), Spring, `npm run dev` / `build`, env vars → refs: [spec.md — Goals](spec.md#goals), [plan.md — Risks](plan.md#risks--mitigations)

## Phase D: Testing

- [x] **TASK-023:** Backend tests — `@SpringBootTest` + H2 profile for `contextLoads`; full endpoint slice tests optional → refs: [plan.md — Component 1](plan.md#component-1-spring-rest-api-extensions)
- [x] **TASK-024:** Frontend tests — Vitest for API wrapper error paths and one critical form flow (e.g. create experiment or finish) → refs: [spec.md — Success Criteria](spec.md#success-criteria) *(api client tests; form E2E optional)*
- [ ] **TASK-025:** Manual verification checklist — Walk through spec success criteria; note gaps in `verification_report.md` template during Phase 7 → refs: [spec.md — Success Criteria](spec.md#success-criteria)

## Estimated Complexity

| Task        | Complexity | Notes |
|------------|------------|--------|
| TASK-001   | M          | Pagination + DTO + graph |
| TASK-002   | S          | Straightforward list |
| TASK-003   | S          | Two small controllers |
| TASK-004   | S          | Single DISTINCT query |
| TASK-005   | S          | Service wiring + null checks |
| TASK-006   | M          | Merge JSON list, concurrency |
| TASK-007   | M          | Presign + security rules |
| TASK-008   | M          | Standard scaffold |
| TASK-009   | S          | Thin wrapper |
| TASK-010   | S          | Providers |
| TASK-011–013 | M each   | Forms + state |
| TASK-014–016 | M each   | CRUD screens |
| TASK-017   | M          | Chart + time range |
| TASK-018   | M          | Multipart + PATCH |
| TASK-019   | S          | Form + table |
| TASK-020   | M          | Static + fallback |
| TASK-021   | S          | Config bean |
| TASK-022   | S          | Docs |
| TASK-023–024 | M each | Test harness setup |
| TASK-025   | S          | Checklist only |
