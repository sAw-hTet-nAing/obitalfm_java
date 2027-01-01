# OrbitalFM Backend API

> **High-performance Spring Boot REST API & ingestion engine for global internet radio discovery, 3D globe exploration, and live audio streaming.**

![CI](https://github.com/sAw-hTet-nAing/obitalfm_java/actions/workflows/ci.yml/badge.svg?branch=main)
![License: MIT](https://img.shields.io/badge/License-MIT-black)
![Java](https://img.shields.io/badge/Java-21-ED8B00?logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.0-6DB33F?logo=springboot&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-18-4169E1?logo=postgresql&logoColor=white)
![MyBatis-Plus](https://img.shields.io/badge/MyBatis--Plus-3.5-D32F2F)
![Liquibase](https://img.shields.io/badge/Liquibase-Migrations-2962FF?logo=liquibase&logoColor=white)

OrbitalFM Backend powers the **[OrbitalFM iOS & iPadOS App](https://github.com/sAw-hTet-nAing/obitalfm_swift)** (and any web/mobile consumer). It ingests and normalizes global radio station catalogs into PostgreSQL using idempotent upserts and serves fast, indexed, paginated discovery APIs — including a **2-tier 3D Globe bounding-box API** with antimeridian support and guaranteed playable-stream filtering.

---

## Interactive API Preview (Swagger UI / OpenAPI 3.1)

<p align="center">
  <img src="docs/screenshots/swagger_ui.png" width="100%" alt="OrbitalFM Swagger UI — OpenAPI 3.1" />
</p>

---

## Architecture

```text
┌────────────────────────────────────────────────────────┐
│   External Radio Catalog (RapidAPI 50k-Radio-Stations) │
└───────────────────────────┬────────────────────────────┘
                            │ (1) RestClient Ingestion Pipeline
                            │     Per-page transactions, rate-limit backoff,
                            │     graceful 429 resume & idempotent upserts
                            ▼
┌────────────────────────────────────────────────────────┐
│   OrbitalFM Backend (com.saw.orbitalfm)                │
│   - Ingestion Services (/api/v1/sync/*)                │
│   - Playable-Stream Filtering (SQL EXISTS)             │
│   - Antimeridian-Safe Geo & Haversine Nearby Queries   │
└───────────────────────────┬────────────────────────────┘
                            │ (2) MyBatis-Plus + Liquibase
                            ▼
┌────────────────────────────────────────────────────────┐
│   PostgreSQL Database                                  │
│   countries · states · cities · languages · genres     │
│   stations · station_streams · station_languages       │
│   station_country_popularity                           │
└───────────────────────────┬────────────────────────────┘
                            │ (3) Public REST API (/api/v1/*)
                            ▼
┌────────────────────────────────────────────────────────┐
│   Clients (OrbitalFM SwiftUI iOS/iPadOS App, Web, etc.)│
└────────────────────────────────────────────────────────┘
```

---

## Key Features

- **2-Tier 3D Globe & Geo API:**
  - **Tier 1 (Zoomed Out):** `GET /api/v1/cities/globe` returns lightweight city beacons ranked by active station count within any map bounding box (antimeridian-safe across the 180°/-180° Pacific date line).
  - **Tier 2 (Zoomed In):** `GET /api/v1/stations/nearby` calculates exact Haversine distances within a configurable radius (`radiusKm`) and bounding box.
- **Popularity-Ranked Discovery:**
  - Global & per-country station leaderboards (`/api/v1/stations/leaderboard`).
  - Popular cities (`/api/v1/cities/popular`) and popular countries (`/api/v1/countries/popular`) aggregated by `SUM(global_popularity)`.
- **Playable-Only Guarantee:** All serving endpoints enforce a SQL `EXISTS` check against `station_streams` (`COALESCE(works, TRUE) = TRUE` and non-empty `stream_url`) so clients never surface dead or unplayable stations.
- **Idempotent Resumable Ingestion:** Upserts (`ON CONFLICT (external_id) DO UPDATE`), per-page transactions via `TransactionTemplate`, rate-limit throttling, graceful `429 Too Many Requests` handling, and automatic `cities.radio_count` refresh.
- **Strict Database Migrations:** Ordered Liquibase SQL migrations separating internal primary keys (`id`) from upstream identifiers (`external_id`).
- **Interactive API Docs:** Built-in Swagger UI via `springdoc-openapi` at `/swagger-ui.html`.

---

## Tech Stack

| Layer | Technology |
| :--- | :--- |
| Language & Runtime | Java 21 |
| Framework | Spring Boot 4.0.10 (Web MVC, Validation) |
| Database | PostgreSQL 18 |
| Data Access | MyBatis-Plus 3.5.16 + custom XML mappers |
| Migrations | Liquibase |
| API Documentation | Springdoc OpenAPI 3 / Swagger UI |
| Build Tool | Gradle |

---

## Getting Started

### Prerequisites
- **Java 21** (JDK 21)
- **PostgreSQL 16+** running locally (or via Docker)
- A **RapidAPI** key subscribed to [50k Radio Stations](https://rapidapi.com/herihermwn/api/50k-radio-stations/playground) (for syncing fresh data)

### 1. Create the database
```sql
CREATE DATABASE orbitalfm;
```

### 2. Configure environment variables
Copy `.env.example` to `.env` and fill in your credentials:
```bash
cp .env.example .env
```

```properties
DATABASE_HOST=localhost
DATABASE_PORT=5432
DATABASE_NAME=orbitalfm
DATABASE_USER=postgres
DATABASE_PASSWORD=your_password

RAPID_API_KEY=your_rapidapi_key
RAPID_API_HOST=50k-radio-stations.p.rapidapi.com
```

### 3. Run the server
```bash
./gradlew bootRun
```
Liquibase automatically applies all schema migrations on startup.

Open Swagger UI in your browser:
- **Swagger UI:** `http://localhost:8080/swagger-ui.html`
- **OpenAPI JSON:** `http://localhost:8080/v3/api-docs`

### 4. Ingest initial data (via Swagger or `curl`)
Run in dependency order:
```bash
curl -X POST http://localhost:8080/api/v1/sync/countries
curl -X POST http://localhost:8080/api/v1/sync/states
curl -X POST http://localhost:8080/api/v1/sync/cities
curl -X POST http://localhost:8080/api/v1/sync/languages
curl -X POST http://localhost:8080/api/v1/sync/genres

# Resumable station sync (100 stations per page; refreshes city radio counts automatically)
curl -X POST "http://localhost:8080/api/v1/sync/radios?startPage=1&maxPages=5"
```

---

## REST API Reference

All paginated endpoints return a consistent `ApiPageResponse<T>` envelope:

```json
{
  "data": [ ... ],
  "meta": {
    "page": 1,
    "limit": 20,
    "total": 240,
    "totalPages": 12
  }
}
```

### Stations
| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `GET` | `/api/v1/stations` | Search & filter playable stations (`search`, `countryCode`, `cityExternalId`, `genre`, `languageCode`, `orderBy`, `orderDir`, `page`, `size`) |
| `GET` | `/api/v1/stations/leaderboard` | Global or per-country top stations (`countryCode`, `page`, `size`) |
| `GET` | `/api/v1/stations/nearby` | Haversine nearby playable stations (`latitude`, `longitude`, `radiusKm`, `page`, `size`) |
| `GET` | `/api/v1/stations/{id}` | Station details including streams and languages |
| `GET` | `/api/v1/stations/{id}/streams` | Paginated audio stream URLs (`codec`, `bitrate`, `isHttps`, `works`) |

### Geography & Taxonomy
| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `GET` | `/api/v1/cities/globe` | Antimeridian-safe bounding-box city beacons (`minLat`, `maxLat`, `minLon`, `maxLon`, `limit`) |
| `GET` | `/api/v1/cities/popular` | Top cities ranked by total station `global_popularity` (`limit`) |
| `GET` | `/api/v1/cities/{stateId}` | Paginated cities for a state (`search`, `page`, `size`) |
| `GET` | `/api/v1/countries` | Paginated countries (`search`, `orderBy`, `orderDir`) |
| `GET` | `/api/v1/countries/popular` | Top countries ranked by total station `global_popularity` (`limit`) |
| `GET` | `/api/v1/states/{countryId}` | Paginated states for a country |
| `GET` | `/api/v1/genres` | Paginated genres (`orderBy=radioCount`, `orderDir=DESC`) |
| `GET` | `/api/v1/languages` | Paginated languages |

### Sync / Ingestion
| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `POST` | `/api/v1/sync/{resource}` | Sync `countries`, `states`, `cities`, `languages`, `genres`, or `all` |
| `POST` | `/api/v1/sync/radios` | Resumable paged station sync (`startPage`, `maxPages`) + city count refresh |

---

## Project Structure

```text
src/main/
├── java/com/saw/orbitalfm/
│   ├── OrbitalfmApplication.java
│   ├── client/          # RapidApiClient (Spring RestClient + rate limiting)
│   ├── config/          # MyBatis-Plus, OpenAPI, RapidAPI properties
│   ├── controller/      # REST controllers (/api/v1/*)
│   ├── mapper/          # MyBatis Mapper interfaces
│   ├── model/           # Entities, ApiPageResponse, external/request/response DTOs
│   ├── service/         # Query services + idempotent ingestion services
│   └── util/            # Query normalization utilities
└── resources/
    ├── application.yaml
    ├── db/changelog/    # Liquibase ordered SQL schema migrations
    └── mapper/          # MyBatis XML mappers
```

---

## Engineering Highlights & Challenges Solved

- **Antimeridian-Safe Geo Bounding Boxes:** Standard `longitude BETWEEN minLon AND maxLon` fails whenever a 3D globe camera spans the 180°/-180° Pacific date line (where `minLon > maxLon`). Both `/api/v1/cities/globe` and `/api/v1/stations/nearby` normalize longitude bounds and branch SQL to `(longitude >= minLon OR longitude <= maxLon)` when crossing the antimeridian.
- **Playable-Only Guarantee at the SQL Layer:** Filtering unplayable stations in client code breaks `meta.total` and creates half-empty pages. A shared MyBatis `<sql id="playableStationCondition">` (`EXISTS` against working, non-empty `station_streams`) guarantees exact pagination counts and ensures dead stations never surface in Discover, Globe, or Search.
- **Resumable Per-Page Ingestion:** Syncing 100k+ stations against rate-limited third-party APIs requires fault tolerance. Each page runs in its own `TransactionTemplate` with idempotent `ON CONFLICT (external_id) DO UPDATE` upserts, catches `429 Too Many Requests` gracefully, returns `nextPage` to resume cleanly, and refreshes denormalized `cities.radio_count` automatically.

---

## Build & Verify

```bash
./gradlew clean compileJava compileTestJava
./gradlew test
```

---

## License

This project is open source and available under the [MIT License](LICENSE).
