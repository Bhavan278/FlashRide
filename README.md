# Flash Ride

A full-stack electric ride-booking platform built on **Java 17+ / Spring Boot 4.0.0**, **Spring Security (JWT + RBAC)**, **PostgreSQL**, and a **React 19 + Vite** web application.

---

## What Flash Ride Includes

- **Landing Page**: Editorial automotive showcase with live ride categories fetched directly from the backend, light/dark themes, and quick route search.
- **Authentication & RBAC**: Mobile-number + BCrypt password auth with stateless JWT tokens, `/auth/me` session hydration, password change, and strict role isolation across `CUSTOMER`, `DRIVER`, and `ADMIN`.
- **Rider Experience**: Dashboard with active ride banner and spending KPIs, autocomplete route search, server-recalculated fare comparison, interactive **Leaflet** coordinate maps, atomic vehicle booking, ride tracking stepper, cancellation with progressive penalty rules, ride history filtering, and profile management.
- **Driver Console**: Availability toggle (`AVAILABLE` / `OFFLINE`), operating city update, earnings breakdown (Cash vs UPI), incoming/active ride lifecycle actions (`Accept` → `Start` → `Complete`), client-side UPI QR generation, and daily 4-cancellation block enforcement.
- **Admin Operations Portal**: Live database KPIs, **Recharts** analytics (revenue trend, status breakdown, payment split, vehicle classes), driver activation/blocking controls, and fleet/user/booking/payment registries.

---

## Documentation Index

| Document | Contents |
| --- | --- |
| [PROJECT_ANALYSIS.md](PROJECT_ANALYSIS.md) | Phase 1 repository inspection, detected stack, domain schema, and transformation plan |
| [BACKEND_AUDIT.md](BACKEND_AUDIT.md) | Complete catalog of backend bugs, security flaws, and fixes applied |
| [API_DOCUMENTATION.md](API_DOCUMENTATION.md) | Full REST API contract, roles, payloads, statuses, and error codes |
| [FRONTEND_GUIDE.md](FRONTEND_GUIDE.md) | React/Vite architecture, design system, routing, and map/QR details |
| [SETUP_AND_INSTALLATION.md](SETUP_AND_INSTALLATION.md) | Local dev setup, environment variables, Supabase/PostgreSQL deployment |
| [DEPLOYMENT_GUIDE.md](DEPLOYMENT_GUIDE.md) | Production deployment guide for Neon PostgreSQL, Render Docker backend, and Vercel SPA |
| [TESTING_REPORT.md](TESTING_REPORT.md) | Automated backend test results, frontend build/lint, and browser E2E QA report |

---

## Quick Start

```bash
# 1. Start backend (dev profile with persistent H2 PostgreSQL-compat DB & sample fleet)
mvn -DskipTests package
java -jar target/FlashRide-0.0.1-SNAPSHOT.jar --spring.profiles.active=dev

# 2. Start frontend (in a separate terminal)
cd frontend && npm install && npm run dev
```

Open `http://localhost:5173`. See [SETUP_AND_INSTALLATION.md](SETUP_AND_INSTALLATION.md) for PostgreSQL/Supabase production configuration and dev sandbox accounts.

---

## Known Limitations

- **Live GPS Telemetry**: Maps plot real geocoded pickup/destination markers and straight-line corridor estimates; continuous vehicle GPS streaming requires a mobile/driver telemetry WebSocket feed not yet implemented.
- **External API Keys**: When `LOCATIONIQ_API_KEY` or `DISTANCEMATRIX_API_KEY` are unset, Flash Ride gracefully uses its built-in Indian metropolitan coordinate directory and Haversine road-factor estimation.
- **Email Notifications**: `MailService` safely skips SMTP delivery when no `JavaMailSender` host is configured.
