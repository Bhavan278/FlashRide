# Flash Ride — Setup & Installation Guide

## 1. Prerequisites

- **Java 17+** (tested with OpenJDK 21)
- **Apache Maven 3.9+** (`mvn` or `./mvnw`)
- **Node.js 20+** and **npm 10+**
- **PostgreSQL** (optional for local `dev` profile; required for `prod` profile / Supabase)

---

## 2. Environment Variables

Copy `.env.example` to `.env` (never commit `.env`):

| Variable | Required in `prod` | Description |
| --- | --- | --- |
| `DB_URL` | Yes | JDBC URL, e.g., `jdbc:postgresql://<host>:5432/postgres?sslmode=require` |
| `DB_USERNAME` | Yes | Database username |
| `DB_PASSWORD` | Yes | Database password |
| `DB_DRIVER` | No | Default `org.postgresql.Driver` |
| `JPA_DDL_AUTO` | No | Default `update` (consider `validate` once migrations are applied) |
| `JWT_SECRET` | Yes | Random signing secret, minimum **32 characters** |
| `JWT_EXPIRATION_MS` | No | Token TTL in ms (default `86400000` = 24h) |
| `CORS_ALLOWED_ORIGINS` | No | Comma-separated frontend origins |
| `LOCATIONIQ_API_KEY` | No | Enables live LocationIQ geocoding/reverse-geocoding (otherwise uses built-in city directory) |
| `DISTANCEMATRIX_API_KEY` | No | Enables live road distances/durations (otherwise uses Haversine road-factor estimate) |
| `FLASHRIDE_ADMIN_MOBILE` | No | Optional admin bootstrap login mobile |
| `FLASHRIDE_ADMIN_PASSWORD` | No | Optional admin bootstrap password |
| `FLASHRIDE_SEED_DEMO` | No | Defaults to `false` (`true` only in `application-dev.properties`) |
| `VITE_API_BASE_URL` | No | Frontend API base URL (defaults to `/api` via Vite dev proxy) |

> **Action Recommended for Existing Supabase Setup**: Because the original repository's `application.properties` previously contained hardcoded credentials and API keys in Git history, rotate your Supabase database password, LocationIQ key, and DistanceMatrix key before deploying publicly.

---

## 3. Running Locally (Quick Start — Dev Profile)

The `dev` profile uses a persistent file-based H2 database in PostgreSQL compatibility mode (`./data/flashride`) and automatically seeds 8 drivers, 8 vehicles across Bengaluru/Hyderabad/Mumbai/Delhi, 3 customers, and 7 historical bookings on first boot.

### Backend

```bash
mvn -Pdev spring-boot:run -Dspring-boot.run.profiles=dev
```

Or build and run the local dev JAR (note `-Pdev` includes H2; default production build excludes H2):

```bash
mvn -Pdev -DskipTests package
java -jar target/FlashRide-0.0.1-SNAPSHOT.jar --spring.profiles.active=dev
```

Backend listens on `http://localhost:8080`. Health check: `GET http://localhost:8080/health`.

### Dev Sandbox Accounts (seeded only under `dev` profile)

| Role | Mobile | Password |
| --- | --- | --- |
| Customer | `9876543210` | `Customer@123` |
| Driver | `9123456780` | `Driver@123` |
| Admin | `9000000001` | `Admin@123` |

### Frontend

```bash
cd frontend
npm install
npm run dev
```

Frontend serves on `http://localhost:5173` and proxies `/api` to `http://127.0.0.1:8080`.

---

## 4. Running Against PostgreSQL / Supabase

1. Run the idempotent additive SQL script `src/main/resources/db/migration/V1__baseline_schema_and_indexes.sql` against your database if you want explicit columns and indexes applied beforehand.
2. Export environment variables (`DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `JWT_SECRET`, and optional API keys).
3. Start the backend with the default/`prod` profile:

```bash
export SPRING_PROFILES_ACTIVE=prod
export DB_URL="jdbc:postgresql://<host>:5432/postgres?sslmode=require"
export DB_USERNAME="<user>"
export DB_PASSWORD="<password>"
export JWT_SECRET="<strong-32plus-char-secret>"
java -jar target/FlashRide-0.0.1-SNAPSHOT.jar
```

---

## 5. Building & Running Automated Tests

```bash
# Backend integration & security tests (isolated in-memory H2)
mvn test

# Frontend production build & lint
npm --prefix frontend run build
npm --prefix frontend run lint
```

---

## 6. Troubleshooting

- **Maven Central HTTP 429**: If Maven Central rate-limits downloads on a shared network, configure the Google Cloud Maven Central mirror (`https://maven-central.storage-download.googleapis.com/maven2/`) in `~/.m2/settings.xml`.
- **Port 8080 already in use**: Set `SERVER_PORT=8081` and update `frontend/vite.config.js` proxy target accordingly.
- **CORS error in production**: Add your exact deployed frontend origin to `CORS_ALLOWED_ORIGINS`.
