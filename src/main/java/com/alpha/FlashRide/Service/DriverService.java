package com.alpha.FlashRide.Service;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.sql.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import com.alpha.FlashRide.ResponseStructure;
import com.alpha.FlashRide.DTO.BookingResponseDTO;
import com.alpha.FlashRide.DTO.CancelBookingResponseDTO;
import com.alpha.FlashRide.DTO.RegisterDriverVehicleDTO;
import com.alpha.FlashRide.DTO.RideCompletionDTO;
import com.alpha.FlashRide.DTO.UpdateDriverProfileDTO;
import com.alpha.FlashRide.DTO.UpiDTO;
import com.alpha.FlashRide.Repository.BookingRepository;
import com.alpha.FlashRide.Repository.CustomerRepository;
import com.alpha.FlashRide.Repository.DriverRepository;
import com.alpha.FlashRide.Repository.PaymentRepository;
import com.alpha.FlashRide.Repository.UserrRepo;
import com.alpha.FlashRide.Repository.VehicleRepository;
import com.alpha.FlashRide.entity.Booking;
import com.alpha.FlashRide.entity.Customer;
import com.alpha.FlashRide.entity.Driver;
import com.alpha.FlashRide.entity.Payment;
import com.alpha.FlashRide.entity.Userr;
import com.alpha.FlashRide.entity.Vehicle;
import com.alpha.FlashRide.exception.BookingConflictException;
import com.alpha.FlashRide.exception.BookingNotFoundException;
import com.alpha.FlashRide.exception.DriverNotFoundException;
import com.alpha.FlashRide.exception.MobileAlreadyRegisteredException;
import com.alpha.FlashRide.exception.UnauthorizedActionException;

@Service
public class DriverService {

	private static final Logger log = LoggerFactory.getLogger(DriverService.class);
	private static final Set<String> ACTIVE_STATUSES = Set.of("BOOKED", "ACCEPTED", "IN_PROGRESS", "PENDING");
	private static final int DAILY_CANCEL_BLOCK_THRESHOLD = 4;

	@Autowired
	private RestTemplate restTemplate;

	@Autowired
	private LocationService locationService;

	@Autowired
	private DriverRepository dr;

	@Autowired
	private VehicleRepository vr;

	@Autowired
	private CustomerRepository cr;

	@Autowired
	private BookingRepository br;

	@Autowired
	private PaymentRepository pr;

	@Autowired
	private PasswordEncoder passwordEncoder;

	@Autowired
	private UserrRepo userrRepo;

	public String getCityName(String lat, String lon) {
		return locationService.getCityFromCoordinates(lat, lon);
	}

	@Transactional
	public ResponseEntity<ResponseStructure<Driver>> saveDriverDTO(RegisterDriverVehicleDTO dto) {
		if (userrRepo.existsByMobno(dto.getMobileNo()) || dr.existsByMobileno(dto.getMobileNo())) {
			throw new MobileAlreadyRegisteredException();
		}

		String city = (dto.getCity() != null && !dto.getCity().isBlank())
				? dto.getCity().trim()
				: getCityName(dto.getLatitude(), dto.getLongitude());

		Userr user = new Userr();
		user.setMobno(dto.getMobileNo());
		user.setPassword(passwordEncoder.encode(dto.getPassword()));
		user.setRole("DRIVER");
		userrRepo.save(user);

		Driver d = new Driver();
		d.setLicenseNo(dto.getLicenseNo());
		d.setUpiid(dto.getUpiID().trim());
		d.setName(dto.getDriverName().trim());
		d.setAge(dto.getAge());
		d.setMobileno(dto.getMobileNo());
		d.setGender(dto.getGender().trim());
		d.setMailid(dto.getMailId().trim());
		d.setStatus("AVAILABLE");
		d.setUserr(user);

		Vehicle v = new Vehicle();
		v.setName(dto.getVehicleName().trim());
		v.setVehicleNo(dto.getVehicleNo().trim().toUpperCase());
		v.setType(dto.getVehicleType().trim().toUpperCase());
		v.setModel(dto.getModel().trim());
		v.setCapacity(dto.getVehicleCapacity());
		v.setCurrentCity(city);
		v.setAvailableStatus("AVAILABLE");
		v.setPricePerKM(dto.getPricePerKM());
		v.setAvgSpeed(dto.getAverageSpeed() > 0 ? dto.getAverageSpeed() : 32);
		v.setDriver(d);
		d.setVehicle(v);

		Driver savedDriver = dr.save(d);
		log.info("Registered driver id={} vehicle={} city={}", savedDriver.getId(), v.getVehicleNo(), city);
		return ResponseEntity.status(HttpStatus.CREATED)
				.body(new ResponseStructure<>(HttpStatus.CREATED.value(), "Driver and vehicle registered successfully", savedDriver));
	}

	@Transactional(readOnly = true)
	public ResponseEntity<ResponseStructure<Map<String, Object>>> findDriverProfileByMobile(long mobileNo) {
		Driver driver = dr.findByMobileno(mobileNo)
				.orElseThrow(() -> new DriverNotFoundException("Driver not found with mobile: " + mobileNo));

		Map<String, Object> payload = new LinkedHashMap<>();
		payload.put("driver", driver);
		payload.put("vehicle", driver.getVehicle());
		return ResponseEntity.ok(new ResponseStructure<>(200, "Driver found successfully", payload));
	}

	public ResponseEntity<ResponseStructure<Driver>> findDriverByMobile(long mobileNo) {
		Driver driver = dr.findByMobileno(mobileNo)
				.orElseThrow(() -> new DriverNotFoundException("Driver not found with mobile: " + mobileNo));
		return ResponseEntity.ok(new ResponseStructure<>(200, "Driver found successfully", driver));
	}

	@Transactional
	public ResponseEntity<ResponseStructure<Driver>> updateProfile(long mobileNo, UpdateDriverProfileDTO dto) {
		Driver driver = dr.findByMobileno(mobileNo)
				.orElseThrow(() -> new DriverNotFoundException("Driver not found"));
		driver.setName(dto.getName().trim());
		driver.setAge(dto.getAge());
		driver.setGender(dto.getGender().trim());
		driver.setMailid(dto.getMailid().trim());
		driver.setUpiid(dto.getUpiid().trim());

		Vehicle v = driver.getVehicle();
		if (v != null) {
			if (dto.getCurrentCity() != null && !dto.getCurrentCity().isBlank()) {
				v.setCurrentCity(dto.getCurrentCity().trim());
			}
			if (dto.getPricePerKM() != null && dto.getPricePerKM() > 0) {
				v.setPricePerKM(dto.getPricePerKM());
			}
			vr.save(v);
		}
		dr.save(driver);
		return ResponseEntity.ok(new ResponseStructure<>(200, "Driver profile updated", driver));
	}

	@Transactional
	public ResponseEntity<ResponseStructure<Driver>> updateDriverStatus(long mobileNo, String status) {
		Driver driver = dr.findByMobileno(mobileNo)
				.orElseThrow(() -> new DriverNotFoundException("Driver not found"));
		String normalized = status == null ? "" : status.trim().toUpperCase();
		if (!"AVAILABLE".equals(normalized) && !"OFFLINE".equals(normalized)) {
			throw new IllegalArgumentException("Status must be AVAILABLE or OFFLINE");
		}
		if ("BLOCKED".equalsIgnoreCase(driver.getStatus())) {
			throw new BookingConflictException("Your driver account is blocked due to excessive cancellations. Contact support.");
		}
		if ("OFFLINE".equals(normalized) && !br.findActiveBookingsByDriverId(driver.getId()).isEmpty()) {
			throw new BookingConflictException("Complete or cancel your active ride before going offline.");
		}
		driver.setStatus(normalized);
		dr.save(driver);
		if (driver.getVehicle() != null && !"BOOKED".equalsIgnoreCase(driver.getVehicle().getAvailableStatus())) {
			driver.getVehicle().setAvailableStatus(normalized);
			vr.save(driver.getVehicle());
		}
		return ResponseEntity.ok(new ResponseStructure<>(200, "Driver status updated to " + normalized, driver));
	}

	@Transactional
	public ResponseEntity<ResponseStructure<String>> deleteDriver(long mobileNo) {
		Driver driver = dr.findByMobileno(mobileNo)
				.orElseThrow(() -> new DriverNotFoundException("Driver not found"));

		List<Booking> bookings = br.findByDriverIdOrderByIdDesc(driver.getId());
		boolean hasActive = bookings.stream()
				.anyMatch(b -> b.getBookingStatus() != null && ACTIVE_STATUSES.contains(b.getBookingStatus().toUpperCase()));
		if (hasActive) {
			throw new BookingConflictException("Complete or cancel active rides before deleting your account.");
		}
		if (!bookings.isEmpty()) {
			throw new BookingConflictException("Driver accounts with ride history cannot be deleted.");
		}

		Userr userr = driver.getUserr();
		dr.delete(driver);
		if (userr != null) {
			userrRepo.delete(userr);
		}
		return ResponseEntity.ok(new ResponseStructure<>(200, "Driver deleted successfully", "Deleted"));
	}

	@Transactional
	public ResponseEntity<ResponseStructure<String>> updateDriverLocation(long mobileNo, String latitude,
			String longitude) {
		Driver driver = dr.findByMobileno(mobileNo)
				.orElseThrow(() -> new DriverNotFoundException("Driver not found with mobile: " + mobileNo));
		String city = getCityName(latitude, longitude);
		if (driver.getVehicle() != null) {
			Vehicle v = driver.getVehicle();
			v.setCurrentCity(city);
			vr.save(v);
		}
		return ResponseEntity.ok(new ResponseStructure<>(200, "Driver location updated successfully", "Updated to: " + city));
	}

	@Transactional(readOnly = true)
	public ResponseStructure<List<BookingResponseDTO>> getDriverBookings(long mobileNo) {
		Driver driver = dr.findByMobileno(mobileNo)
				.orElseThrow(() -> new DriverNotFoundException("Driver not found"));
		List<BookingResponseDTO> list = br.findByDriverIdOrderByIdDesc(driver.getId())
				.stream()
				.map(BookingResponseDTO::from)
				.toList();
		return new ResponseStructure<>(200, "Driver rides fetched successfully", list);
	}

	@Transactional(readOnly = true)
	public ResponseStructure<Map<String, Object>> getDriverEarnings(long mobileNo) {
		Driver driver = dr.findByMobileno(mobileNo)
				.orElseThrow(() -> new DriverNotFoundException("Driver not found"));
		List<Payment> payments = pr.findByDriverMobileNoOrderByIdDesc(mobileNo);
		List<Booking> bookings = br.findByDriverIdOrderByIdDesc(driver.getId());

		long totalEarnings = payments.stream().mapToLong(Payment::getAmount).sum();
		long cashEarnings = payments.stream()
				.filter(p -> "CASH".equalsIgnoreCase(p.getPaymenttype()))
				.mapToLong(Payment::getAmount).sum();
		long upiEarnings = payments.stream()
				.filter(p -> "UPI".equalsIgnoreCase(p.getPaymenttype()))
				.mapToLong(Payment::getAmount).sum();
		long completedCount = bookings.stream()
				.filter(b -> "COMPLETED".equalsIgnoreCase(b.getBookingStatus())).count();
		long activeCount = bookings.stream()
				.filter(b -> b.getBookingStatus() != null && ACTIVE_STATUSES.contains(b.getBookingStatus().toUpperCase()))
				.count();
		long cancelledCount = bookings.stream()
				.filter(b -> b.getBookingStatus() != null && b.getBookingStatus().toUpperCase().startsWith("CANCELLED"))
				.count();

		Map<String, Object> summary = new LinkedHashMap<>();
		summary.put("totalEarnings", totalEarnings);
		summary.put("cashEarnings", cashEarnings);
		summary.put("upiEarnings", upiEarnings);
		summary.put("completedRides", completedCount);
		summary.put("activeRides", activeCount);
		summary.put("cancelledRides", cancelledCount);
		summary.put("totalRides", bookings.size());
		summary.put("driverStatus", driver.getStatus());
		return new ResponseStructure<>(200, "Driver earnings fetched", summary);
	}

	@Transactional
	public ResponseStructure<BookingResponseDTO> acceptRide(long mobileNo, int bookingId) {
		Driver driver = dr.findByMobileno(mobileNo).orElseThrow(() -> new DriverNotFoundException("Driver not found"));
		Booking booking = requireDriverBooking(driver, bookingId);
		String status = booking.getBookingStatus() == null ? "" : booking.getBookingStatus().toUpperCase();
		if (!"BOOKED".equals(status) && !"PENDING".equals(status)) {
			throw new BookingConflictException("Only booked rides can be accepted. Current status: " + status);
		}
		booking.setBookingStatus("ACCEPTED");
		br.save(booking);
		return new ResponseStructure<>(200, "Ride accepted", BookingResponseDTO.from(booking));
	}

	@Transactional
	public ResponseStructure<BookingResponseDTO> startRide(long mobileNo, int bookingId) {
		Driver driver = dr.findByMobileno(mobileNo).orElseThrow(() -> new DriverNotFoundException("Driver not found"));
		Booking booking = requireDriverBooking(driver, bookingId);
		String status = booking.getBookingStatus() == null ? "" : booking.getBookingStatus().toUpperCase();
		if (!"ACCEPTED".equals(status) && !"BOOKED".equals(status)) {
			throw new BookingConflictException("Ride cannot be started from status: " + status);
		}
		booking.setBookingStatus("IN_PROGRESS");
		br.save(booking);
		return new ResponseStructure<>(200, "Ride started", BookingResponseDTO.from(booking));
	}

	@Transactional
	public ResponseEntity<ResponseStructure<RideCompletionDTO>> completeRide(long mobileNo, int bookingId,
			String paymentType) {
		if (paymentType == null || paymentType.isBlank()) {
			throw new IllegalArgumentException("Payment type must be CASH or UPI");
		}
		Driver driver = dr.findByMobileno(mobileNo).orElseThrow(() -> new DriverNotFoundException("Driver not found"));
		Booking booking = requireDriverBooking(driver, bookingId);

		String normalizedType = paymentType.trim().toUpperCase();
		if ("CASH".equals(normalizedType)) {
			RideCompletionDTO dto = completeRideCommonLogic(booking, "CASH");
			return ResponseEntity.ok(new ResponseStructure<>(200, "Cash payment successful", dto));
		} else if ("UPI".equals(normalizedType)) {
			RideCompletionDTO dto = completeRideCommonLogic(booking, "UPI");
			UpiDTO upiDTO = buildUpiDetails(booking, driver.getUpiid());
			dto.setUpiDetails(upiDTO);
			return ResponseEntity.ok(new ResponseStructure<>(200, "UPI payment successful", dto));
		} else {
			throw new IllegalArgumentException("Invalid payment type. Supported values: CASH, UPI");
		}
	}

	private UpiDTO buildUpiDetails(Booking booking, String upiId) {
		int totalAmount = booking.getFare() + booking.getPenaltyAmount();
		String safeUpiId = upiId == null ? "" : upiId.trim();
		String upiUri = "upi://pay?pa=" + URLEncoder.encode(safeUpiId, StandardCharsets.UTF_8)
				+ "&pn=FlashRide&am=" + totalAmount + "&cu=INR&tn="
				+ URLEncoder.encode("FlashRide #" + booking.getId(), StandardCharsets.UTF_8);

		UpiDTO upiDTO = new UpiDTO();
		upiDTO.setFare(totalAmount);
		upiDTO.setUpiId(safeUpiId);
		upiDTO.setUpiUri(upiUri);

		if (!safeUpiId.isBlank()) {
			try {
				String qrUrl = "https://api.qrserver.com/v1/create-qr-code/?size=240x240&data="
						+ URLEncoder.encode(upiUri, StandardCharsets.UTF_8);
				upiDTO.setQr(restTemplate.getForObject(qrUrl, byte[].class));
			} catch (Exception e) {
				log.warn("External QR image generation failed for booking {}, returning UPI URI only: {}",
						booking.getId(), e.getMessage());
			}
		}
		return upiDTO;
	}

	private RideCompletionDTO completeRideCommonLogic(Booking booking, String paymentType) {
		String status = booking.getBookingStatus() == null ? "" : booking.getBookingStatus().toUpperCase();
		if (!ACTIVE_STATUSES.contains(status)) {
			throw new BookingConflictException("Ride cannot be completed in its current status: " + status);
		}

		booking.setBookingStatus("COMPLETED");
		booking.setPaymentStatus("PAID");
		booking.setPaymentType(paymentType);

		Customer customer = booking.getCustomer();
		int penaltyCount = customer.getPenaltyCount();
		int fare = booking.getFare();
		int appliedPenalty = Math.min(fare, (fare * Math.min(penaltyCount, 3) * 10) / 100);
		int totalCharged = fare + appliedPenalty;
		booking.setPenaltyAmount(appliedPenalty);

		customer.setBookingflag(false);
		customer.setPenaltyCount(0); // clear settled cancellation penalties

		Vehicle vehicle = booking.getVehicle();
		if (vehicle != null) {
			vehicle.setAvailableStatus("AVAILABLE");
			vr.save(vehicle);
		}

		Payment payment = new Payment();
		payment.setBooking(booking);
		payment.setCustomer(customer);
		payment.setVehicle(vehicle);
		payment.setAmount(totalCharged);
		payment.setPenaltyAmount(appliedPenalty);
		payment.setPaymenttype(paymentType);
		payment.setPaymentStatus("PAID");

		br.save(booking);
		cr.save(customer);
		pr.save(payment);

		log.info("Ride {} completed paymentType={} fare={} penalty={} total={}",
				booking.getId(), paymentType, fare, appliedPenalty, totalCharged);

		RideCompletionDTO dto = new RideCompletionDTO();
		dto.setBooking(booking);
		dto.setCustomer(customer);
		dto.setVehicle(vehicle);
		dto.setPayment(payment);
		return dto;
	}

	@Transactional
	public CancelBookingResponseDTO cancelBookingByDriverMobile(long mobileNo, int bookingId) {
		Driver driver = dr.findByMobileno(mobileNo).orElseThrow(() -> new DriverNotFoundException("Driver not found"));
		return cancelBookingInternal(driver, bookingId);
	}

	@Transactional
	public CancelBookingResponseDTO cancelBookingByDriver(int driverId, int bookingId) {
		Driver driver = dr.findById(driverId).orElseThrow(() -> new DriverNotFoundException("Driver not found"));
		return cancelBookingInternal(driver, bookingId);
	}

	private CancelBookingResponseDTO cancelBookingInternal(Driver driver, int bookingId) {
		Booking booking = requireDriverBooking(driver, bookingId);

		String status = booking.getBookingStatus() == null ? "" : booking.getBookingStatus().toUpperCase();
		if (!ACTIVE_STATUSES.contains(status)) {
			throw new BookingConflictException("This booking cannot be cancelled in its current status: " + status);
		}

		Date todayDate = new Date(System.currentTimeMillis());
		List<Booking> bookingList = br.findByDriverIdAndBookingDate(driver.getId(), todayDate);
		long priorCancellations = bookingList.stream()
				.filter(b -> b.getId() != bookingId && b.getBookingStatus() != null
						&& ("CANCELLED_BY_DRIVER".equalsIgnoreCase(b.getBookingStatus())
								|| "cancelledByDriver".equalsIgnoreCase(b.getBookingStatus())))
				.count();

		if (priorCancellations + 1 >= DAILY_CANCEL_BLOCK_THRESHOLD) {
			driver.setStatus("BLOCKED");
		}

		booking.setBookingStatus("CANCELLED_BY_DRIVER");
		br.save(booking);

		Customer customer = booking.getCustomer();
		if (customer != null) {
			customer.setBookingflag(false);
			cr.save(customer);
		}

		Vehicle vehicle = booking.getVehicle();
		if (vehicle != null) {
			vehicle.setAvailableStatus("BLOCKED".equalsIgnoreCase(driver.getStatus()) ? "OFFLINE" : "AVAILABLE");
			vr.save(vehicle);
		}

		dr.save(driver);

		String msg = "BLOCKED".equalsIgnoreCase(driver.getStatus())
				? "Booking cancelled. You reached the daily limit of 4 cancellations; your account is now blocked."
				: "Booking cancelled successfully.";
		return new CancelBookingResponseDTO(msg, driver.getStatus(), booking.getBookingStatus());
	}

	private Booking requireDriverBooking(Driver driver, int bookingId) {
		Booking booking = br.findById(bookingId)
				.orElseThrow(() -> new BookingNotFoundException("Booking not found"));
		if (booking.getVehicle() == null || booking.getVehicle().getDriver() == null
				|| booking.getVehicle().getDriver().getId() != driver.getId()) {
			throw new UnauthorizedActionException("This booking is not assigned to your driver account");
		}
		return booking;
	}
}
