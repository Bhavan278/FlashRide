package com.alpha.FlashRide.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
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
import com.alpha.FlashRide.DTO.AvailableVehiclesDTO;
import com.alpha.FlashRide.DTO.BookingResponseDTO;
import com.alpha.FlashRide.DTO.CustomerCancelBookingResponseDTO;
import com.alpha.FlashRide.DTO.RegisterCustomerDTO;
import com.alpha.FlashRide.DTO.UpdateCustomerProfileDTO;
import com.alpha.FlashRide.Service.CustomerService;
import com.alpha.FlashRide.entity.Customer;

import jakarta.validation.Valid;

@RequestMapping("/customer")
@RestController
public class CustomerController {

	@Autowired
	private CustomerService customerService;

	private long getMobileFromToken() {
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		return Long.parseLong(auth.getName());
	}

	// Legacy public registration endpoint retained securely
	@PostMapping("/registercustomer")
	public ResponseEntity<ResponseStructure<String>> registerCustomer(@Valid @RequestBody RegisterCustomerDTO dto) {
		return ResponseEntity.status(HttpStatus.CREATED).body(customerService.saveCustomer(dto));
	}

	@GetMapping("/profile")
	public ResponseEntity<ResponseStructure<Customer>> getProfile() {
		return ResponseEntity.ok(customerService.findCustomer(getMobileFromToken()));
	}

	@PutMapping("/profile")
	public ResponseEntity<ResponseStructure<Customer>> updateProfile(
			@Valid @RequestBody UpdateCustomerProfileDTO dto) {
		return ResponseEntity.ok(customerService.updateProfile(getMobileFromToken(), dto));
	}

	@DeleteMapping("/deletecustomer")
	public ResponseEntity<ResponseStructure<String>> deleteCustomer() {
		return ResponseEntity.ok(customerService.deletecustomer(getMobileFromToken()));
	}

	// Legacy alias — ignores caller-supplied mobileNo to prevent IDOR
	@GetMapping("/findcustomer")
	public ResponseEntity<ResponseStructure<Customer>> findCustomer(
			@RequestParam(required = false) Long mobileNo) {
		return ResponseEntity.ok(customerService.findCustomer(getMobileFromToken()));
	}

	@GetMapping("/seeavailableVehicles")
	public ResponseEntity<ResponseStructure<AvailableVehiclesDTO>> availableVehicles(
			@RequestParam(required = false) String source,
			@RequestParam String destination) {
		return ResponseEntity
				.ok(customerService.getAvailableVehicles(getMobileFromToken(), source, destination));
	}

	@GetMapping("/active-booking")
	public ResponseEntity<ResponseStructure<BookingResponseDTO>> activeBooking() {
		return customerService.getActiveBooking(getMobileFromToken());
	}

	// Fixed legacy route that previously called findCustomer()
	@GetMapping("/seeactivebookings")
	public ResponseEntity<ResponseStructure<BookingResponseDTO>> customerSeeActiveBooking(
			@RequestParam(required = false) Long mobileno) {
		return customerService.getActiveBooking(getMobileFromToken());
	}

	@GetMapping("/bookings")
	public ResponseEntity<ResponseStructure<List<BookingResponseDTO>>> getMyBookings() {
		return ResponseEntity.ok(customerService.getCustomerBookings(getMobileFromToken()));
	}

	@PostMapping("/bookings/{bookingId}/cancel")
	public ResponseEntity<CustomerCancelBookingResponseDTO> cancelBookingById(@PathVariable int bookingId) {
		return ResponseEntity.ok(customerService.cancelBookingByCustomerMobile(getMobileFromToken(), bookingId));
	}

	// Legacy cancel endpoint — enforces JWT identity instead of trusting custid
	@PostMapping("/customercancelbooking")
	public ResponseEntity<CustomerCancelBookingResponseDTO> cancelBooking(
			@RequestParam("bookingid") int bookingId,
			@RequestParam(value = "custid", required = false) Integer customerId) {
		return ResponseEntity.ok(customerService.cancelBookingByCustomerMobile(getMobileFromToken(), bookingId));
	}
}
