# OrbitalFM — Project Guidelines

Working guide for developing **OrbitalFM** (`com.saw.obitalfm`) with Spring Boot, PostgreSQL, Liquibase, and MyBatis.
*(For architecture details, RapidAPI ingestion flow, and agent rules, see [AGENTS.md](file:///Users/saw/Projects/Spring/obitalfm/AGENTS.md)).*

---

## 1. Tech Stack & Conventions

- **Runtime & Build:** Java 21, Spring Boot `4.0.10`, Gradle, HikariCP, Lombok.
- **Database & Migrations:** PostgreSQL `18.3`, Liquibase `5.0.4`, MyBatis (`mybatis-spring-boot-starter:4.0.1`).
- **Models (`com.saw.obitalfm.model`):**
  - Use plain `@Data` classes (add `@ToString.Exclude` only for sensitive fields).
  - Map external API IDs onto `externalId` (avoid `@JsonAlias("id")` on internal primary key `id`).
  - Keep `ApiPageResponse<T>` with `data` and `meta` (`page`, `limit`, `total`, `totalPages`) — omit `success` and let HTTP status codes indicate success/failure.
- **Secrets & Config:** Store database and RapidAPI credentials in `.env` (gitignored) and bind them in `application.yaml`. Never commit API keys or passwords.

---

## 2. Liquibase & Schema Rules

- **Explicit Ordering (`schema-root.yaml`):** Do not use `includeAll` or numeric filename prefixes. List each `.sql` file explicitly with `relativeToChangelogFile: true` in parent-before-child order:
  1. `countries`
  2. `states`
  3. `cities`
  4. `languages`
  5. `genres`
  6. `stations`
  7. `station_streams`
  8. `station_languages`
  9. `station_country_popularity`
- **Unique Changeset IDs:** Give every `--changeset orbitalfm:<id>` a unique ID that matches the table or index it creates.
- **Schema Changes:**
  - Early local dev: if resetting a failed migration, drop affected tables along with `databasechangelog` and `databasechangeloglock` before re-running.
  - Shared/populated DB: add new forward-only `--changeset` entries rather than modifying executed ones.

---

## 3. MyBatis Setup & Upserts

- **Configuration (`application.yaml`):** Place MyBatis properties under top-level `mybatis:` (not `spring.mybatis:`):
  ```yaml
  mybatis:
    mapper-locations: classpath:mapper/**/*.xml
    type-aliases-package: com.saw.obitalfm.model
  ```
- **Mapper Scanning:** Enable `@MapperScan("com.saw.obitalfm.mapper")` and keep matching XML files under `src/main/resources/mapper/`.
- **Idempotent Writes:** Use `INSERT INTO ... ON CONFLICT (...) DO UPDATE` in MyBatis XML so repeated sync runs update existing rows cleanly without duplicate key errors.

---

## 4. Recommended Implementation Order

1. **Startup & Migrations:** Verify Spring Boot starts cleanly, Liquibase applies all changesets, and MyBatis scans mappers without warnings.
2. **Reference Tables First:** Implement mapper interfaces + XML upserts and paginate (`page` through `totalPages`) from RapidAPI for `countries`, `states`, `cities`, `languages`, and `genres`.
3. **Stations & Child Tables:** Sync `stations`, then upsert `station_streams`, `station_languages`, and `station_country_popularity` linked to parent stations.
4. **Scheduled Sync & Guardrails:** Add `@Scheduled` sync jobs with logging, page limits/safety bounds, and error/retry handling.
5. **Read APIs:** Expose REST endpoints querying indexed PostgreSQL tables (by country, city, genre, language, popularity, or coordinates/bounding box).

---

## 5. Working in Antigravity

- Tackle one vertical slice per prompt (e.g., one mapper + XML upsert at a time).
- Include the full stack trace, failing `--changeset`, and SQL statement when debugging errors.
- Restate core constraints (`@Data` classes, `ApiPageResponse` without `success`, explicit `include` order) when starting a new thread.