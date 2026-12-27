# Flash Ride — REST API Documentation

Base URL (local dev): `http://localhost:8080` (Vite frontend proxies `/api/*` → `http://127.0.0.1:8080/*`).

All endpoints return the standard `ResponseStructure<T>` envelope (except two legacy cancellation endpoints retained for backward compatibility):

```json
{
  "statuscode": 200,
  "message": "Human-readable status message",
  "data": { ... }
}
```

Authentication uses stateless Bearer JWT tokens obtained from `POST /auth/login`:

```http
Authorization: Bearer <jwt-token>
```

---

## 1. Public & Health Endpoints

| Method | Path | Description |
| --- | --- | --- |
| `GET` | `/health` | Service status + whether external geocoding/distance API keys are configured |
| `GET` | `/locations/search?q=<query>` | Location autocomplete search (proxies LocationIQ when configured; falls back to curated city directory) |
| `GET` | `/vehicles/categories` | Aggregated ride categories (`BIKE`, `MINI`, `SEDAN`, `SUV`, `AUTO`), minimum rates, capacities, available counts |
| `GET` | `/vehicles/public?city=<optional>` | Available fleet summary without exposing driver PII (mobile/email/UPI) |

---

## 2. Authentication (`/auth`)

| Method | Path | Auth | Request / Response |
| --- | --- | --- | --- |
| `POST` | `/auth/register/customer` | Public | Body: `RegisterCustomerDTO` (`name`, `age`, `gender`, `mobileNo`, `emailId`, `city` or `latitude`/`longitude`, `password`). Returns `201 Created` or `409 Conflict` if mobile exists. |
| `POST` | `/auth/register/driver` | Public | Body: `RegisterDriverVehicleDTO` (driver + vehicle fields + `password`). Returns `201 Created`. |
| `POST` | `/auth/login` | Public | Body: `{ "mobileNo": 9876543210, "password": "..." }`. Returns `AuthResponseDTO` (`token`, `tokenType`, `role`, `mobileNo`, `profileId`, `name`, `email`, `expiresInMs`). Returns `401` on invalid credentials. |
| `GET` | `/auth/me` | Authenticated | Returns current user's profile, role, and vehicle (for drivers) — never returns password hash. |
| `PUT` | `/auth/change-password` | Authenticated | Body: `{ "currentPassword": "...", "newPassword": "..." }`. Validates current password and updates BCrypt hash. |

---

## 3. Customer Endpoints (`/customer` — `ROLE_CUSTOMER`)

All customer endpoints derive identity strictly from the authenticated JWT token (client-supplied `mobileNo` or `custid` params on legacy aliases are ignored to prevent IDOR).

| Method | Path | Description |
| --- | --- | --- |
| `POST` | `/customer/registercustomer` | Legacy public registration alias (`201 Created`) |
| `GET` | `/customer/profile` | Fetch logged-in rider profile |
| `PUT` | `/customer/profile` | Update `name`, `age`, `gender`, `emailId`, `currentLoc` |
| `DELETE` | `/customer/deletecustomer` | Delete account (`409 Conflict` if active or historical bookings exist) |
| `GET` | `/customer/findcustomer` | Legacy alias for `/customer/profile` |
| `GET` | `/customer/seeavailableVehicles?source=<opt>&destination=<req>` | Resolves coordinates, calculates distance/ETA/fares, returns available vehicles matching source city |
| `GET` | `/customer/active-booking` | Returns active `BookingResponseDTO` or `404` when idle |
| `GET` | `/customer/seeactivebookings` | Fixed legacy alias returning active `BookingResponseDTO` |
| `GET` | `/customer/bookings` | Complete ride history (newest first) with driver & vehicle summaries |
| `POST` | `/customer/bookings/{bookingId}/cancel` | Cancels booking owned by rider, applies progressive penalty (`0%` / `10%` / `20%`), releases vehicle back to `AVAILABLE` |
| `POST` | `/customer/customercancelbooking?bookingid=<id>` | Legacy cancellation alias enforcing JWT ownership |

---

## 4. Booking Endpoints

| Method | Path | Auth | Description |
| --- | --- | --- | --- |
| `POST` | `/bookVehicle` | `ROLE_CUSTOMER` | Creates booking atomically (pessimistic lock on vehicle), enforces single active ride per customer, verifies vehicle/driver availability, **recalculates distance & fare server-side** (min ₹30). Returns `201 Created` with `BookingResponseDTO`. |
| `GET` | `/bookings/{id}` | Customer owner / Driver owner / Admin | Returns `BookingResponseDTO` including pickup/destination coordinates, vehicle, driver, and fare details. `403` for unrelated users. |

---

## 5. Driver Endpoints (`/driver` — `ROLE_DRIVER`)

| Method | Path | Description |
| --- | --- | --- |
| `POST` | `/driver/savedriver` | Legacy public driver registration alias (`201 Created`) |
| `GET` | `/driver/finddriver` | Fetch logged-in driver entity |
| `GET` | `/driver/profile` | Fetch driver profile together with linked `vehicle` |
| `PUT` | `/driver/profile` | Update driver details, UPI ID, operating city, and `pricePerKM` |
| `PUT` | `/driver/status?status=AVAILABLE\|OFFLINE` | Toggle driver availability (blocked if status is `BLOCKED` or active ride exists) |
| `PUT` | `/driver/updatedrivervehicleloc?latitude=<lat>&longitude=<lon>` | Reverse-geocodes coordinates and updates vehicle `currentCity` |
| `DELETE` | `/driver/deletedriver` | Delete driver account (`409` if rides exist) |
| `GET` | `/driver/bookings` | All bookings assigned to driver's vehicle (newest first) |
| `GET` | `/driver/earnings` | Aggregated `totalEarnings`, `upiEarnings`, `cashEarnings`, ride counts, and status |
| `PUT` | `/driver/bookings/{bookingId}/accept` | Transitions `BOOKED` → `ACCEPTED` |
| `PUT` | `/driver/bookings/{bookingId}/start` | Transitions `ACCEPTED`/`BOOKED` → `IN_PROGRESS` |
| `PUT` | `/driver/completeride?bookingId=<id>&paymentType=CASH\|UPI` | Completes ride, settles pending penalties, creates `Payment`, frees vehicle to `AVAILABLE`. For `UPI`, returns `upiUri` and best-effort QR bytes. |
| `POST` | `/driver/bookings/{bookingId}/cancel` | Cancels assigned booking, frees vehicle & customer flag. Blocks driver automatically on 4th cancellation in a single day. |
| `POST` | `/driver/cancelbooking?bookingId=<id>` | Legacy cancellation alias enforcing JWT ownership |

---

## 6. Payment Endpoints (`/payments` — Authenticated)

| Method | Path | Description |
| --- | --- | --- |
| `GET` | `/payments/my` | Customer sees own payments; Driver sees collections; Admin sees all |
| `GET` | `/payments/booking/{bookingId}` | Authorized receipt lookup for customer owner, driver owner, or admin |

---

## 7. Admin Operations Endpoints (`/admin` — `ROLE_ADMIN`)

| Method | Path | Description |
| --- | --- | --- |
| `GET` | `/admin/stats` | Aggregated KPIs, status breakdown, payment-type split, vehicle-class counts, and daily revenue trend |
| `GET` | `/admin/users` | User directory (ID, mobile number, role — never returns password hashes) |
| `GET` | `/admin/customers` | All customer profiles |
| `GET` | `/admin/drivers` | All driver profiles joined with vehicle metadata |
| `PUT` | `/admin/drivers/{id}/status?status=AVAILABLE\|OFFLINE\|BLOCKED` | Activate, pause, or block a driver account |
| `GET` | `/admin/vehicles` | Full vehicle fleet registry |
| `GET` | `/admin/bookings` | All bookings across platform |
| `GET` | `/admin/payments` | All payment transactions across platform |

---

## 8. Standardized Status Values

- **Booking Status**: `BOOKED`, `ACCEPTED`, `IN_PROGRESS`, `COMPLETED`, `CANCELLED_BY_CUSTOMER`, `CANCELLED_BY_DRIVER` (legacy `PENDING`, `booked`, `cancelledByCustomer`, `cancelledByDriver` handled case-insensitively)
- **Payment Status**: `NOT_PAID`, `PAID`
- **Vehicle Availability**: `AVAILABLE`, `BOOKED`, `OFFLINE`
- **Driver Status**: `AVAILABLE`, `OFFLINE`, `BLOCKED`

---

## 9. Error Response Codes

| HTTP Status | Cause |
| --- | --- |
| `400 Bad Request` | Bean validation failures (`data` contains field→message map), invalid location, bad payment type, malformed payload |
| `401 Unauthorized` | Missing/expired/invalid JWT or bad login credentials |
| `403 Forbidden` | Insufficient role or attempting to access/modify another user's booking/payment |
| `404 Not Found` | Missing customer, driver, vehicle, booking, payment, or no active booking |
| `409 Conflict` | Duplicate mobile registration, double booking, blocked driver, invalid state transition, or protected deletion |
| `503 Service Unavailable` | External geocoding/distance API failure with no matching fallback |
| `500 Internal Server Error` | Unexpected server error (sanitized message; details logged server-side only) |
