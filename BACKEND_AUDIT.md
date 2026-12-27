# Flash Ride — Backend Audit Report

This report catalogs every confirmed bug, security vulnerability, unfinished stub, and data-integrity defect found during Phase 1 inspection of the existing Java backend, along with the planned remediation.

> **Security Note**: Hardcoded credentials and API keys detected in `src/main/resources/application.properties` are **redacted** throughout this document and will be migrated to environment variables. Original files were backed up outside the repository working tree before edits.

---

## 1. Critical / Startup-Blocking Bugs

| ID | File | Issue | Impact | Fix |
| --- | --- | --- | --- | --- |
| B-01 | `Repository/DriverRepository.java` | Declares `save(Customer)`, `save(Vehicle)`, `save(Booking)`, `save(Payment)` on `JpaRepository<Driver, Integer>` | Spring Data JPA fails context startup on invalid repository methods | Remove invalid overloaded `save(...)` declarations |
| B-02 | `Repository/CustomerRepository.java` | Declares `Customer findByMobileNo(String)` while `mobileNo` is `long` | Query derivation type mismatch | Remove unused invalid overload |
| B-03 | `entity/Vehicle.java` | `@Id private int id` lacks `@GeneratedValue` (and `@MapsId` is imported but unused) | Saving a second vehicle fails with duplicate key `id=0` | Add `@GeneratedValue(strategy = GenerationType.AUTO)` |
| B-04 | `entity/Driver.java` | Missing `getId()` and `setId(int)` | Driver ID never serialized to JSON; cannot reference driver cleanly | Add `getId()` / `setId(int)` |
| B-05 | `Service/CustomerService.java`, `Service/DriverService.java` | Autowires concrete `BCryptPasswordEncoder` while `SecurityConfig` exposes bean typed as `PasswordEncoder` | `NoSuchBeanDefinitionException` at startup | Inject `PasswordEncoder` interface |
| B-06 | `DTO/AvailableVehiclesDTO.java`, `DTO/VehicleDetailsDTO.java` | Misplaced `@Autowired` annotations on DTO fields | Invalid semantics / clutter | Remove `@Autowired` |
| B-07 | `exception/VehicleNotFoundException.java` | Empty class; does not extend `RuntimeException` | Unusable as exception | Extend `RuntimeException` with message/default constructors and handle in `GlobalExceptionHandler` |
| B-08 | `Service/MailService.java` | `@Autowired(required = false) JavaMailSender` with no null check + hardcoded `From` address | `NullPointerException` whenever SMTP is unconfigured | Add null guard, SLF4J logging, and `@Value("${mail.from:...}")` config |

---

## 2. Security Vulnerabilities

| ID | Severity | File | Vulnerability | Remediation |
| --- | --- | --- | --- | --- |
| S-01 | CRITICAL | `resources/application.properties` | Hardcoded database password and external API keys committed in Git | Move to `${ENV_VAR}` placeholders, add `.env.example`, recommend key rotation |
| S-02 | HIGH | `security/JwtUtils.java` | Hardcoded default JWT secret; charset not specified on `getBytes()` | Read `${JWT_SECRET}` env var (UTF-8), fail fast in `prod` if missing/weak |
| S-03 | HIGH | `security/SecurityConfig.java` | Missing CORS configuration | Add explicit `CorsConfigurationSource` configured via `${CORS_ALLOWED_ORIGINS}` |
| S-04 | HIGH | `entity/Userr.java`, controllers | `Userr.password` (BCrypt hash) serialized in API responses containing `Customer` / `Driver` / `Booking` | Add `@JsonIgnore` (and `@JsonProperty(WRITE_ONLY)`) on `Userr.password` and return clean DTOs |
| S-05 | HIGH | `CustomerController`, `BookingController`, `DriverController` | IDOR: endpoints trust client-supplied `mobileNo`, `custid`, `driverId`, `bookingId` without checking JWT identity | Derive caller from `SecurityContextHolder`; enforce ownership checks in services; restrict `/bookVehicle` to `CUSTOMER` |
| S-06 | MEDIUM | `CustomerService.saveCustomer`, `DriverService.saveDriverDTO` | Duplicate registration paths bypass `existsByMobno` check | Enforce unique constraint on `Userr.mobno`, validate uniqueness in service |
| S-07 | MEDIUM | `security/SecurityConfig.java` | No custom JSON `AuthenticationEntryPoint` / `AccessDeniedHandler`; `ROLE_ADMIN` routes absent | Return consistent `ResponseStructure` JSON for 401/403; add `/admin/**` restricted to `ROLE_ADMIN` |
| S-08 | MEDIUM | `exception/GlobalExceptionHandler.java` | Catch-all returns raw `ex.getMessage()` and turns auth/validation errors into HTTP 500 | Add explicit handlers for `BadCredentialsException` (401), `AccessDeniedException` (403), validation errors (400), conflicts (409), and sanitize 500 messages |
| S-09 | MEDIUM | DTOs / Controllers | No Jakarta Bean Validation (`@Valid`, `@NotBlank`, `@Min`, `@Email`, password rules) | Add `spring-boot-starter-validation` and annotate all request DTOs |
| S-10 | LOW | `security/JwtFilter.java` | Uses `System.out.println`; parses JWT 3 times per request | Use SLF4J logger and parse claims once |

---

## 3. Business Logic & Data Integrity Bugs

| ID | File | Issue | Fix |
| --- | --- | --- | --- |
| L-01 | `CustomerService.java` | Compares `sourceLocation == destinationLocation` by reference instead of `.equalsIgnoreCase()` | Use null-safe `.trim().equalsIgnoreCase(...)` |
| L-02 | `CustomerService.java` | `getAvailableVehicles` always uses `customer.currentLoc`; cannot pass custom pickup location | Accept optional `source` parameter (defaults to `customer.currentLoc`) |
| L-03 | `CustomerService.java` vs `DriverService.java` vs `Vehicle.java` | Status casing mismatch: `"Available"`, `"booked"`, `"AVAILABLE"` breaks PostgreSQL case-sensitive matching after 1 completed ride | Standardize to uppercase (`AVAILABLE`, `BOOKED`, `OFFLINE`) and query with `LOWER(...)` |
| L-04 | `CustomerController.java` | `GET /customer/seeactivebookings` calls `findCustomer()` instead of `CustomerSeeActiveBooking()` | Fix delegation and return structured active booking DTO |
| L-05 | `CustomerService.java` | `CustomerSeeActiveBooking` mutates `bookingflag` to `true` on DB before checking if a booking exists | Make read-only and return list/latest active booking cleanly |
| L-06 | `BookingService.java` | Does not verify vehicle availability, blocked driver, or existing active booking before creating a booking | Validate preconditions inside `@Transactional` (using pessimistic/locked lookup where needed) |
| L-07 | `BookingService.java` | Trusts client-submitted `fare`, `distanceTravelled`, and `estimatedTime` | Recalculate/validate fare server-side from vehicle `pricePerKM`, distance, and minimum fare |
| L-08 | `entity/Booking.java` | `@JsonIgnore` on `vehicle` hides vehicle & driver details from every booking response | Return rich `BookingResponseDTO` containing vehicle & driver summaries |
| L-09 | `CustomerService.java` | `cancelBookingByCustomer` lacks `@Transactional`, does not release vehicle, does not reset `bookingflag`, allows cancelling completed/cancelled rides | Add `@Transactional`, state guard, vehicle/flag release, and persist penalty info |
| L-10 | `DriverService.java` | `completeRideCommonLogic` lacks `@Transactional`, allows double-completion/payment, ignores computed `penaltyAmount`, NPE if `paymentType` null | Add `@Transactional`, state guard, null check, apply & return penalty/total cleanly |
| L-11 | `DriverService.java` | `upiPayment` executes external QR API call after DB updates without URL encoding or fallback | Generate standard `upi://pay?...&am=...` URI safely; fetch QR bytes with timeout + graceful fallback; never fail completed payment on QR outage |
| L-12 | `DriverService.java` | `cancelBookingByDriver` checks `count >= 4` before current cancellation (blocks on 5th instead of 4th), doesn't release vehicle or reset customer flag, lacks state guard | Add `@Transactional`, state guard, check `count + 1 >= 4`, release vehicle & reset customer `bookingflag` |
| L-13 | `CustomerService.java` | Division by zero when `durationMinutes == 0` produces `Infinity`/`NaN`; mutates JPA entity `v.setAvgSpeed(...)` | Guard `durationMinutes > 0` and compute speed on DTO only |
| L-14 | `entity/*.java` | Circular `toString()` methods (`Customer` ↔ `Booking` ↔ `Vehicle` ↔ `Driver`) cause `StackOverflowError` | Exclude bidirectional collection/parent fields from `toString()` |
| L-15 | `Service/DriverService.java` | `getCityName` creates `new RestTemplate()` and lacks null checks | Delegate all geocoding/routing to consolidated `LocationService` |
| L-16 | `Service/LocationService.java` | All methods declared `private` (100% dead code) duplicated inside Customer/Driver services | Make public, add timeouts, safe fallbacks (Haversine distance fallback clearly marked when external API unavailable), and location search endpoint |
| L-17 | `controller/PaymentController.java`, `controller/VehicleController.java` | Empty stub classes | Implement full REST endpoints for payments/receipts and vehicles/categories |
| L-18 | `CustomerService.java`, `DriverService.java` | Account deletion leaves orphaned `Userr` rows or fails FK constraint if booking history exists | Guard deletion against active bookings, clean up safely, return HTTP 409 when historical bookings prevent hard delete |

---

## 4. Missing Capabilities Needed for Full-Stack Application

1. **Auth & Profile**: `/auth/me`, `/auth/change-password`, `PUT /customer/profile`, `PUT /driver/profile`
2. **Ride History & Details**: `GET /customer/bookings`, `GET /driver/bookings`, `GET /bookings/{id}`
3. **Ride Lifecycle**: `PUT /driver/bookings/{id}/accept`, `PUT /driver/bookings/{id}/start`, `PUT /driver/status`
4. **Driver Earnings**: `GET /driver/earnings`
5. **Location Search Proxy**: `GET /locations/search?q=` (keeps LocationIQ key server-side)
6. **Payments**: `GET /payments/my`, `GET /payments/booking/{bookingId}`
7. **Vehicles / Categories**: `GET /vehicles/categories`, `GET /vehicles/available`
8. **Admin Portal** (`ROLE_ADMIN` only): `/admin/stats`, `/admin/users`, `/admin/customers`, `/admin/drivers`, `/admin/drivers/{id}/status`, `/admin/vehicles`, `/admin/bookings`, `/admin/payments`
