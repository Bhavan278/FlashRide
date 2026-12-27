package com.alpha.FlashRide.Service;

import java.sql.Date;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.alpha.FlashRide.ResponseStructure;
import com.alpha.FlashRide.DTO.AdminStatsDTO;
import com.alpha.FlashRide.DTO.BookingResponseDTO;
import com.alpha.FlashRide.DTO.PaymentResponseDTO;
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
import com.alpha.FlashRide.exception.DriverNotFoundException;

@Service
public class AdminService {

	private static final Set<String> ACTIVE_STATUSES = Set.of("BOOKED", "ACCEPTED", "IN_PROGRESS", "PENDING");

	@Autowired
	private UserrRepo userrRepo;
	@Autowired
	private CustomerRepository customerRepo;
	@Autowired
	private DriverRepository driverRepo;
	@Autowired
	private VehicleRepository vehicleRepo;
	@Autowired
	private BookingRepository bookingRepo;
	@Autowired
	private PaymentRepository paymentRepo;

	@Transactional(readOnly = true)
	public ResponseStructure<AdminStatsDTO> getDashboardStats() {
		List<Userr> users = userrRepo.findAll();
		List<Customer> customers = customerRepo.findAll();
		List<Driver> drivers = driverRepo.findAll();
		List<Vehicle> vehicles = vehicleRepo.findAll();
		List<Booking> bookings = bookingRepo.findAll();
		List<Payment> payments = paymentRepo.findAll();

		AdminStatsDTO stats = new AdminStatsDTO();
		stats.setTotalUsers(users.size());
		stats.setTotalCustomers(customers.size());
		stats.setTotalDrivers(drivers.size());
		stats.setActiveDrivers(drivers.stream().filter(d -> "AVAILABLE".equalsIgnoreCase(d.getStatus())).count());
		stats.setBlockedDrivers(drivers.stream().filter(d -> "BLOCKED".equalsIgnoreCase(d.getStatus())).count());
		stats.setTotalVehicles(vehicles.size());
		stats.setAvailableVehicles(vehicles.stream().filter(v -> "AVAILABLE".equalsIgnoreCase(v.getAvailableStatus())).count());
		stats.setTotalBookings(bookings.size());
		stats.setActiveBookings(bookings.stream()
				.filter(b -> b.getBookingStatus() != null && ACTIVE_STATUSES.contains(b.getBookingStatus().toUpperCase()))
				.count());
		stats.setCompletedBookings(bookings.stream()
				.filter(b -> "COMPLETED".equalsIgnoreCase(b.getBookingStatus())).count());
		stats.setCancelledBookings(bookings.stream()
				.filter(b -> b.getBookingStatus() != null && b.getBookingStatus().toUpperCase().startsWith("CANCELLED"))
				.count());
		stats.setTotalRevenue(payments.stream().mapToLong(Payment::getAmount).sum());
		stats.setTotalPenalties(payments.stream().mapToLong(Payment::getPenaltyAmount).sum());

		Map<String, Long> byStatus = new LinkedHashMap<>();
		for (Booking b : bookings) {
			String st = b.getBookingStatus() == null ? "UNKNOWN" : b.getBookingStatus().toUpperCase();
			byStatus.merge(st, 1L, Long::sum);
		}
		stats.setBookingsByStatus(byStatus);

		Map<String, Long> byPayment = new LinkedHashMap<>();
		for (Payment p : payments) {
			String pt = p.getPaymenttype() == null ? "OTHER" : p.getPaymenttype().toUpperCase();
			byPayment.merge(pt, (long) p.getAmount(), Long::sum);
		}
		stats.setRevenueByPaymentType(byPayment);

		Map<String, Long> byVehicleType = new LinkedHashMap<>();
		for (Booking b : bookings) {
			String vt = (b.getVehicle() != null && b.getVehicle().getType() != null)
					? b.getVehicle().getType().toUpperCase()
					: "OTHER";
			byVehicleType.merge(vt, 1L, Long::sum);
		}
		stats.setRidesByVehicleType(byVehicleType);

		Map<Date, Long> trendMap = new TreeMap<>();
		for (Payment p : payments) {
			if (p.getPaymentDate() != null) {
				trendMap.merge(p.getPaymentDate(), (long) p.getAmount(), Long::sum);
			}
		}
		List<Map<String, Object>> trend = new ArrayList<>();
		for (Map.Entry<Date, Long> entry : trendMap.entrySet()) {
			Map<String, Object> point = new LinkedHashMap<>();
			point.put("date", entry.getKey().toString());
			point.put("revenue", entry.getValue());
			trend.add(point);
		}
		stats.setRevenueTrend(trend);

		return new ResponseStructure<>(200, "Admin statistics fetched", stats);
	}

	@Transactional(readOnly = true)
	public ResponseStructure<List<Map<String, Object>>> getAllUsers() {
		List<Map<String, Object>> list = userrRepo.findAll().stream().map(u -> {
			Map<String, Object> m = new LinkedHashMap<>();
			m.put("id", u.getId());
			m.put("mobileNo", u.getMobno());
			m.put("role", u.getRole());
			return m;
		}).toList();
		return new ResponseStructure<>(200, "Users fetched", list);
	}

	@Transactional(readOnly = true)
	public ResponseStructure<List<Customer>> getAllCustomers() {
		return new ResponseStructure<>(200, "Customers fetched", customerRepo.findAll());
	}

	@Transactional(readOnly = true)
	public ResponseStructure<List<Map<String, Object>>> getAllDrivers() {
		List<Map<String, Object>> list = driverRepo.findAll().stream().map(d -> {
			Map<String, Object> m = new LinkedHashMap<>();
			m.put("id", d.getId());
			m.put("name", d.getName());
			m.put("mobileNo", d.getMobileno());
			m.put("email", d.getMailid());
			m.put("age", d.getAge());
			m.put("gender", d.getGender());
			m.put("licenseNo", d.getLicenseNo());
			m.put("upiId", d.getUpiid());
			m.put("status", d.getStatus());
			if (d.getVehicle() != null) {
				m.put("vehicleId", d.getVehicle().getId());
				m.put("vehicleName", d.getVehicle().getName());
				m.put("vehicleNo", d.getVehicle().getVehicleNo());
				m.put("vehicleType", d.getVehicle().getType());
				m.put("vehicleCity", d.getVehicle().getCurrentCity());
				m.put("vehicleStatus", d.getVehicle().getAvailableStatus());
				m.put("pricePerKM", d.getVehicle().getPricePerKM());
			}
			return m;
		}).toList();
		return new ResponseStructure<>(200, "Drivers fetched", list);
	}

	@Transactional
	public ResponseStructure<Driver> updateDriverStatus(int driverId, String status) {
		Driver driver = driverRepo.findById(driverId)
				.orElseThrow(() -> new DriverNotFoundException("Driver not found with id: " + driverId));
		String normalized = status == null ? "" : status.trim().toUpperCase();
		if (!Set.of("AVAILABLE", "OFFLINE", "BLOCKED").contains(normalized)) {
			throw new IllegalArgumentException("Status must be AVAILABLE, OFFLINE, or BLOCKED");
		}
		driver.setStatus(normalized);
		driverRepo.save(driver);

		Vehicle v = driver.getVehicle();
		if (v != null && !"BOOKED".equalsIgnoreCase(v.getAvailableStatus())) {
			v.setAvailableStatus("AVAILABLE".equals(normalized) ? "AVAILABLE" : "OFFLINE");
			vehicleRepo.save(v);
		}
		return new ResponseStructure<>(200, "Driver status updated to " + normalized, driver);
	}

	@Transactional(readOnly = true)
	public ResponseStructure<List<Vehicle>> getAllVehicles() {
		return new ResponseStructure<>(200, "Vehicles fetched", vehicleRepo.findAll());
	}

	@Transactional(readOnly = true)
	public ResponseStructure<List<BookingResponseDTO>> getAllBookings() {
		List<BookingResponseDTO> list = bookingRepo.findAllByOrderByIdDesc()
				.stream().map(BookingResponseDTO::from).toList();
		return new ResponseStructure<>(200, "Bookings fetched", list);
	}

	@Transactional(readOnly = true)
	public ResponseStructure<List<PaymentResponseDTO>> getAllPayments() {
		List<PaymentResponseDTO> list = paymentRepo.findAllByOrderByIdDesc()
				.stream().map(PaymentResponseDTO::from).toList();
		return new ResponseStructure<>(200, "Payments fetched", list);
	}
}
