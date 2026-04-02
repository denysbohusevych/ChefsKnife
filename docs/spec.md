# Specification: ChefsKnife Lab — React Frontend

## Problem Statement

Lab teams need a modern, responsive UI to plan, run, and review experiments against the existing ChefsKnife backend. Today the app exposes REST APIs and a server-rendered dashboard (Thymeleaf + HTMX). A dedicated **React** frontend will improve maintainability for rich interactions (forms, tables, experiment lifecycle, telemetry views) and align with common frontend tooling.

**Who has this problem:** Lab operators and researchers using ChefsKnife to track experiments tied to recipes, inventory (batches/ingredients), equipment, and optional telemetry.

## Goals

- [ ] Deliver a React application that talks to the existing ChefsKnife REST API (`/api/v1/...`).
- [ ] Support the **experiment lifecycle**: view experiment details, create experiments from recipes, start/finish with result payloads, and surface analytics where the API allows (e.g. top experiments by metric).
- [ ] **Inventory:** UI for the ingredient catalog (list, search, create, detail) and batch flows exposed by the API (receive batch, list available batches per ingredient — FEFO) so users can see what is on hand before and after runs.
- [ ] **Equipment:** UI to list and register equipment, plus a **calibration alerts** view (upcoming/overdue within a configurable warning window, matching `GET /api/v1/equipments/calibration-alerts`).
- [ ] **Telemetry charts:** On experiment detail (or a dedicated telemetry view), plot time-series per metric using `GET /api/v1/experiments/{experimentId}/telemetry/metrics/{metricName}` with optional start/end for zoom/range selection; metric choice is driven by a **discovery** endpoint (see Clarifications) so the UI is not guess-based.
- [ ] **Files:** Basic **upload**, **download** (or secure retrieval), and **attach** flows for experiment-related files (MinIO/S3 URLs surfaced in experiment payloads where the API supports it).
- [ ] Provide clear navigation across experiments, recipes, inventory, equipment, telemetry, and files so lab workflows feel connected.
- [ ] Run locally against a configurable API base URL (dev/prod) and document how to start the app alongside the Spring Boot service.
- [ ] **Backend:** Add or extend REST endpoints as needed so the React app can run without UUID copy-paste or missing flows (lists, discovery, file attach) — scoped to thin API layers, not a rewrite.

## Non-Goals (out of scope)

- Rewriting or replacing the Spring Boot backend or database schema in this initiative.
- Large domain redesigns: backend work is limited to **REST endpoints and small service tweaks** required for the UI (lists, discovery, file download/attach, CORS if needed).
- Mobile-native apps (responsive web is in scope; native is not).
- Building a full **device/IoT ingestion console** for `POST .../telemetry/batch` (that endpoint remains for gateways/instruments; the React app focuses on **visualization** and experiment context unless later clarified).
- **Authentication/authorization** in v1 (trusted network); no SSO, API keys, or JWT unless added in a later phase.

## Success Criteria

- [ ] A developer can clone the repo, configure the API URL, run the React app, and complete a **happy path**: select or create context for an experiment, create an experiment, start it, finish it with results, and see updated state from the API.
- [ ] Users can **browse and manage inventory** at the level the API supports: ingredients and batches (including receiving a batch and viewing available batches for an ingredient).
- [ ] Users can **view equipment**, add equipment, and see **calibration alerts** for a chosen warning horizon.
- [ ] Users can **browse a list of experiments** (paged or simple list — as implemented) and open detail without hand-entering IDs for routine work.
- [ ] For an experiment that has telemetry points, users can **pick a metric from discovered names**, render a **time vs value** chart, and **narrow the time range** when the API returns data for that range.
- [ ] Users can **upload** a file tied to an experiment context, **download** (or open) an existing stored object, and **attach** returned storage URIs to an experiment so they appear on the experiment record (**flow:** `POST /files/upload` → `PATCH /experiments/{id}/attachments` to append URLs → existing `POST .../finish` unchanged — see `plan.md` API Design).
- [ ] API errors (4xx/5xx) are surfaced to the user in a consistent, understandable way.
- [ ] The UI is usable on desktop and tablet widths used in a lab setting.
- [ ] Build passes (lint/typecheck as configured) and any automated tests added in implementation are green.

## Constraints

- **Tech stack:** React (version and toolchain to be fixed in Phase 3 — PLAN); backend is existing **Java/Spring Boot**, PostgreSQL, optional MinIO — unchanged at the architectural level.
- **API surface — existing:**  
  - Experiments: `GET/POST /api/v1/experiments`, `POST .../start`, `POST .../finish`, `GET .../analytics/top`  
  - Recipes: `GET /api/v1/recipes/{id}`, `POST /api/v1/recipes`, `PATCH .../status`  
  - Inventory: `/api/v1/ingredients` (list, get, create, search), `/api/v1/batches/receive`, `/api/v1/batches/ingredient/{id}/available`  
  - Equipment: `GET/POST /api/v1/equipments`, `GET .../calibration-alerts`  
  - Telemetry: `GET .../telemetry/metrics/{metricName}` (+ optional `startTime`/`endTime`); `POST .../telemetry/batch` for device ingestion  
  - Files: `POST /api/v1/files/upload` (multipart)
- **API surface — to add in backend for v1 (Clarifications):** experiment list, recipe list (summaries for pickers), telemetry **metric-name discovery** per experiment, file **download** (or presigned URL), experiment **attachment** persistence on finish or dedicated update; optional read-only lists for **test methods** and **projects** if the create form wires those IDs (today only `recipeId` is applied in service — any gap is fixed as part of implementation).
- **Integration:** Dev uses a **Vite (or equivalent) dev proxy** to the Spring app to avoid browser CORS friction; production targets **same-origin** delivery (e.g. SPA static files served behind the same host as `/api` via Spring or reverse proxy). If deployment ever splits origins, add explicit Spring **CORS** allowlist for known front-end origins.
- **Deadline:** Not specified — to be provided by stakeholders if needed.
- **Budget/scale:** Single-lab / team usage; no multi-tenant or SSO in v1 (per Clarifications).

## Stakeholders

- **Product owner / lab lead:** Defines priority screens and workflows.
- **Developers:** Maintain React app and integration with OpenAPI/Swagger-exposed backend.
- **End users:** Lab staff running and reviewing experiments.

## Clarifications

**Q: How should users find and open existing experiments?**  
A: Add a **backend list endpoint** (e.g. paginated `GET /api/v1/experiments`) so the React app can browse experiments; hand-entering UUIDs is not acceptable for routine use.

**Q: How should users pick a recipe when creating an experiment?**  
A: **Authorize a small backend addition** — e.g. `GET /api/v1/recipes` returning id + name (+ status) for pickers, in addition to existing get-by-id and create.

**Q: Authentication for v1?**  
A: **No auth for now** — assume a trusted lab network; the UI does not implement login.

**Q: How should users choose telemetry metric names for charts?**  
A: **Robust default agreed here:** add **`GET /api/v1/experiments/{experimentId}/telemetry/metric-names`** (or equivalent) returning distinct metric names present for that experiment; the UI uses that for a dropdown or autocomplete, with optional advanced “enter metric name” fallback if empty.

**Q: Include file upload/download/attach in v1?**  
A: **Yes.** Use existing **upload**; add **download** (presigned URL or authenticated file GET translating `s3://` keys) as needed; **attach** by persisting returned URIs on the experiment (extend **`finishExperiment`** request body or add a small **PATCH**/`PUT` for attachments if cleaner — to be detailed in Phase 3).

**Q: React vs existing Thymeleaf dashboard?**  
A: **Coexistence, React as primary lab UI:** keep Thymeleaf routes for backward compatibility; new workflows live in the React app. **Production preference:** same-origin SPA + `/api` under one host for simpler deployment and fewer CORS issues.

**Q: CORS vs proxy for local dev?**  
A: **Dev: HTTP proxy** from the React dev server to the API. **Prod: same-origin** when possible; otherwise **Spring CORS** for explicit allowed origins.
