package com.alpha.FlashRide.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.alpha.FlashRide.ResponseStructure;
import com.alpha.FlashRide.DTO.PaymentResponseDTO;
import com.alpha.FlashRide.Repository.PaymentRepository;
import com.alpha.FlashRide.entity.Payment;
import com.alpha.FlashRide.exception.BookingNotFoundException;
import com.alpha.FlashRide.exception.UnauthorizedActionException;

@RestController
@RequestMapping("/payments")
public class PaymentController {

	@Autowired
	private PaymentRepository paymentRepository;

	@GetMapping("/my")
	@Transactional(readOnly = true)
	public ResponseEntity<ResponseStructure<List<PaymentResponseDTO>>> getMyPayments() {
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		long mobile = Long.parseLong(auth.getName());
		String role = auth.getAuthorities().stream().map(GrantedAuthority::getAuthority).findFirst().orElse("");

		List<Payment> payments;
		if ("ROLE_ADMIN".equals(role)) {
			payments = paymentRepository.findAllByOrderByIdDesc();
		} else if ("ROLE_DRIVER".equals(role)) {
			payments = paymentRepository.findByDriverMobileNoOrderByIdDesc(mobile);
		} else {
			payments = paymentRepository.findByCustomerMobileNoOrderByIdDesc(mobile);
		}
		List<PaymentResponseDTO> dtos = payments.stream().map(PaymentResponseDTO::from).toList();
		return ResponseEntity.ok(new ResponseStructure<>(200, "Payments fetched successfully", dtos));
	}

	@GetMapping("/booking/{bookingId}")
	@Transactional(readOnly = true)
	public ResponseEntity<ResponseStructure<PaymentResponseDTO>> getPaymentByBooking(@PathVariable int bookingId) {
		Payment payment = paymentRepository.findByBookingId(bookingId)
				.orElseThrow(() -> new BookingNotFoundException("No payment record found for booking #" + bookingId));

		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		long mobile = Long.parseLong(auth.getName());
		String role = auth.getAuthorities().stream().map(GrantedAuthority::getAuthority).findFirst().orElse("");

		boolean isAdmin = "ROLE_ADMIN".equals(role);
		boolean isCustomerOwner = payment.getCustomer() != null && payment.getCustomer().getMobileNo() == mobile;
		boolean isDriverOwner = payment.getVehicle() != null && payment.getVehicle().getDriver() != null
				&& payment.getVehicle().getDriver().getMobileno() != null
				&& payment.getVehicle().getDriver().getMobileno() == mobile;

		if (!isAdmin && !isCustomerOwner && !isDriverOwner) {
			throw new UnauthorizedActionException("You are not authorized to view this payment");
		}
		return ResponseEntity
				.ok(new ResponseStructure<>(200, "Payment receipt fetched", PaymentResponseDTO.from(payment)));
	}
}
