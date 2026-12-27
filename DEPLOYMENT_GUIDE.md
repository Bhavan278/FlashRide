# Flash Ride — Production Deployment Guide (Neon + Render + Vercel)

**Target Branch:** `feature/full-stack-flashride` (`swamy-89/FlashRide`)  
**Estimated Cost:** **$0 / month** (free tiers, no credit card required)

```text
Browser (Desktop / Mobile)
        │  HTTPS
        ▼
  Vercel Hobby (React 19 + Vite SPA + SPA rewrites)
        │  VITE_API_BASE_URL (HTTPS + CORS)
        ▼
  Render Free Web Service (Spring Boot Docker, 512 MB RAM)
        │  JDBC SSL
        ▼
  Neon Free PostgreSQL (1 GB, no 30-day expiry)
```

> **Pre-Deployment Security Step (Mandatory):** Before creating production services, rotate your old Supabase database password, LocationIQ API key, and DistanceMatrix API key (they remain in historical commit `ec451d8` on Git). Never reuse old credentials.

---

## Step 1 — Create Free Neon PostgreSQL Database

1. Sign in at https://neon.tech and click **New Project** (no credit card required).
   - **Project name:** `flashride-prod`
   - **Region:** Closest to your users (e.g., **AWS Asia Pacific (Singapore) `ap-southeast-1`** or Mumbai if available — match Render region!)
   - **Plan:** Free (`$0/mo`, 1 GB storage, 100 CU-hours/mo).
2. Copy the **Connection details** (choose **Java / JDBC** or parse the Postgres URI):
   - **Host:** `<ep-name>.ap-southeast-1.aws.neon.tech`
   - **Database:** `neondb`
   - **Username:** `<neon-role>`
   - **Password:** `<neon-password>`
   - **JDBC URL format:**
     ```text
     jdbc:postgresql://<ep-name>.ap-southeast-1.aws.neon.tech:5432/neondb?sslmode=require
     ```
     *(If using a pooled host containing `-pooler`, keep `?sslmode=require`.)*
3. *(Optional)* Hibernate creates tables automatically on first boot (`JPA_DDL_AUTO=update`). You may also run `src/main/resources/db/migration/V1__baseline_schema_and_indexes.sql` in the Neon **SQL Editor** once tables exist to add lookup indexes.

---

## Step 2 — Deploy Backend on Render (Free Docker Web Service)

1. Sign in at https://render.com with your GitHub account.
2. Click **New → Blueprint** (or **New → Web Service** manually):
   - **Repository:** `swamy-89/FlashRide`
   - **Branch:** `feature/full-stack-flashride`
   - **Runtime:** Docker (`Dockerfile` in repo root)
   - **Instance Type:** **Free** (`$0/month`, 0.1 CPU, 512 MB RAM)
   - **Region:** Singapore (same region as Neon)
   - **Health Check Path:** `/health`
   - *Note:* [render.yaml](render.yaml) pre-fills all of these automatically when using **New → Blueprint**.
3. Set these **Environment Variables** in Render (keep secrets private, never commit them):

| Key | Value | Notes |
| --- | --- | --- |
| `SPRING_PROFILES_ACTIVE` | `prod` | Activates PostgreSQL-only `application-prod.properties`; disables H2 & `DevDataSeeder` |
| `DB_URL` | `jdbc:postgresql://<neon-host>:5432/neondb?sslmode=require` | From Step 1 |
| `DB_USERNAME` | `<neon-username>` | From Step 1 |
| `DB_PASSWORD` | `<neon-password>` | From Step 1 |
| `DB_DRIVER` | `org.postgresql.Driver` | Explicit PostgreSQL driver |
| `JPA_DDL_AUTO` | `update` | Creates schema on first boot; change to `validate` afterward if desired |
| `JWT_SECRET` | *(click Generate or random 48+ char secret)* | Backend refuses to boot in `prod` if missing or `< 32` chars |
| `JWT_EXPIRATION_MS` | `86400000` | 24 hours |
| `CORS_ALLOWED_ORIGINS` | `https://<your-vercel-app>.vercel.app` | Update immediately after Step 3 (exact HTTPS URL, no trailing slash) |
| `FLASHRIDE_ADMIN_MOBILE` | `<your-10-digit-admin-mobile>` | Bootstraps your single production `ADMIN` login |
| `FLASHRIDE_ADMIN_PASSWORD` | `<strong-unique-12plus-char-password>` | Must be at least 8 characters |
| `FLASHRIDE_SEED_DEMO` | `false` | Demo seeder is also gated behind `@Profile("dev")` |
| `LOCATIONIQ_API_KEY` | *(optional — rotated key)* | Leave blank to use built-in Indian city directory |
| `DISTANCEMATRIX_API_KEY` | *(optional — rotated key)* | Leave blank to use Haversine road-factor estimation |

4. Deploy and wait for the build to turn **Live** (~2–4 minutes first time).
5. Note your backend URL, e.g.: `https://flashride-api.onrender.com`
6. Verify health check:
   ```text
   https://flashride-api.onrender.com/health
   ```
   Expected JSON (`HTTP 200`):
   ```json
   {
     "statuscode": 200,
     "message": "FlashRide API is healthy",
     "data": { "status": "UP", "service": "FlashRide API", ... }
   }
   ```

> **Free-tier cold-start note:** Render Free spins down after 15 minutes without traffic. The first request after idle takes ~45–60 seconds to wake. Open `/health` shortly before interviews or CV demos if you want instant response time.

---

## Step 3 — Deploy Frontend on Vercel Hobby

1. Sign in at https://vercel.com with GitHub.
2. Click **Add New → Project** and select `swamy-89/FlashRide`.
3. Configure:
   - **Production Branch:** `feature/full-stack-flashride` *(in Project Settings → Git if Vercel defaults to `main`)*
   - **Root Directory:** `frontend`
   - **Framework Preset:** `Vite`
   - **Build Command:** `npm run build`
   - **Output Directory:** `dist`
4. Add Environment Variable:
   - **Key:** `VITE_API_BASE_URL`
   - **Value:** `https://flashride-api.onrender.com` *(your exact Render URL, no trailing slash, no `/api` suffix)*
5. Click **Deploy**. [frontend/vercel.json](frontend/vercel.json) automatically handles SPA fallback rewrites so refreshing `/dashboard`, `/book`, `/rides/1`, `/driver`, `/admin`, `/login`, or `/register` returns `200 OK` instead of `404`.
6. Copy your live frontend URL, e.g.: `https://flash-ride-xxxx.vercel.app`.

---

## Step 4 — Connect CORS on Render

1. Go back to **Render → flashride-api → Environment**.
2. Set `CORS_ALLOWED_ORIGINS` to your exact Vercel URL (e.g., `https://flash-ride-xxxx.vercel.app`; comma-separate if you later add a custom domain).
3. Save — Render automatically restarts with the updated CORS origin.

---

## Step 5 — Register 4 Showcase Drivers & Vehicles (Strong Credentials)

Because production disables demo seeding and exposes no hardcoded passwords, register 4 clean showcase driver-partners through **`https://<your-vercel-app>/register` → Driver & vehicle** tab using unique strong passwords stored in your password manager:

| # | City | Category | Suggested Vehicle Name | Model | Seats | Rate (INR/km) | Sample Plate |
| --- | --- | --- | --- | --- | --- | --- | --- |
| 1 | `Bengaluru` | `SEDAN` | `Flash Sedan Prime` | `Hyundai Ioniq 6 EV` | `4` | `18` | `KA-01-FR-4821` |
| 2 | `Bengaluru` | `MINI` | `Flash Mini Go` | `Tata Tiago EV` | `4` | `12` | `KA-03-FR-1190` |
| 3 | `Bengaluru` | `SUV` | `Flash XL Electric` | `Kia EV6 AWD` | `6` | `24` | `KA-05-FR-7720` |
| 4 | `Bengaluru` | `BIKE` | `Flash Moto Swift` | `Ather 450X` | `1` | `8` | `KA-04-FR-3309` |

*(Optional: register additional drivers in `Hyderabad`, `Mumbai`, or `Delhi` so multi-city corridors also appear on the landing page.)*

---

## Step 6 — Post-Deployment Verification Checklist

Test on both **desktop** and **mobile** browsers:

1. `GET <backend-url>/health` returns HTTP `200` with `"status":"UP"`.
2. Open `<frontend-url>` — landing page displays your 4 live vehicle categories and all images load.
3. Refresh directly on `/login`, `/register`, `/dashboard`, and `/book` — zero 404s.
4. Register a test **Rider** account (e.g., Bengaluru) → lands on `/dashboard`.
5. Book a ride (`Indiranagar, Bengaluru → MG Road, Bengaluru`) → verify OpenStreetMap tiles, route markers, and fare calculation → confirm booking → lands on `/rides/<id>`.
6. Sign in as the assigned **Driver** → verify ride request appears → click **Accept ride** → **Start trip** → **Complete (UPI or Cash)** → verify UPI QR renders and earnings update.
7. Sign in as your **Admin** (`FLASHRIDE_ADMIN_MOBILE` / `FLASHRIDE_ADMIN_PASSWORD`) → verify `/admin` KPIs, Recharts graphs, and Drivers tab show live PostgreSQL data.
8. Confirm `/api` is **not** called and zero CORS or console errors appear in DevTools.
9. *(Optional hardening)* Once tables are created and verified, switch Render's `JPA_DDL_AUTO` from `update` to `validate`.
