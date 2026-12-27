# Flash Ride — Frontend Guide

The Flash Ride web client lives in `frontend/` and is built with **React 19**, **Vite 8**, **React Router 7**, **Vanilla CSS** (custom design system), **Leaflet**, **Recharts**, **QRCode**, and **Lucide Icons**.

---

## 1. Design System

- **Palette**: Warm ivory (`#f6f5f1`) in light mode and obsidian slate (`#0b0e13`) in dark mode, paired with kinetic amber gold (`#c87f00` / `#f0ab1c`).
- **Typography**: `Plus Jakarta Sans` (display/headings), `Inter` (body copy), `JetBrains Mono` (booking IDs, vehicle plates, tabular fares).
- **Theme toggle**: Persisted in `localStorage` (`flashride_theme`) and respects `prefers-color-scheme` on first load.
- **Photography**: Custom cohesive studio automotive imagery stored under `frontend/public/images/`.

---

## 2. Folder Structure

```text
frontend/
├── public/
│   ├── favicon.svg
│   └── images/            # hero-car, city-ride, fleet-bike/mini/sedan/suv
├── src/
│   ├── api/
│   │   └── client.js      # Centralized Fetch wrapper, JWT injection, 401 handler
│   ├── components/
│   │   ├── BrandMark.jsx
│   │   ├── Footer.jsx
│   │   ├── LocationAutocomplete.jsx
│   │   ├── Navbar.jsx
│   │   ├── ProtectedRoute.jsx
│   │   ├── RideMap.jsx    # Leaflet map with real geocoded markers
│   │   └── StatusBadge.jsx
│   ├── context/
│   │   ├── AuthContext.jsx
│   │   ├── ThemeContext.jsx
│   │   └── ToastContext.jsx
│   ├── pages/
│   │   ├── AdminDashboard.jsx
│   │   ├── AuthPage.jsx
│   │   ├── BookRidePage.jsx
│   │   ├── CustomerDashboard.jsx
│   │   ├── DriverDashboard.jsx
│   │   ├── LandingPage.jsx
│   │   ├── NotFoundPage.jsx
│   │   ├── ProfilePage.jsx
│   │   ├── RideHistoryPage.jsx
│   │   └── RideTrackingPage.jsx
│   ├── App.jsx
│   ├── index.css          # Full Vanilla CSS design system
│   └── main.jsx
└── vite.config.js         # /api proxy -> http://127.0.0.1:8080
```

---

## 3. Route Map & Access Control

| Route | Component | Access |
| --- | --- | --- |
| `/` | `LandingPage` | Public |
| `/login` | `AuthPage` (login mode) | Public |
| `/register` | `AuthPage` (register mode: Rider or Driver+Vehicle) | Public |
| `/dashboard` | `CustomerDashboard` | `ROLE_CUSTOMER` |
| `/book` | `BookRidePage` | `ROLE_CUSTOMER` |
| `/history` | `RideHistoryPage` | `ROLE_CUSTOMER` |
| `/rides/:id` | `RideTrackingPage` | Authenticated owner (Customer, Driver, Admin) |
| `/driver` | `DriverDashboard` | `ROLE_DRIVER` |
| `/admin` | `AdminDashboard` | `ROLE_ADMIN` |
| `/profile` | `ProfilePage` | Any authenticated role |

Unauthenticated visitors to private routes are redirected to `/login` with return path preserved. Users attempting to access another role's portal are redirected to their own home portal.

---

## 4. Environment Configuration

- By default, `frontend/src/api/client.js` calls `/api`, which `vite.config.js` proxies to `http://127.0.0.1:8080`.
- For standalone production deployment (e.g., separate frontend hosting), set `VITE_API_BASE_URL` (for example `https://api.flashride.in`) at build time and configure matching `CORS_ALLOWED_ORIGINS` on the backend.

---

## 5. Key UI Notes & Limitations

- **Maps & Tracking**: `RideMap.jsx` renders real geocoded pickup and destination coordinates on CARTO light/dark Leaflet tiles with a straight-line corridor indicator. It intentionally labels itself as coordinate-based because the backend does not expose a live vehicle GPS WebSocket/SSE stream.
- **UPI QR Codes**: Generated client-side with the `qrcode` package from the backend's `upiUri`, so payment QR codes remain scannable even without external QRServer access.
- **Dev Quick-Fill**: Visible only when `import.meta.env.DEV` is true (never included in production builds).
