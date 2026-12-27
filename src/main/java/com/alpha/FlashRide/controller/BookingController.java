package com.alpha.FlashRide.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.alpha.FlashRide.ResponseStructure;
import com.alpha.FlashRide.DTO.BookingDTO;
import com.alpha.FlashRide.DTO.BookingResponseDTO;
import com.alpha.FlashRide.Service.BookingService;

import jakarta.validation.Valid;

@RestController
public class BookingController {

	@Autowired
	private BookingService bookingService;

	private long getMobileFromToken() {
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		return Long.parseLong(auth.getName());
	}

	@PostMapping("/bookVehicle")
	public ResponseEntity<ResponseStructure<BookingResponseDTO>> bookVehicle(
			@RequestParam(required = false) Long mobileNo,
			@Valid @RequestBody BookingDTO bookingdto) {
		// Always bind booking to authenticated JWT user, never client-supplied mobileNo
		ResponseStructure<BookingResponseDTO> response = bookingService.bookVehicle(getMobileFromToken(), bookingdto);
		return ResponseEntity.status(HttpStatus.CREATED).body(response);
	}

	@GetMapping("/bookings/{id}")
	public ResponseEntity<ResponseStructure<BookingResponseDTO>> getBookingById(@PathVariable int id) {
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		String role = auth.getAuthorities().stream()
				.map(GrantedAuthority::getAuthority)
				.findFirst()
				.orElse("");
		return ResponseEntity.ok(bookingService.getBookingByIdForUser(id, Long.parseLong(auth.getName()), role));
	}
}
