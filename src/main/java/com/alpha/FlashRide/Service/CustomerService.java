package com.alpha.FlashRide.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.alpha.FlashRide.ResponseStructure;
import com.alpha.FlashRide.DTO.AvailableVehiclesDTO;
import com.alpha.FlashRide.DTO.BookingResponseDTO;
import com.alpha.FlashRide.DTO.CustomerCancelBookingResponseDTO;
import com.alpha.FlashRide.DTO.RegisterCustomerDTO;
import com.alpha.FlashRide.DTO.UpdateCustomerProfileDTO;
import com.alpha.FlashRide.DTO.VehicleDetailsDTO;
import com.alpha.FlashRide.Repository.BookingRepository;
import com.alpha.FlashRide.Repository.CustomerRepository;
import com.alpha.FlashRide.Repository.UserrRepo;
import com.alpha.FlashRide.Repository.VehicleRepository;
import com.alpha.FlashRide.entity.Booking;
import com.alpha.FlashRide.entity.Customer;
import com.alpha.FlashRide.entity.Userr;
import com.alpha.FlashRide.entity.Vehicle;
import com.alpha.FlashRide.exception.BookingConflictException;
import com.alpha.FlashRide.exception.BookingNotFoundException;
import com.alpha.FlashRide.exception.CustomerNotFoundException;
import com.alpha.FlashRide.exception.InvalidLocationException;
import com.alpha.FlashRide.exception.MobileAlreadyRegisteredException;
import com.alpha.FlashRide.exception.NoCurrentBookingException;
import com.alpha.FlashRide.exception.UnauthorizedActionException;

@Service
public class CustomerService {

	private static final Logger log = LoggerFactory.getLogger(CustomerService.class);
	private static final Set<String> ACTIVE_STATUSES = Set.of("BOOKED", "ACCEPTED", "IN_PROGRESS", "PENDING");
	public static final int MINIMUM_FARE = 30;

	@Autowired
	private CustomerRepository customerRepo;

	@Autowired
	private VehicleRepository vehicleRepo;

	@Autowired
	private BookingRepository bookingRepo;

	@Autowired
	private LocationService locationService;

	@Autowired
	private UserrRepo userrRepo;

	@Autowired
	private PasswordEncoder passwordEncoder;

	public String getCityFromCoordinates(String lat, String lon) {
		return locationService.getCityFromCoordinates(lat, lon);
	}

	@Transactional
	public ResponseStructure<String> saveCustomer(RegisterCustomerDTO dto) {
		if (userrRepo.existsByMobno(dto.getMobileNo()) || customerRepo.existsByMobileNo(dto.getMobileNo())) {
			throw new MobileAlreadyRegisteredException();
		}

		String city = (dto.getCity() != null && !dto.getCity().isBlank())
				? dto.getCity().trim()
				: getCityFromCoordinates(dto.getLatitude(), dto.getLongitude());

		Userr user = new Userr();
		user.setMobno(dto.getMobileNo());
		user.setPassword(passwordEncoder.encode(dto.getPassword()));
		user.setRole("CUSTOMER");
		userrRepo.save(user);

		Customer c = new Customer();
		c.setName(dto.getName().trim());
		c.setEmailId(dto.getEmailId().trim());
		c.setAge(dto.getAge());
		c.setGender(dto.getGender().trim());
		c.setMobileNo(dto.getMobileNo());
		c.setCurrentLoc(city);
		c.setBookingflag(false);
		c.setUserr(user);
		customerRepo.save(c);

		log.info("Registered new customer id={} city={}", c.getId(), city);
		return new ResponseStructure<>(HttpStatus.CREATED.value(), "Customer registered successfully", "SUCCESS");
	}

	@Transactional
	public ResponseStructure<String> deletecustomer(long mobileNo) {
		Customer c = customerRepo.findByMobileNo(mobileNo).orElseThrow(CustomerNotFoundException::new);

		List<Booking> bookings = bookingRepo.findByCustomerMobileNo(mobileNo);
		boolean hasActive = bookings.stream()
				.anyMatch(b -> b.getBookingStatus() != null && ACTIVE_STATUSES.contains(b.getBookingStatus().toUpperCase()));
		if (hasActive) {
			throw new BookingConflictException("Cancel or complete your active ride before deleting your account.");
		}
		if (!bookings.isEmpty()) {
			throw new BookingConflictException(
					"Accounts with past ride history cannot be permanently deleted to preserve billing records.");
		}

		Userr userr = c.getUserr();
		customerRepo.delete(c);
		if (userr != null) {
			userrRepo.delete(userr);
		}
		return new ResponseStructure<>(HttpStatus.OK.value(), "Customer account deleted", "Deleted");
	}

	public ResponseStructure<Customer> findCustomer(long mobileNo) {
		Customer c = customerRepo.findByMobileNo(mobileNo).orElseThrow(CustomerNotFoundException::new);
		return new ResponseStructure<>(HttpStatus.OK.value(), "Customer found", c);
	}

	@Transactional
	public ResponseStructure<Customer> updateProfile(long mobileNo, UpdateCustomerProfileDTO dto) {
		Customer c = customerRepo.findByMobileNo(mobileNo).orElseThrow(CustomerNotFoundException::new);
		c.setName(dto.getName().trim());
		c.setAge(dto.getAge());
		c.setGender(dto.getGender().trim());
		c.setEmailId(dto.getEmailId().trim());
		c.setCurrentLoc(dto.getCurrentLoc().trim());
		customerRepo.save(c);
		return new ResponseStructure<>(HttpStatus.OK.value(), "Profile updated successfully", c);
	}

	public ResponseStructure<AvailableVehiclesDTO> getAvailableVehicles(long mobileNumber, String sourceOverride,
			String destinationLocation) {
		Customer customer = customerRepo.findByMobileNo(mobileNumber)
				.orElseThrow(CustomerNotFoundException::new);

		String sourceLocation = (sourceOverride != null && !sourceOverride.isBlank())
				? sourceOverride.trim()
				: (customer.getCurrentLoc() == null ? "" : customer.getCurrentLoc().trim());

		String destination = destinationLocation == null ? "" : destinationLocation.trim();

		if (sourceLocation.isBlank() || destination.isBlank()) {
			throw new InvalidLocationException("Pickup and destination locations are required");
		}
		if (sourceLocation.equalsIgnoreCase(destination)) {
			throw new InvalidLocationException("Pickup and destination must be different locations");
		}

		LocationService.GeoPoint sourceCoords = locationService.getCoordinatesSafe(sourceLocation);
		LocationService.GeoPoint destCoords = locationService.getCoordinatesSafe(destination);
		LocationService.DistanceResult dist = locationService.getDistanceSafe(
				sourceCoords.lat(), sourceCoords.lon(), destCoords.lat(), destCoords.lon());

		double distanceKm = dist.distanceKm();
		double durationMinutes = Math.max(1.0, dist.durationMinutes());

		String searchCity = sourceCoords.city() != null && !sourceCoords.city().isBlank()
				? sourceCoords.city()
				: locationService.extractCityMatch(sourceLocation);

		List<Vehicle> vehicles = vehicleRepo.findVehiclesByCity(searchCity, "AVAILABLE");
		// If user entered a specific city with zero vehicles, also check customer's city substring safely
		if (vehicles.isEmpty() && !searchCity.equalsIgnoreCase(sourceLocation)) {
			vehicles = vehicleRepo.findVehiclesByCity(sourceLocation, "AVAILABLE");
		}

		List<VehicleDetailsDTO> dtoList = new ArrayList<>();
		for (Vehicle v : vehicles) {
			double vehicleSpeed = v.getAvgSpeed() > 5 ? v.getAvgSpeed() : 28.0;
			int estTime = Math.max(2, (int) Math.round(
					dist.estimated() ? (distanceKm / vehicleSpeed) * 60.0 : durationMinutes));
			int fare = Math.max(MINIMUM_FARE, (int) Math.round(distanceKm * Math.max(1, v.getPricePerKM())));
			double actualSpeed = estTime > 0 ? Math.round((distanceKm / (estTime / 60.0)) * 10.0) / 10.0 : vehicleSpeed;

			VehicleDetailsDTO dto = new VehicleDetailsDTO();
			dto.setV(v);
			dto.setFare(fare);
			dto.setEstimatedTime(estTime);
			dto.setAveragespeed(actualSpeed);
			dtoList.add(dto);
		}

		AvailableVehiclesDTO available = new AvailableVehiclesDTO();
		available.setAvailableVehicles(dtoList);
		available.setSourceLocation(sourceLocation);
		available.setDestination(destination);
		available.setDistance(distanceKm);
		available.setDurationMinutes((int) Math.round(durationMinutes));
		available.setSourceLat(sourceCoords.lat());
		available.setSourceLon(sourceCoords.lon());
		available.setDestLat(destCoords.lat());
		available.setDestLon(destCoords.lon());
		available.setEstimatedDistance(dist.estimated());
		available.setC(customer);

		String msg = dtoList.isEmpty()
				? "No available vehicles found in " + searchCity + " right now"
				: "Available vehicles fetched successfully";
		return new ResponseStructure<>(HttpStatus.OK.value(), msg, available);
	}

	@Transactional(readOnly = true)
	public ResponseEntity<ResponseStructure<BookingResponseDTO>> getActiveBooking(long mobileNo) {
		Customer customer = customerRepo.findByMobileNo(mobileNo)
				.orElseThrow(CustomerNotFoundException::new);
		List<Booking> active = bookingRepo.findActiveBookingsByCustomerMobile(customer.getMobileNo());
		if (active.isEmpty()) {
			throw new NoCurrentBookingException("You do not have an active ride right now");
		}
		BookingResponseDTO dto = BookingResponseDTO.from(active.get(0));
		ResponseStructure<BookingResponseDTO> rs = new ResponseStructure<>(HttpStatus.OK.value(),
				"Active booking fetched successfully", dto);
		return ResponseEntity.ok(rs);
	}

	@Transactional(readOnly = true)
	public ResponseStructure<List<BookingResponseDTO>> getCustomerBookings(long mobileNo) {
		if (!customerRepo.existsByMobileNo(mobileNo)) {
			throw new CustomerNotFoundException();
		}
		List<BookingResponseDTO> list = bookingRepo.findByCustomerMobileNoOrderByIdDesc(mobileNo)
				.stream()
				.map(BookingResponseDTO::from)
				.toList();
		return new ResponseStructure<>(HttpStatus.OK.value(), "Booking history fetched successfully", list);
	}

	@Transactional
	public CustomerCancelBookingResponseDTO cancelBookingByCustomerMobile(long mobileNo, int bookingId) {
		Customer customer = customerRepo.findByMobileNo(mobileNo).orElseThrow(CustomerNotFoundException::new);
		return cancelBookingInternal(customer, bookingId);
	}

	@Transactional
	public CustomerCancelBookingResponseDTO cancelBookingByCustomer(int custId, int bookingId) {
		Customer customer = customerRepo.findById(custId).orElseThrow(CustomerNotFoundException::new);
		return cancelBookingInternal(customer, bookingId);
	}

	private CustomerCancelBookingResponseDTO cancelBookingInternal(Customer customer, int bookingId) {
		Booking booking = bookingRepo.findById(bookingId)
				.orElseThrow(() -> new BookingNotFoundException("Booking not found"));

		if (booking.getCustomer() == null || booking.getCustomer().getId() != customer.getId()) {
			throw new UnauthorizedActionException("You can only cancel your own booking");
		}

		String status = booking.getBookingStatus() == null ? "" : booking.getBookingStatus().toUpperCase();
		if (!ACTIVE_STATUSES.contains(status)) {
			throw new BookingConflictException("This booking cannot be cancelled in its current status: " + status);
		}

		int penaltyCount = customer.getPenaltyCount();
		int fare = booking.getFare();
		int penaltyAmount = 0;
		if (penaltyCount == 1) {
			penaltyAmount = (fare * 10) / 100;
		} else if (penaltyCount >= 2) {
			penaltyAmount = (fare * 20) / 100;
		}

		booking.setBookingStatus("CANCELLED_BY_CUSTOMER");
		booking.setPenaltyAmount(penaltyAmount);
		bookingRepo.save(booking);

		customer.setPenaltyCount(penaltyCount + 1);
		customer.setBookingflag(false);
		customerRepo.save(customer);

		Vehicle vehicle = booking.getVehicle();
		if (vehicle != null) {
			vehicle.setAvailableStatus("AVAILABLE");
			vehicleRepo.save(vehicle);
		}

		log.info("Customer {} cancelled booking {} (penalty=INR {})", customer.getId(), bookingId, penaltyAmount);
		String message = (penaltyAmount == 0)
				? "Booking cancelled successfully. No penalty applied."
				: "Booking cancelled successfully. Cancellation penalty applied: ₹" + penaltyAmount;

		return new CustomerCancelBookingResponseDTO(message, "CANCELLED_BY_CUSTOMER", penaltyAmount);
	}
}
