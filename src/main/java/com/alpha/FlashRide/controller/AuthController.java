package com.alpha.FlashRide.controller;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.alpha.FlashRide.ResponseStructure;
import com.alpha.FlashRide.DTO.AuthResponseDTO;
import com.alpha.FlashRide.DTO.ChangePasswordDTO;
import com.alpha.FlashRide.DTO.LoginRequestDTO;
import com.alpha.FlashRide.DTO.RegisterCustomerDTO;
import com.alpha.FlashRide.DTO.RegisterDriverVehicleDTO;
import com.alpha.FlashRide.Repository.CustomerRepository;
import com.alpha.FlashRide.Repository.DriverRepository;
import com.alpha.FlashRide.Repository.UserrRepo;
import com.alpha.FlashRide.Service.CustomerService;
import com.alpha.FlashRide.Service.DriverService;
import com.alpha.FlashRide.entity.Customer;
import com.alpha.FlashRide.entity.Driver;
import com.alpha.FlashRide.entity.Userr;
import com.alpha.FlashRide.security.JwtUtils;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/auth")
public class AuthController {

	@Autowired
	private AuthenticationManager authenticationManager;

	@Autowired
	private JwtUtils jwtUtils;

	@Autowired
	private CustomerService customerService;

	@Autowired
	private DriverService driverService;

	private final UserrRepo userrRepository;
	private final CustomerRepository customerRepository;
	private final DriverRepository driverRepository;
	private final PasswordEncoder passwordEncoder;

	public AuthController(UserrRepo userrRepository, CustomerRepository customerRepository,
			DriverRepository driverRepository, PasswordEncoder passwordEncoder) {
		this.userrRepository = userrRepository;
		this.customerRepository = customerRepository;
		this.driverRepository = driverRepository;
		this.passwordEncoder = passwordEncoder;
	}

	@PostMapping("/register/customer")
	public ResponseEntity<ResponseStructure<String>> registerCustomer(@Valid @RequestBody RegisterCustomerDTO dto) {
		ResponseStructure<String> rs = customerService.saveCustomer(dto);
		return ResponseEntity.status(HttpStatus.CREATED).body(rs);
	}

	@PostMapping("/register/driver")
	public ResponseEntity<ResponseStructure<String>> registerDriver(@Valid @RequestBody RegisterDriverVehicleDTO dto) {
		driverService.saveDriverDTO(dto);
		ResponseStructure<String> rs = new ResponseStructure<>(HttpStatus.CREATED.value(),
				"Driver and vehicle registered successfully", "SUCCESS");
		return ResponseEntity.status(HttpStatus.CREATED).body(rs);
	}

	@PostMapping("/login")
	public ResponseEntity<ResponseStructure<AuthResponseDTO>> login(@Valid @RequestBody LoginRequestDTO dto) {
		authenticationManager.authenticate(
				new UsernamePasswordAuthenticationToken(String.valueOf(dto.getMobileNo()), dto.getPassword()));

		Userr user = userrRepository.findByMobno(dto.getMobileNo())
				.orElseThrow(() -> new BadCredentialsException("Invalid credentials"));

		String role = user.getRole().toUpperCase();
		String token = jwtUtils.generateToken(String.valueOf(dto.getMobileNo()), role);

		Integer profileId = null;
		String name = "Flash Ride User";
		String email = null;

		if ("CUSTOMER".equals(role)) {
			Customer c = customerRepository.findByMobileNo(dto.getMobileNo()).orElse(null);
			if (c != null) {
				profileId = c.getId();
				name = c.getName();
				email = c.getEmailId();
			}
		} else if ("DRIVER".equals(role)) {
			Driver d = driverRepository.findByMobileno(dto.getMobileNo()).orElse(null);
			if (d != null) {
				profileId = d.getId();
				name = d.getName();
				email = d.getMailid();
			}
		} else if ("ADMIN".equals(role)) {
			profileId = user.getId();
			name = "Flash Ride Admin";
		}

		AuthResponseDTO payload = new AuthResponseDTO(token, role, dto.getMobileNo(), profileId, name, email,
				jwtUtils.getExpirationMs());
		return ResponseEntity.ok(new ResponseStructure<>(200, "Login successful", payload));
	}

	@GetMapping("/me")
	@Transactional(readOnly = true)
	public ResponseEntity<ResponseStructure<Map<String, Object>>> me() {
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		long mobileNo = Long.parseLong(auth.getName());
		Userr user = userrRepository.findByMobno(mobileNo)
				.orElseThrow(() -> new BadCredentialsException("User not found"));

		Map<String, Object> info = new LinkedHashMap<>();
		info.put("userId", user.getId());
		info.put("mobileNo", user.getMobno());
		info.put("role", user.getRole().toUpperCase());

		if ("CUSTOMER".equalsIgnoreCase(user.getRole())) {
			customerRepository.findByMobileNo(mobileNo).ifPresent(c -> {
				info.put("profileId", c.getId());
				info.put("name", c.getName());
				info.put("email", c.getEmailId());
				info.put("currentLoc", c.getCurrentLoc());
				info.put("age", c.getAge());
				info.put("gender", c.getGender());
				info.put("bookingFlag", c.isBookingflag());
				info.put("penaltyCount", c.getPenaltyCount());
			});
		} else if ("DRIVER".equalsIgnoreCase(user.getRole())) {
			driverRepository.findByMobileno(mobileNo).ifPresent(d -> {
				info.put("profileId", d.getId());
				info.put("name", d.getName());
				info.put("email", d.getMailid());
				info.put("status", d.getStatus());
				info.put("upiId", d.getUpiid());
				info.put("licenseNo", d.getLicenseNo());
				if (d.getVehicle() != null) {
					info.put("vehicle", d.getVehicle());
				}
			});
		} else {
			info.put("profileId", user.getId());
			info.put("name", "Flash Ride Admin");
		}
		return ResponseEntity.ok(new ResponseStructure<>(200, "Authenticated user fetched", info));
	}

	@PutMapping("/change-password")
	@Transactional
	public ResponseEntity<ResponseStructure<String>> changePassword(@Valid @RequestBody ChangePasswordDTO dto) {
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		long mobileNo = Long.parseLong(auth.getName());
		Userr user = userrRepository.findByMobno(mobileNo)
				.orElseThrow(() -> new BadCredentialsException("User not found"));

		if (!passwordEncoder.matches(dto.getCurrentPassword(), user.getPassword())) {
			throw new IllegalArgumentException("Current password is incorrect");
		}
		if (dto.getCurrentPassword().equals(dto.getNewPassword())) {
			throw new IllegalArgumentException("New password must be different from current password");
		}
		user.setPassword(passwordEncoder.encode(dto.getNewPassword()));
		userrRepository.save(user);
		return ResponseEntity.ok(new ResponseStructure<>(200, "Password changed successfully", "UPDATED"));
	}
}
