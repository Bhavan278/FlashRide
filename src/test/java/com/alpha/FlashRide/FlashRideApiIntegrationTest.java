package com.alpha.FlashRide;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import com.alpha.FlashRide.Repository.BookingRepository;
import com.alpha.FlashRide.Repository.CustomerRepository;
import com.alpha.FlashRide.Repository.DriverRepository;
import com.alpha.FlashRide.Repository.PaymentRepository;
import com.alpha.FlashRide.Repository.UserrRepo;
import com.alpha.FlashRide.Repository.VehicleRepository;
import com.alpha.FlashRide.entity.Userr;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class FlashRideApiIntegrationTest {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private ObjectMapper objectMapper;

	@Autowired
	private PaymentRepository paymentRepository;
	@Autowired
	private BookingRepository bookingRepository;
	@Autowired
	private VehicleRepository vehicleRepository;
	@Autowired
	private DriverRepository driverRepository;
	@Autowired
	private CustomerRepository customerRepository;
	@Autowired
	private UserrRepo userrRepo;
	@Autowired
	private PasswordEncoder passwordEncoder;

	@BeforeEach
	void resetDb() {
		paymentRepository.deleteAll();
		bookingRepository.deleteAll();
		vehicleRepository.deleteAll();
		driverRepository.deleteAll();
		customerRepository.deleteAll();
		userrRepo.deleteAll();
	}

	private String registerAndLoginCustomer(long mobile, String name, String city) throws Exception {
		String body = """
				{
				  "name": "%s",
				  "age": 26,
				  "gender": "Female",
				  "mobileNo": %d,
				  "emailId": "c%d@example.com",
				  "city": "%s",
				  "password": "Password@123"
				}
				""".formatted(name, mobile, mobile, city);

		mockMvc.perform(post("/auth/register/customer")
				.contentType(MediaType.APPLICATION_JSON)
				.content(body))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.statuscode", is(201)));

		return login(mobile, "Password@123");
	}

	private String registerAndLoginDriver(long mobile, String name, String city, String vehicleNo, int pricePerKm)
			throws Exception {
		String body = """
				{
				  "licenseNo": 9988776655,
				  "upiID": "driver%d@upi",
				  "driverName": "%s",
				  "age": 31,
				  "mobileNo": %d,
				  "gender": "Male",
				  "mailId": "d%d@example.com",
				  "vehicleName": "Flash Sedan Prime",
				  "vehicleNo": "%s",
				  "vehicleType": "SEDAN",
				  "model": "Hyundai Ioniq",
				  "vehicleCapacity": 4,
				  "city": "%s",
				  "pricePerKM": %d,
				  "averageSpeed": 32,
				  "password": "Password@123"
				}
				""".formatted(mobile, name, mobile, mobile, vehicleNo, city, pricePerKm);

		mockMvc.perform(post("/auth/register/driver")
				.contentType(MediaType.APPLICATION_JSON)
				.content(body))
				.andExpect(status().isCreated());

		return login(mobile, "Password@123");
	}

	private String login(long mobile, String password) throws Exception {
		MvcResult res = mockMvc.perform(post("/auth/login")
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"mobileNo\":%d,\"password\":\"%s\"}".formatted(mobile, password)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.data.token").isString())
				.andReturn();
		JsonNode root = objectMapper.readTree(res.getResponse().getContentAsString());
		return root.path("data").path("token").asText();
	}

	private int findVehicleIdByNo(String vehicleNo) {
		return vehicleRepository.findAll().stream()
				.filter(v -> vehicleNo.equalsIgnoreCase(v.getVehicleNo()))
				.findFirst()
				.orElseThrow()
				.getId();
	}

	@Test
	void endToEndBookingRideCompletionAndReavailability() throws Exception {
		String custToken = registerAndLoginCustomer(9800000001L, "Asha Rao", "Bengaluru");
		String driverToken = registerAndLoginDriver(9700000001L, "Vikram Singh", "Bengaluru", "KA-01-AB-1111", 20);
		int vehicleId = findVehicleIdByNo("KA-01-AB-1111");

		// Password hash never leaks in /customer/profile or /auth/me
		mockMvc.perform(get("/customer/profile").header("Authorization", "Bearer " + custToken))
				.andExpect(status().isOk())
				.andExpect(content().string(not(containsString("password"))))
				.andExpect(jsonPath("$.data.name", is("Asha Rao")));

		// Search available vehicles
		mockMvc.perform(get("/customer/seeavailableVehicles")
				.param("source", "Indiranagar, Bengaluru")
				.param("destination", "MG Road, Bengaluru")
				.header("Authorization", "Bearer " + custToken))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.data.availableVehicles", hasSize(1)))
				.andExpect(jsonPath("$.data.availableVehicles[0].fare", greaterThan(30)));

		// Attempt fare tampering (fare: 1) — backend must recalculate server-side!
		MvcResult bookRes = mockMvc.perform(post("/bookVehicle")
				.header("Authorization", "Bearer " + custToken)
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{
						  "vehicleid": %d,
						  "sourceLoc": "Indiranagar, Bengaluru",
						  "destinationLoc": "MG Road, Bengaluru",
						  "distanceTravelled": 1,
						  "fare": 1,
						  "estimatedTime": 1
						}
						""".formatted(vehicleId)))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.data.bookingStatus", is("BOOKED")))
				.andExpect(jsonPath("$.data.fare", greaterThan(30)))
				.andExpect(jsonPath("$.data.driverName", is("Vikram Singh")))
				.andReturn();

		int bookingId = objectMapper.readTree(bookRes.getResponse().getContentAsString())
				.path("data").path("id").asInt();

		// Double booking by same customer must be rejected with 409 Conflict
		mockMvc.perform(post("/bookVehicle")
				.header("Authorization", "Bearer " + custToken)
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{
						  "vehicleid": %d,
						  "sourceLoc": "Indiranagar, Bengaluru",
						  "destinationLoc": "Whitefield, Bengaluru"
						}
						""".formatted(vehicleId)))
				.andExpect(status().isConflict());

		// Active booking endpoint (fixed!) returns real booking DTO
		mockMvc.perform(get("/customer/seeactivebookings")
				.header("Authorization", "Bearer " + custToken))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.data.id", is(bookingId)))
				.andExpect(jsonPath("$.data.vehicleNo", is("KA-01-AB-1111")));

		// Driver accepts -> starts -> completes ride with CASH
		mockMvc.perform(put("/driver/bookings/" + bookingId + "/accept")
				.header("Authorization", "Bearer " + driverToken))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.data.bookingStatus", is("ACCEPTED")));

		mockMvc.perform(put("/driver/bookings/" + bookingId + "/start")
				.header("Authorization", "Bearer " + driverToken))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.data.bookingStatus", is("IN_PROGRESS")));

		mockMvc.perform(put("/driver/completeride")
				.param("bookingId", String.valueOf(bookingId))
				.param("paymentType", "CASH")
				.header("Authorization", "Bearer " + driverToken))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.data.booking.bookingStatus", is("COMPLETED")))
				.andExpect(jsonPath("$.data.payment.paymenttype", is("CASH")));

		// Completing the same ride twice must fail with 409
		mockMvc.perform(put("/driver/completeride")
				.param("bookingId", String.valueOf(bookingId))
				.param("paymentType", "CASH")
				.header("Authorization", "Bearer " + driverToken))
				.andExpect(status().isConflict());

		// Vehicle must be searchable again after ride completion (fixes case-mismatch bug!)
		mockMvc.perform(get("/customer/seeavailableVehicles")
				.param("source", "Indiranagar, Bengaluru")
				.param("destination", "MG Road, Bengaluru")
				.header("Authorization", "Bearer " + custToken))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.data.availableVehicles", hasSize(1)));

		// Payment receipt accessible by customer owner
		mockMvc.perform(get("/payments/booking/" + bookingId)
				.header("Authorization", "Bearer " + custToken))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.data.paymentStatus", is("PAID")));

		// Driver earnings reflect real payment
		mockMvc.perform(get("/driver/earnings")
				.header("Authorization", "Bearer " + driverToken))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.data.completedRides", is(1)))
				.andExpect(jsonPath("$.data.cashEarnings", greaterThan(30)));
	}

	@Test
	void securityPreventsIdorAndUnauthorizedRoleAccess() throws Exception {
		String cust1 = registerAndLoginCustomer(9800000010L, "Customer One", "Bengaluru");
		String cust2 = registerAndLoginCustomer(9800000011L, "Customer Two", "Bengaluru");
		String driver1 = registerAndLoginDriver(9700000010L, "Driver One", "Bengaluru", "KA-02-XY-2222", 15);
		int vId = findVehicleIdByNo("KA-02-XY-2222");

		// Unauthenticated access returns 401 JSON
		mockMvc.perform(get("/customer/profile"))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.statuscode", is(401)));

		// Customer cannot access driver or admin endpoints
		mockMvc.perform(get("/driver/profile").header("Authorization", "Bearer " + cust1))
				.andExpect(status().isForbidden());
		mockMvc.perform(get("/admin/stats").header("Authorization", "Bearer " + cust1))
				.andExpect(status().isForbidden());

		// Driver cannot book a vehicle or access admin endpoints
		mockMvc.perform(post("/bookVehicle")
				.header("Authorization", "Bearer " + driver1)
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{ "vehicleid": %d, "sourceLoc": "Indiranagar, Bengaluru", "destinationLoc": "MG Road, Bengaluru" }
						""".formatted(vId)))
				.andExpect(status().isForbidden());

		// Customer 1 books a ride
		MvcResult res = mockMvc.perform(post("/bookVehicle")
				.header("Authorization", "Bearer " + cust1)
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{ "vehicleid": %d, "sourceLoc": "Indiranagar, Bengaluru", "destinationLoc": "MG Road, Bengaluru" }
						""".formatted(vId)))
				.andExpect(status().isCreated())
				.andReturn();
		int bookingId = objectMapper.readTree(res.getResponse().getContentAsString()).path("data").path("id").asInt();

		// Customer 2 CANNOT view or cancel Customer 1's booking
		mockMvc.perform(get("/bookings/" + bookingId).header("Authorization", "Bearer " + cust2))
				.andExpect(status().isForbidden());
		mockMvc.perform(post("/customer/bookings/" + bookingId + "/cancel")
				.header("Authorization", "Bearer " + cust2))
				.andExpect(status().isForbidden());

		// Admin CAN access /admin/stats
		userrRepo.save(new Userr(9000000099L, passwordEncoder.encode("AdminPass@1"), "ADMIN"));
		String adminToken = login(9000000099L, "AdminPass@1");
		mockMvc.perform(get("/admin/stats").header("Authorization", "Bearer " + adminToken))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.data.totalCustomers", is(2)))
				.andExpect(jsonPath("$.data.totalDrivers", is(1)))
				.andExpect(jsonPath("$.data.activeBookings", is(1)));
	}

	@Test
	void cancellationPenaltyAndDriverBlockThresholdEnforced() throws Exception {
		String custToken = registerAndLoginCustomer(9800000020L, "Cancel Tester", "Hyderabad");
		String driverToken = registerAndLoginDriver(9700000020L, "Block Tester", "Hyderabad", "TS-01-ZZ-9999", 16);
		int vId = findVehicleIdByNo("TS-01-ZZ-9999");

		// Customer cancels 1st booking -> 0 penalty, vehicle released!
		int b1 = bookRide(custToken, vId, "HITEC City, Hyderabad", "Banjara Hills, Hyderabad");
		mockMvc.perform(post("/customer/bookings/" + b1 + "/cancel")
				.header("Authorization", "Bearer " + custToken))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.penaltyAmount", is(0)));

		// Customer cancels 2nd booking -> 10% penalty applied!
		int b2 = bookRide(custToken, vId, "HITEC City, Hyderabad", "Banjara Hills, Hyderabad");
		mockMvc.perform(post("/customer/bookings/" + b2 + "/cancel")
				.header("Authorization", "Bearer " + custToken))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.penaltyAmount", greaterThan(0)));

		// Driver cancels 4 rides today -> blocked ON the 4th cancellation (fixed off-by-one bug!)
		for (int i = 1; i <= 4; i++) {
			int bid = bookRide(custToken, vId, "HITEC City, Hyderabad", "Gachibowli, Hyderabad");
			MvcResult cancelRes = mockMvc.perform(post("/driver/bookings/" + bid + "/cancel")
					.header("Authorization", "Bearer " + driverToken))
					.andExpect(status().isOk())
					.andReturn();
			String driverStatus = objectMapper.readTree(cancelRes.getResponse().getContentAsString())
					.path("driverStatus").asText();
			if (i < 4) {
				org.junit.jupiter.api.Assertions.assertEquals("AVAILABLE", driverStatus);
			} else {
				org.junit.jupiter.api.Assertions.assertEquals("BLOCKED", driverStatus);
			}
		}

		// Booking a blocked driver's vehicle is rejected with 409 Conflict
		mockMvc.perform(post("/bookVehicle")
				.header("Authorization", "Bearer " + custToken)
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{ "vehicleid": %d, "sourceLoc": "HITEC City, Hyderabad", "destinationLoc": "Gachibowli, Hyderabad" }
						""".formatted(vId)))
				.andExpect(status().isConflict());
	}

	@Test
	void validationAndDuplicateRegistrationReturnClean4xx() throws Exception {
		// Invalid password length + email -> 400 with field errors
		mockMvc.perform(post("/auth/register/customer")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{ "name": "X", "age": 10, "gender": "", "mobileNo": 123, "emailId": "bad", "password": "12" }
						"""))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.statuscode", is(400)))
				.andExpect(jsonPath("$.data").isMap());

		// Duplicate mobile -> 409
		registerAndLoginCustomer(9800000030L, "First User", "Mumbai");
		mockMvc.perform(post("/auth/register/customer")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{ "name": "Second User", "age": 25, "gender": "Male", "mobileNo": 9800000030, "emailId": "dup@example.com", "city": "Mumbai", "password": "Password@123" }
						"""))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.data", nullValue()));

		// Bad login credentials -> 401
		mockMvc.perform(post("/auth/login")
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"mobileNo\":9800000030,\"password\":\"WrongPassword\"}"))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.statuscode", is(401)));
	}

	private int bookRide(String token, int vehicleId, String src, String dst) throws Exception {
		MvcResult res = mockMvc.perform(post("/bookVehicle")
				.header("Authorization", "Bearer " + token)
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{ "vehicleid": %d, "sourceLoc": "%s", "destinationLoc": "%s" }
						""".formatted(vehicleId, src, dst)))
				.andExpect(status().isCreated())
				.andReturn();
		return objectMapper.readTree(res.getResponse().getContentAsString()).path("data").path("id").asInt();
	}
}
