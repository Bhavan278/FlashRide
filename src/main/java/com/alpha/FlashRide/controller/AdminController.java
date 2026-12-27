package com.alpha.FlashRide.controller;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.alpha.FlashRide.ResponseStructure;
import com.alpha.FlashRide.DTO.AdminStatsDTO;
import com.alpha.FlashRide.DTO.BookingResponseDTO;
import com.alpha.FlashRide.DTO.PaymentResponseDTO;
import com.alpha.FlashRide.Service.AdminService;
import com.alpha.FlashRide.entity.Customer;
import com.alpha.FlashRide.entity.Driver;
import com.alpha.FlashRide.entity.Vehicle;

@RestController
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

	@Autowired
	private AdminService adminService;

	@GetMapping("/stats")
	public ResponseEntity<ResponseStructure<AdminStatsDTO>> getStats() {
		return ResponseEntity.ok(adminService.getDashboardStats());
	}

	@GetMapping("/users")
	public ResponseEntity<ResponseStructure<List<Map<String, Object>>>> getUsers() {
		return ResponseEntity.ok(adminService.getAllUsers());
	}

	@GetMapping("/customers")
	public ResponseEntity<ResponseStructure<List<Customer>>> getCustomers() {
		return ResponseEntity.ok(adminService.getAllCustomers());
	}

	@GetMapping("/drivers")
	public ResponseEntity<ResponseStructure<List<Map<String, Object>>>> getDrivers() {
		return ResponseEntity.ok(adminService.getAllDrivers());
	}

	@PutMapping("/drivers/{id}/status")
	public ResponseEntity<ResponseStructure<Driver>> updateDriverStatus(
			@PathVariable int id, @RequestParam String status) {
		return ResponseEntity.ok(adminService.updateDriverStatus(id, status));
	}

	@GetMapping("/vehicles")
	public ResponseEntity<ResponseStructure<List<Vehicle>>> getVehicles() {
		return ResponseEntity.ok(adminService.getAllVehicles());
	}

	@GetMapping("/bookings")
	public ResponseEntity<ResponseStructure<List<BookingResponseDTO>>> getBookings() {
		return ResponseEntity.ok(adminService.getAllBookings());
	}

	@GetMapping("/payments")
	public ResponseEntity<ResponseStructure<List<PaymentResponseDTO>>> getPayments() {
		return ResponseEntity.ok(adminService.getAllPayments());
	}
}
