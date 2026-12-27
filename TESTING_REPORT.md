# Flash Ride — Testing & QA Report

All results below were executed and verified in this environment after the backend audit fixes, frontend implementation, and post-QA refinements.

---

## 1. Backend Automated Tests (`mvn test`)

Executed against Spring Boot `4.0.0`, Spring Security, Spring Data JPA, Hibernate `7.1.8`, and isolated in-memory H2 (`MODE=PostgreSQL`) using the `test` profile (`src/test/resources/application-test.properties`).

**Result**: `Tests run: 5, Failures: 0, Errors: 0, Skipped: 0 — BUILD SUCCESS`

| Test Suite / Case | Coverage Verified | Result |
| --- | --- | --- |
| `FlashRideApplicationTests.contextLoads` | Spring Boot context startup, JPA repository scanning, Security filter chain, Bean Validation | PASS |
| `FlashRideApiIntegrationTest.endToEndBookingRideCompletionAndReavailability` | Customer & driver registration/login, password hash excluded from JSON, vehicle search, **server-side fare tamper protection** (client `fare: 1` rejected and recalculated), double-booking `409 Conflict`, fixed active booking endpoint, driver `accept → start → complete (CASH)`, double-completion `409`, **vehicle re-availability after completion** (case-mismatch bug resolved), payment receipt lookup, real driver earnings aggregation | PASS |
| `FlashRideApiIntegrationTest.securityPreventsIdorAndUnauthorizedRoleAccess` | Unauthenticated `401` JSON envelope, Customer blocked from `/driver/**` & `/admin/**` (`403`), Driver blocked from `/bookVehicle` (`403`), Customer 2 blocked from viewing/cancelling Customer 1's booking (`403`), Admin accesses `/admin/stats` (`200`) with real counts | PASS |
| `FlashRideApiIntegrationTest.cancellationPenaltyAndDriverBlockThresholdEnforced` | Customer 1st cancel (`₹0` penalty) releases vehicle, 2nd cancel applies 10% penalty, Driver blocked **on the 4th** daily cancellation (fixed off-by-one bug), subsequent booking of blocked driver's vehicle returns `409 Conflict` | PASS |
| `FlashRideApiIntegrationTest.validationAndDuplicateRegistrationReturnClean4xx` | Bean Validation returns `400` with field error map, duplicate mobile returns `409`, wrong password returns `401` | PASS |

### Bugs Caught & Fixed During Backend Testing
1. **`Customer.bookinglist` redundant join table**: Deleting bookings in test reset hit `customer_bookinglist` FK constraint — changed to `@OneToMany(mappedBy = "customer")` and removed redundant join-table mutations from `BookingService`.
2. **Jackson 3 constructor parameter mismatch on `BookingDTO`**: Omitting optional `distanceTravelled`, `fare`, `estimatedTime` fields returned `400 Bad Request` — aligned fields and constructor parameters to nullable `Integer`.

---

## 2. Backend Packaging & Startup

- `mvn -DskipTests package`: **BUILD SUCCESS** (`target/FlashRide-0.0.1-SNAPSHOT.jar`).
- Runtime startup (`--spring.profiles.active=dev`): Tomcat 11 started on port `8080`, persistent H2 PostgreSQL-mode DB initialized at `./data/flashride`, `DataInitializer` seeded **8 drivers, 8 vehicles, 3 customers, and 7 bookings** cleanly.

---

## 3. Frontend Build, Lint & Secret Scan

- `npm --prefix frontend run build`: **PASS** (Vite 8 production bundle compiled in `1.41s`).
- `npm --prefix frontend run lint`: **PASS** (`0 errors`, 12 non-blocking React Compiler/Fast Refresh advisories).
- Legacy secret grep across repository: **PASS** — zero hardcoded database passwords, LocationIQ keys, DistanceMatrix keys, or default JWT secrets remain in tracked files.

---

## 4. End-to-End Browser QA (`http://localhost:5173`)

Executed via automated browser session against the live Vite frontend proxied to the live Spring Boot `dev` backend.

### Round 1: Full End-to-End User Journeys

| Flow | Verification Detail | Result |
| --- | --- | --- |
| Landing Page (Light & Dark) | Live fleet loaded (`4 Cities`, `8 Vehicles ready now`, Flash Sedan / Mini / XL / Moto); all custom studio & hero images loaded; Dark theme toggle verified | PASS |
| Rider Registration | Registered `E2E Rider` (`9899112233`, Bengaluru); auto-login redirected to `/dashboard` | PASS |
| Ride Search & Booking | Searched `Indiranagar, Bengaluru → MG Road, Bengaluru` (`4.8 km · ~10 mins`, 4 Bengaluru vehicles: `₹38`–`₹114`); booked Flash Sedan Prime (`₹86`) | PASS |
| Ride Details (`/rides/8`) | Verified `BOOKED` badge, step `01 BOOKED` active, driver `Vikram Reddy` (`9123456780`), plate `KA-01-FR-4821`, distance `5 km`, fare `₹86` | PASS |
| Ride History (`/history`) | Confirmed `#8` appeared in table (`1 of 1 trip(s)`) with accurate route, vehicle, date, fare, and status | PASS |
| Ride Cancellation | Cancelled via modal (`₹0` penalty); status updated to `CANCELLED BY RIDER` and toast confirmed vehicle release | PASS |
| Driver Console (`/driver`) | Signed in as `9123456780`; verified `₹108` UPI earnings, `KA-01-FR-4821` vehicle panel, and completed ride `#1` | PASS |
| Admin Dashboard (`/admin`) | Signed in as `9000000001`; verified `₹1,875` total revenue, `7` total rides, `12` users, `8/8` fleet, all 4 Recharts SVGs, and Drivers tab with `Activate`/`Block` controls | PASS |

### Defects Found in Round 1 → Fixed & Re-Verified (Round 2: ALL PASS)

| Defect Found | Fix Applied | Round 2 Verification |
| --- | --- | --- |
| CARTO basemap showed `"API KEY REQUIRED"` watermark | Switched `RideMap.jsx` to free OpenStreetMap tiles (`tile.openstreetmap.org`) with dark-mode CSS filter | **PASS** — 16/16 OSM street map tiles loaded cleanly |
| Header `"Log in"` link from `/register` left `"Create account"` tab active | Added distinct `key="login"` / `key="register"` props to `AuthPage` routes in `App.jsx` | **PASS** — Tab immediately switches to `"Sign in"` |
| `"Default city"` autocomplete occluded Password field | Added `Escape`/`Tab` and `onBlur` close handlers to `LocationAutocomplete.jsx` | **PASS** — Pressing `Tab` closes dropdown and unblocks Password |
| Mobile hamburger button visible at `1280px` desktop | Fixed CSS cascade specificity (`.btn.mobile-menu-btn`) in `index.css` | **PASS** — Hidden on desktop |
| Flash Moto read `"Up to 1 seats"` | Proper singular/plural label in `LandingPage.jsx` | **PASS** — Reads `"Up to 1 seat"` |
| Expected `404` on `/api/customer/active-booking` for idle riders | Derived active ride from already-fetched `/customer/bookings` on `CustomerDashboard.jsx` | **PASS** — 0 console/network errors on `/dashboard` |
| Admin payment donut chart lacked persistent legend | Added Recharts `<Legend />` with INR totals in `AdminDashboard.jsx` | **PASS** — Displays `CASH (₹444)` and `UPI (₹1,431)` |
| Minor copy/toast polish (`"cancelled by customer"`, auto-refresh text on cancelled ride, toast covering Save button) | Updated `RideTrackingPage.jsx` copy & moved `.toast-stack` below sticky navbar | **PASS** — Reads `"cancelled by the rider."`, auto-refresh note hidden |

---

## 5. Untested / Environment-Dependent Paths

- **Live Supabase PostgreSQL connection**: Not executed against the user's remote Supabase instance to avoid altering production data or using exposed legacy credentials; PostgreSQL compatibility was exercised via H2 `MODE=PostgreSQL` and the idempotent migration SQL is provided at `src/main/resources/db/migration/V1__baseline_schema_and_indexes.sql`.
- **Live LocationIQ / DistanceMatrix / SMTP**: Tested via built-in coordinate directory, Haversine road-factor fallback, and null-safe `MailService` skip because external API keys were intentionally removed from version control.
- **Interactive driver ride completion UI with live UPI QR modal**: Backend completion & UPI/Cash persistence are covered by automated tests; the frontend UPI QR modal (`qrcode`) compiles cleanly and renders from backend `upiUri`.
