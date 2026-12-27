# Flash Ride — Project Analysis Report

## 1. Executive Summary

Flash Ride (`com.alpha:FlashRide`, version `0.0.1-SNAPSHOT`) is a Java Spring Boot ride-booking backend connected to PostgreSQL (hosted on Supabase in the existing configuration). Prior to this transformation:

- **Backend**: Present (~48 Java files covering entities, repositories, services, controllers, DTOs, exceptions, and JWT security), but containing startup-blocking bugs, missing getters/annotations, inconsistent status enums, IDOR/access-control gaps, dead code, and hardcoded credentials/API keys.
- **Frontend**: None existed in the repository.
- **Testing**: Only the default Spring Boot `contextLoads()` stub existed (`src/test/java/com/alpha/FlashRide/FlashRideApplicationTests.java`).
- **Documentation**: None existed (`README.md` absent).

---

## 2. Detected Technology Stack

| Layer | Technology | Version / Notes |
| --- | --- | --- |
| Language | Java | Target `17` (`pom.xml`), running on OpenJDK `21.0.13` in devbox |
| Backend Framework | Spring Boot | `4.0.0` (`spring-boot-starter-parent`) |
| Web Layer | Spring Web MVC | `spring-boot-starter-webmvc` |
| Persistence / ORM | Spring Data JPA / Hibernate | `spring-boot-starter-data-jpa` |
| Database | PostgreSQL | Driver `org.postgresql:postgresql` (Supabase pooler in original config) |
| Security | Spring Security + JWT | `spring-boot-starter-security` + `io.jsonwebtoken:jjwt-*` `0.12.6` |
| Email | Spring Mail | `spring-boot-starter-mail` (optional bean, no SMTP configured) |
| Build Tool | Apache Maven | `mvn` `3.9.15` (`./mvnw` targets `3.9.11`) |
| Dev Tools | Spring Boot DevTools | `restart.enabled=false` |
| External APIs | LocationIQ, DistanceMatrix.ai, QRServer | Geocoding/reverse geocoding, road distance/duration, UPI QR image |
| Node Toolchain (for new frontend) | Node.js / npm | `v22.23.5` / `npm 12.2.2` |

---

## 3. Original Repository Structure

```text
FlashRide/
├── .gitattributes
├── .gitignore
├── .mvn/wrapper/maven-wrapper.properties
├── mvnw / mvnw.cmd
├── pom.xml
└── src/
    ├── main/
    │   ├── java/com/alpha/FlashRide/
    │   │   ├── AppConfig.java                 (RestTemplate bean)
    │   │   ├── FlashRideApplication.java      (Spring Boot entry point)
    │   │   ├── ResponseStructure.java         (Generic API envelope: statuscode, message, data)
    │   │   ├── controller/                    (6 files: Auth, Booking, Customer, Driver, Payment*, Vehicle*)
    │   │   ├── DTO/                           (12 request/response DTOs)
    │   │   ├── entity/                        (6 JPA entities: Userr, Customer, Driver, Vehicle, Booking, Payment)
    │   │   ├── exception/                     (GlobalExceptionHandler + 8 exceptions, 1 stub*)
    │   │   ├── Repository/                    (6 Spring Data JPA repositories)
    │   │   ├── security/                      (SecurityConfig, JwtFilter, JwtUtils, UserDetailsServiceImpl)
    │   │   └── Service/                       (Booking, Customer, Driver, Location*, Mail)
    │   └── resources/
    │       └── application.properties         (Contained hardcoded DB password & API keys — redacted)
    └── test/
        └── java/com/alpha/FlashRide/
            └── FlashRideApplicationTests.java (Empty contextLoads test)
```

`*` = empty stub or completely unused dead code.

---

## 4. Existing Domain Model & Database Schema

| Entity | Table | Primary Key | Key Columns & Relationships |
| --- | --- | --- | --- |
| `Userr` | `userr` | `id` (`AUTO`) | `mobno` (`long`), `password` (BCrypt hash), `role` (`CUSTOMER` / `DRIVER` / `ADMIN`) |
| `Customer` | `customer` | `id` (`AUTO`) | `name`, `age`, `gender`, `mobileNo`, `emailId`, `currentLoc`, `penaltyCount`, `bookingflag`, `@OneToOne userr`, `@OneToMany bookinglist` |
| `Driver` | `driver` | `id` (`AUTO`) | `licenseNo`, `upiid`, `name`, `status` (`Available`/`BLOCKED`), `age`, `mobileno`, `gender`, `mailid`, `@OneToOne userr`, `@OneToOne(mappedBy) vehicle`, `@OneToMany bookings` |
| `Vehicle` | `vehicle` | `id` (no generator!) | `name`, `vehicleNo`, `type`, `model`, `capacity`, `currentCity`, `availableStatus`, `pricePerKM`, `avgSpeed`, `@OneToOne driver_id -> Driver.id` |
| `Booking` | `booking` | `id` (`AUTO`) | `@ManyToOne customer_id`, `@ManyToOne vehicle_id`, `sourceLoc`, `destinationLoc`, `distanceTravelled`, `fare`, `estimatedTime`, `bookingDate`, `bookingStatus`, `paymentStatus` |
| `Payment` | `payment` | `id` (`AUTO`) | `@ManyToOne customer_id`, `@ManyToOne vehicle_id`, `@ManyToOne booking_id`, `amount`, `paymenttype` |

---

## 5. Existing API Surface (Pre-Transformation)

| Controller | Method & Path | Access | Notes |
| --- | --- | --- | --- |
| `AuthController` | `POST /auth/register/customer` | Public | Creates `Userr` + `Customer` |
| `AuthController` | `POST /auth/register/driver` | Public | Creates `Userr` + `Driver` + `Vehicle` |
| `AuthController` | `POST /auth/login` | Public | Returns `"Bearer <jwt>"` string only |
| `CustomerController` | `POST /customer/registercustomer` | Public | Duplicate of `/auth/register/customer` (no dup check) |
| `CustomerController` | `DELETE /customer/deletecustomer?mobileNo=` | `CUSTOMER` | IDOR risk (param-based) |
| `CustomerController` | `GET /customer/findcustomer?mobileNo=` | `CUSTOMER` | IDOR risk, leaks `userr.password` |
| `CustomerController` | `GET /customer/seeavailableVehicles?mobileNo=&destination=` | `CUSTOMER` | Uses `customer.currentLoc` only |
| `CustomerController` | `GET /customer/seeactivebookings?mobileno=` | `CUSTOMER` | Broken — delegates to `findCustomer` |
| `CustomerController` | `GET /customer/servicemethod?mobileNo=` | `CUSTOMER` | Leftover debug endpoint |
| `CustomerController` | `POST /customer/customercancelbooking?bookingid=&custid=` | `CUSTOMER` | No ownership check, no vehicle release |
| `BookingController` | `POST /bookVehicle?mobileNo=` | Authenticated | No role check, trusts client fare, no availability check |
| `DriverController` | `POST /driver/savedriver` | Public | Duplicate of `/auth/register/driver` |
| `DriverController` | `GET /driver/finddriver` | `DRIVER` | Uses JWT mobile |
| `DriverController` | `DELETE /driver/deletedriver` | `DRIVER` | Uses JWT mobile |
| `DriverController` | `PUT /driver/updatedrivervehicleloc?latitude=&longitude=` | `DRIVER` | Uses JWT mobile |
| `DriverController` | `PUT /driver/completeride?bookingId=&paymentType=` | `DRIVER` | No ownership check, CASH/UPI |
| `DriverController` | `POST /driver/cancelbooking?driverId=&bookingId=` | `DRIVER` | No ownership check, off-by-one block threshold |
| `PaymentController` | *(empty)* | — | Stub |
| `VehicleController` | *(empty)* | — | Stub |

---

## 6. Business Logic Observed

1. **Authentication**: Users authenticate with numeric mobile number (`mobno`) + BCrypt password. Stateless JWT contains `sub=mobileNo` and `role` claim, expiring in 1 hour (`jwt.expiration-ms`).
2. **Customer Discovery**: Reverse geocodes lat/lon via LocationIQ to derive city name; searches available vehicles matching that city; computes distance and ETA via DistanceMatrix.ai; calculates `fare = distanceKm * pricePerKM`.
3. **Ride Booking**: Links customer + vehicle, creates booking, marks `customer.bookingflag = true` and `vehicle.availableStatus = booked`.
4. **Customer Cancellation**: Applies progressive penalty count (`0%` first cancellation, `10%` second, `20%` third+).
5. **Driver Cancellation**: Tracks cancellations per driver on current day; blocks driver if threshold reached (intended: 4 cancellations in a day).
6. **Ride Completion & Payment**: Supports `CASH` and `UPI` (with UPI QR generation), marks booking `COMPLETED`/`PAID`, clears `customer.bookingflag`, sets vehicle back to available, creates `Payment` record.

---

## 7. Planned Transformation Strategy

1. **Preserve existing architecture & packages** (`com.alpha.FlashRide`, `ResponseStructure<T>`, existing entity/table names, existing endpoint compatibility where safe).
2. **Fix all startup-blocking, compilation, logic, serialization, and security bugs** documented in `BACKEND_AUDIT.md`.
3. **Move secrets to environment variables** with Spring profiles (`dev` using PostgreSQL or local H2 file DB when `DB_URL` is absent for reliable local running/testing, `prod` requiring PostgreSQL env vars).
4. **Add complete REST endpoints** for auth session/profile/password, ride history, active booking with full vehicle/driver DTOs, ride lifecycle (`ACCEPTED`/`IN_PROGRESS`/`COMPLETED`), location search proxy, payments, vehicles, driver earnings/status, and role-gated `ADMIN` analytics & management.
5. **Build a premium React + Vite + Vanilla CSS frontend** (`frontend/`) with unique Flash Ride branding, light & dark themes, responsive layouts, Leaflet interactive map visualization (only real geocoded markers/route geometry — clearly noting when live GPS telemetry isn't connected), customer/driver/admin portals, and centralized Axios/Fetch API layer.
6. **Add comprehensive unit, repository, security/API integration tests**, frontend build verification, and end-to-end verification in browser.
7. **Author full documentation suite** covering architecture, audit, API contracts, frontend guide, testing report, and setup instructions.
