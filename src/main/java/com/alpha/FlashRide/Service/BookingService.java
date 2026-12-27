package com.alpha.FlashRide.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.alpha.FlashRide.ResponseStructure;
import com.alpha.FlashRide.DTO.BookingDTO;
import com.alpha.FlashRide.DTO.BookingResponseDTO;
import com.alpha.FlashRide.Repository.BookingRepository;
import com.alpha.FlashRide.Repository.CustomerRepository;
import com.alpha.FlashRide.Repository.DriverRepository;
import com.alpha.FlashRide.Repository.VehicleRepository;
import com.alpha.FlashRide.entity.Booking;
import com.alpha.FlashRide.entity.Customer;
import com.alpha.FlashRide.entity.Driver;
import com.alpha.FlashRide.entity.Vehicle;
import com.alpha.FlashRide.exception.BookingConflictException;
import com.alpha.FlashRide.exception.BookingNotFoundException;
import com.alpha.FlashRide.exception.CustomerNotFoundException;
import com.alpha.FlashRide.exception.InvalidLocationException;
import com.alpha.FlashRide.exception.UnauthorizedActionException;
import com.alpha.FlashRide.exception.VehicleNotFoundException;

@Service
public class BookingService {

	private static final Logger log = LoggerFactory.getLogger(BookingService.class);
	private static final Set<String> ACTIVE_STATUSES = Set.of("BOOKED", "ACCEPTED", "IN_PROGRESS", "PENDING");

	@Autowired
	private MailService mailService;

	@Autowired
	private CustomerRepository customerRepository;

	@Autowired
	private DriverRepository driverRepository;

	@Autowired
	private VehicleRepository vehicleRepository;

	@Autowired
	private BookingRepository bookingRepository;

	@Autowired
	private LocationService locationService;

	@Transactional
	public ResponseStructure<BookingResponseDTO> bookVehicle(Long customerMobile, BookingDTO dto) {
		Customer customer = customerRepository.findByMobileNo(customerMobile)
				.orElseThrow(CustomerNotFoundException::new);

		List<Booking> existingActive = bookingRepository.findActiveBookingsByCustomerMobile(customerMobile);
		if (!existingActive.isEmpty()) {
			throw new BookingConflictException(
					"You already have an active booking (#" + existingActive.get(0).getId() + "). Complete or cancel it first.");
		}

		if (dto.getSourceLoc() == null || dto.getSourceLoc().isBlank()
				|| dto.getDestinationLoc() == null || dto.getDestinationLoc().isBlank()) {
			throw new InvalidLocationException("Pickup and destination locations are required");
		}
		if (dto.getSourceLoc().trim().equalsIgnoreCase(dto.getDestinationLoc().trim())) {
			throw new InvalidLocationException("Pickup and destination must be different");
		}

		Vehicle vehicle = vehicleRepository.findByIdForUpdate(dto.getVehicleid())
				.orElseThrow(() -> new VehicleNotFoundException("Vehicle not found with id: " + dto.getVehicleid()));

		String vehicleStatus = vehicle.getAvailableStatus() == null ? "" : vehicle.getAvailableStatus().trim().toUpperCase();
		if (!"AVAILABLE".equals(vehicleStatus)) {
			throw new BookingConflictException("Selected vehicle is currently unavailable. Please choose another ride.");
		}

		Driver driver = vehicle.getDriver();
		if (driver != null && driver.getStatus() != null) {
			String driverStatus = driver.getStatus().trim().toUpperCase();
			if ("BLOCKED".equals(driverStatus) || "OFFLINE".equals(driverStatus)) {
				throw new BookingConflictException("Assigned driver is currently unavailable.");
			}
		}

		// Server-side coordinate resolution & authoritative fare/distance calculation
		Double srcLat = dto.getSourceLat();
		Double srcLon = dto.getSourceLon();
		Double dstLat = dto.getDestLat();
		Double dstLon = dto.getDestLon();

		if (srcLat == null || srcLon == null) {
			LocationService.GeoPoint p = locationService.getCoordinatesSafe(dto.getSourceLoc());
			srcLat = p.lat();
			srcLon = p.lon();
		}
		if (dstLat == null || dstLon == null) {
			LocationService.GeoPoint p = locationService.getCoordinatesSafe(dto.getDestinationLoc());
			dstLat = p.lat();
			dstLon = p.lon();
		}

		LocationService.DistanceResult dist = locationService.getDistanceSafe(srcLat, srcLon, dstLat, dstLon);
		int distanceKm = Math.max(1, (int) Math.round(dist.distanceKm()));
		int fare = Math.max(CustomerService.MINIMUM_FARE,
				(int) Math.round(dist.distanceKm() * Math.max(1, vehicle.getPricePerKM())));
		double speed = vehicle.getAvgSpeed() > 5 ? vehicle.getAvgSpeed() : 28.0;
		int estimatedTime = Math.max(2, (int) Math.round(
				dist.estimated() ? (dist.distanceKm() / speed) * 60.0 : dist.durationMinutes()));

		Booking booking = new Booking();
		booking.setCustomer(customer);
		booking.setVehicle(vehicle);
		booking.setSourceLoc(dto.getSourceLoc().trim());
		booking.setDestinationLoc(dto.getDestinationLoc().trim());
		booking.setDistanceTravelled(distanceKm);
		booking.setFare(fare);
		booking.setEstimatedTime(estimatedTime);
		booking.setSourceLat(srcLat);
		booking.setSourceLon(srcLon);
		booking.setDestLat(dstLat);
		booking.setDestLon(dstLon);
		booking.setBookingStatus("BOOKED");
		booking.setPaymentStatus("NOT_PAID");
		booking.setPenaltyAmount(0);
		bookingRepository.save(booking);

		customer.setBookingflag(true);
		customerRepository.save(customer);

		vehicle.setAvailableStatus("BOOKED");
		vehicleRepository.save(vehicle);

		mailService.sendMail(customer.getEmailId(), "Flash Ride Booking Confirmed (#" + booking.getId() + ")",
				"Your ride from " + booking.getSourceLoc() + " to " + booking.getDestinationLoc()
						+ " is booked. Estimated fare: ₹" + fare);

		log.info("Booking created id={} customer={} vehicle={} fare=INR {}", booking.getId(), customer.getId(),
				vehicle.getId(), fare);
		return new ResponseStructure<>(HttpStatus.CREATED.value(), "Vehicle successfully booked",
				BookingResponseDTO.from(booking));
	}

	@Transactional(readOnly = true)
	public ResponseStructure<BookingResponseDTO> getBookingByIdForUser(int bookingId, long mobileNo, String role) {
		Booking booking = bookingRepository.findById(bookingId)
				.orElseThrow(() -> new BookingNotFoundException("Booking not found"));

		boolean isAdmin = "ROLE_ADMIN".equalsIgnoreCase(role) || "ADMIN".equalsIgnoreCase(role);
		boolean isCustomerOwner = booking.getCustomer() != null && booking.getCustomer().getMobileNo() == mobileNo;
		boolean isDriverOwner = booking.getVehicle() != null && booking.getVehicle().getDriver() != null
				&& booking.getVehicle().getDriver().getMobileno() != null
				&& booking.getVehicle().getDriver().getMobileno() == mobileNo;

		if (!isAdmin && !isCustomerOwner && !isDriverOwner) {
			throw new UnauthorizedActionException("You are not authorized to view this booking");
		}
		return new ResponseStructure<>(HttpStatus.OK.value(), "Booking details fetched", BookingResponseDTO.from(booking));
	}
}
