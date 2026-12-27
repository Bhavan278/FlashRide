package com.alpha.FlashRide.controller;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.alpha.FlashRide.ResponseStructure;
import com.alpha.FlashRide.DTO.BookingResponseDTO;
import com.alpha.FlashRide.DTO.CancelBookingResponseDTO;
import com.alpha.FlashRide.DTO.RegisterDriverVehicleDTO;
import com.alpha.FlashRide.DTO.RideCompletionDTO;
import com.alpha.FlashRide.DTO.UpdateDriverProfileDTO;
import com.alpha.FlashRide.Service.DriverService;
import com.alpha.FlashRide.entity.Driver;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/driver")
public class DriverController {

	@Autowired
	private DriverService ds;

	private long getMobileFromToken() {
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		return Long.parseLong(auth.getName());
	}

	@PostMapping("/savedriver")
	public ResponseEntity<ResponseStructure<Driver>> saveRegisterDriverVehicleDTO(
			@Valid @RequestBody RegisterDriverVehicleDTO driverDTO) {
		return ds.saveDriverDTO(driverDTO);
	}

	@GetMapping("/finddriver")
	public ResponseEntity<ResponseStructure<Driver>> getLoggedInDriver() {
		return ds.findDriverByMobile(getMobileFromToken());
	}

	@GetMapping("/profile")
	public ResponseEntity<ResponseStructure<Map<String, Object>>> getDriverProfileWithVehicle() {
		return ds.findDriverProfileByMobile(getMobileFromToken());
	}

	@PutMapping("/profile")
	public ResponseEntity<ResponseStructure<Driver>> updateDriverProfile(
			@Valid @RequestBody UpdateDriverProfileDTO dto) {
		return ds.updateProfile(getMobileFromToken(), dto);
	}

	@PutMapping("/status")
	public ResponseEntity<ResponseStructure<Driver>> updateStatus(@RequestParam String status) {
		return ds.updateDriverStatus(getMobileFromToken(), status);
	}

	@DeleteMapping("/deletedriver")
	public ResponseEntity<ResponseStructure<String>> deleteDriver() {
		return ds.deleteDriver(getMobileFromToken());
	}

	@PutMapping("/updatedrivervehicleloc")
	public ResponseEntity<ResponseStructure<String>> updateLocation(@RequestParam String latitude,
			@RequestParam String longitude) {
		return ds.updateDriverLocation(getMobileFromToken(), latitude, longitude);
	}

	@GetMapping("/bookings")
	public ResponseEntity<ResponseStructure<List<BookingResponseDTO>>> getDriverBookings() {
		return ResponseEntity.ok(ds.getDriverBookings(getMobileFromToken()));
	}

	@GetMapping("/earnings")
	public ResponseEntity<ResponseStructure<Map<String, Object>>> getDriverEarnings() {
		return ResponseEntity.ok(ds.getDriverEarnings(getMobileFromToken()));
	}

	@PutMapping("/bookings/{bookingId}/accept")
	public ResponseEntity<ResponseStructure<BookingResponseDTO>> acceptRide(@PathVariable int bookingId) {
		return ResponseEntity.ok(ds.acceptRide(getMobileFromToken(), bookingId));
	}

	@PutMapping("/bookings/{bookingId}/start")
	public ResponseEntity<ResponseStructure<BookingResponseDTO>> startRide(@PathVariable int bookingId) {
		return ResponseEntity.ok(ds.startRide(getMobileFromToken(), bookingId));
	}

	@PutMapping("/completeride")
	public ResponseEntity<ResponseStructure<RideCompletionDTO>> completeRide(
			@RequestParam int bookingId,
			@RequestParam String paymentType) {
		return ds.completeRide(getMobileFromToken(), bookingId, paymentType);
	}

	@PostMapping("/bookings/{bookingId}/cancel")
	public ResponseEntity<CancelBookingResponseDTO> cancelBookingById(@PathVariable int bookingId) {
		return ResponseEntity.ok(ds.cancelBookingByDriverMobile(getMobileFromToken(), bookingId));
	}

	// Legacy endpoint — enforces authenticated driver ownership
	@PostMapping("/cancelbooking")
	public ResponseEntity<CancelBookingResponseDTO> cancelBooking(
			@RequestParam(value = "driverId", required = false) Integer driverId,
			@RequestParam("bookingId") int bookingId) {
		return ResponseEntity.ok(ds.cancelBookingByDriverMobile(getMobileFromToken(), bookingId));
	}
}
