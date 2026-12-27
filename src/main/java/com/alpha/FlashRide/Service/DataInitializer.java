package com.alpha.FlashRide.Service;

import java.sql.Date;
import java.time.LocalDate;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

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

@Component
public class DataInitializer implements ApplicationRunner {

	private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

	@Value("${flashride.admin.mobile:}")
	private String adminMobileEnv;

	@Value("${flashride.admin.password:}")
	private String adminPasswordEnv;

	@Value("${flashride.seed-demo:false}")
	private boolean seedDemo;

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
	@Autowired
	private PasswordEncoder passwordEncoder;

	@Override
	@Transactional
	public void run(ApplicationArguments args) {
		bootstrapEnvAdmin();
		if (seedDemo && vehicleRepo.count() == 0) {
			seedDevelopmentData();
		}
	}

	private void bootstrapEnvAdmin() {
		if (adminMobileEnv == null || adminMobileEnv.isBlank()
				|| adminPasswordEnv == null || adminPasswordEnv.isBlank()) {
			return;
		}
		try {
			long mobile = Long.parseLong(adminMobileEnv.trim());
			if (!userrRepo.existsByMobno(mobile)) {
				Userr admin = new Userr(mobile, passwordEncoder.encode(adminPasswordEnv), "ADMIN");
				userrRepo.save(admin);
				log.info("Bootstrapped admin account from environment variable.");
			}
		} catch (NumberFormatException e) {
			log.warn("Invalid FLASHRIDE_ADMIN_MOBILE value; skipping admin bootstrap.");
		}
	}

	private void seedDevelopmentData() {
		log.info("Seeding Flash Ride development fleet and sample trips (dev profile only)...");

		// Demo Admin (dev profile only)
		ensureUser(9000000001L, "Admin@123", "ADMIN");

		// Demo Customers
		Customer priya = createCustomer(9876543210L, "Customer@123", "Priya Sharma", 27, "Female",
				"priya.sharma@flashride.dev", "Bengaluru");
		Customer rohan = createCustomer(9876543211L, "Customer@123", "Rohan Kulkarni", 31, "Male",
				"rohan.k@flashride.dev", "Hyderabad");
		Customer ananya = createCustomer(9876543212L, "Customer@123", "Ananya Iyer", 24, "Female",
				"ananya.iyer@flashride.dev", "Mumbai");

		// Demo Drivers + Vehicles across cities and categories
		Driver vikram = createDriverWithVehicle(9123456780L, "Driver@123", "Vikram Reddy", 34, "Male",
				"vikram.r@flashride.dev", 40201928374L, "vikramreddy@upi",
				"Flash Sedan Prime", "KA-01-FR-4821", "SEDAN", "Hyundai Ioniq 6 EV", 4, "Bengaluru", 18, 34);
		Driver arjun = createDriverWithVehicle(9123456781L, "Driver@123", "Arjun Nair", 29, "Male",
				"arjun.n@flashride.dev", 40201928375L, "arjunnair@upi",
				"Flash Mini Go", "KA-03-FR-1190", "MINI", "Tata Tiago EV", 4, "Bengaluru", 12, 30);
		Driver meera = createDriverWithVehicle(9123456782L, "Driver@123", "Meera Deshmukh", 32, "Female",
				"meera.d@flashride.dev", 40201928376L, "meerad@upi",
				"Flash XL Electric", "KA-05-FR-7720", "SUV", "Kia EV6 AWD", 6, "Bengaluru", 24, 32);
		Driver kiran = createDriverWithVehicle(9123456783L, "Driver@123", "Kiran Rao", 26, "Male",
				"kiran.rao@flashride.dev", 40201928377L, "kiranrao@upi",
				"Flash Moto Swift", "KA-04-FR-3309", "BIKE", "Ather 450X", 1, "Bengaluru", 8, 36);
		Driver siddharth = createDriverWithVehicle(9123456784L, "Driver@123", "Siddharth Verma", 35, "Male",
				"sid.v@flashride.dev", 40201928378L, "sidverma@upi",
				"Flash Sedan Prime", "TS-09-FR-5540", "SEDAN", "MG ZS EV", 4, "Hyderabad", 17, 33);
		Driver deepika = createDriverWithVehicle(9123456785L, "Driver@123", "Deepika Menon", 28, "Female",
				"deepika.m@flashride.dev", 40201928379L, "deepikam@upi",
				"Flash Mini Go", "TS-07-FR-8812", "MINI", "Citroen eC3", 4, "Hyderabad", 12, 29);
		Driver cabMumbai = createDriverWithVehicle(9123456786L, "Driver@123", "Sameer Joshi", 38, "Male",
				"sameer.j@flashride.dev", 40201928380L, "sameerj@upi",
				"Flash XL Electric", "MH-02-FR-6044", "SUV", "BYD Atto 3", 6, "Mumbai", 25, 28);
		createDriverWithVehicle(9123456787L, "Driver@123", "Neha Kapoor", 30, "Female",
				"neha.k@flashride.dev", 40201928381L, "nehak@upi",
				"Flash Sedan Prime", "DL-01-FR-9921", "SEDAN", "Hyundai Kona EV", 4, "Delhi", 18, 30);

		// Historical completed rides for real dashboard analytics
		LocalDate today = LocalDate.now();
		createCompletedBooking(priya, vikram.getVehicle(), "Indiranagar, Bengaluru", "MG Road, Bengaluru",
				12.9784, 77.6408, 12.9756, 77.6066, 6, 108, 14, "UPI", Date.valueOf(today.minusDays(5)));
		createCompletedBooking(priya, meera.getVehicle(), "Koramangala, Bengaluru", "Kempegowda International Airport, Bengaluru",
				12.9352, 77.6245, 13.1986, 77.7066, 39, 936, 52, "UPI", Date.valueOf(today.minusDays(3)));
		createCompletedBooking(priya, kiran.getVehicle(), "HSR Layout, Bengaluru", "Indiranagar, Bengaluru",
				12.9121, 77.6446, 12.9784, 77.6408, 9, 72, 18, "CASH", Date.valueOf(today.minusDays(1)));
		createCompletedBooking(rohan, siddharth.getVehicle(), "HITEC City, Hyderabad", "Banjara Hills, Hyderabad",
				17.4435, 78.3772, 17.4156, 78.4347, 11, 187, 24, "UPI", Date.valueOf(today.minusDays(4)));
		createCompletedBooking(rohan, deepika.getVehicle(), "Gachibowli, Hyderabad", "Rajiv Gandhi International Airport, Hyderabad",
				17.4401, 78.3489, 17.2403, 78.4294, 31, 372, 40, "CASH", Date.valueOf(today.minusDays(2)));
		createCompletedBooking(ananya, cabMumbai.getVehicle(), "Bandra Kurla Complex, Mumbai", "Chhatrapati Shivaji Airport, Mumbai",
				19.0653, 72.8687, 19.0896, 72.8656, 8, 200, 19, "UPI", Date.valueOf(today));

		// One historical customer-cancelled booking
		Booking cancelled = new Booking();
		cancelled.setCustomer(priya);
		cancelled.setVehicle(arjun.getVehicle());
		cancelled.setSourceLoc("Jayanagar, Bengaluru");
		cancelled.setDestinationLoc("Whitefield, Bengaluru");
		cancelled.setSourceLat(12.9250);
		cancelled.setSourceLon(77.5938);
		cancelled.setDestLat(12.9698);
		cancelled.setDestLon(77.7500);
		cancelled.setDistanceTravelled(21);
		cancelled.setFare(252);
		cancelled.setEstimatedTime(42);
		cancelled.setBookingDate(Date.valueOf(today.minusDays(2)));
		cancelled.setBookingStatus("CANCELLED_BY_CUSTOMER");
		cancelled.setPaymentStatus("NOT_PAID");
		cancelled.setPenaltyAmount(0);
		bookingRepo.save(cancelled);

		log.info("Development seed completed: {} drivers, {} vehicles, {} customers, {} bookings",
				driverRepo.count(), vehicleRepo.count(), customerRepo.count(), bookingRepo.count());
	}

	private Userr ensureUser(long mobile, String rawPassword, String role) {
		return userrRepo.findByMobno(mobile).orElseGet(() -> {
			Userr u = new Userr(mobile, passwordEncoder.encode(rawPassword), role);
			return userrRepo.save(u);
		});
	}

	private Customer createCustomer(long mobile, String password, String name, int age, String gender,
			String email, String city) {
		Userr u = ensureUser(mobile, password, "CUSTOMER");
		Customer c = new Customer();
		c.setName(name);
		c.setAge(age);
		c.setGender(gender);
		c.setMobileNo(mobile);
		c.setEmailId(email);
		c.setCurrentLoc(city);
		c.setBookingflag(false);
		c.setPenaltyCount(0);
		c.setUserr(u);
		return customerRepo.save(c);
	}

	private Driver createDriverWithVehicle(long mobile, String password, String name, int age, String gender,
			String email, long license, String upi, String vName, String vNo, String vType, String model,
			int capacity, String city, int pricePerKm, double avgSpeed) {
		Userr u = ensureUser(mobile, password, "DRIVER");
		Driver d = new Driver();
		d.setName(name);
		d.setAge(age);
		d.setGender(gender);
		d.setMobileno(mobile);
		d.setMailid(email);
		d.setLicenseNo(license);
		d.setUpiid(upi);
		d.setStatus("AVAILABLE");
		d.setUserr(u);

		Vehicle v = new Vehicle();
		v.setName(vName);
		v.setVehicleNo(vNo);
		v.setType(vType);
		v.setModel(model);
		v.setCapacity(capacity);
		v.setCurrentCity(city);
		v.setAvailableStatus("AVAILABLE");
		v.setPricePerKM(pricePerKm);
		v.setAvgSpeed(avgSpeed);
		v.setDriver(d);
		d.setVehicle(v);

		return driverRepo.save(d);
	}

	private void createCompletedBooking(Customer c, Vehicle v, String src, String dst,
			double slat, double slon, double dlat, double dlon,
			int km, int fare, int estMin, String payType, Date date) {
		Booking b = new Booking();
		b.setCustomer(c);
		b.setVehicle(v);
		b.setSourceLoc(src);
		b.setDestinationLoc(dst);
		b.setSourceLat(slat);
		b.setSourceLon(slon);
		b.setDestLat(dlat);
		b.setDestLon(dlon);
		b.setDistanceTravelled(km);
		b.setFare(fare);
		b.setEstimatedTime(estMin);
		b.setBookingDate(date);
		b.setBookingStatus("COMPLETED");
		b.setPaymentStatus("PAID");
		b.setPaymentType(payType);
		b.setPenaltyAmount(0);
		bookingRepo.save(b);

		Payment p = new Payment();
		p.setBooking(b);
		p.setCustomer(c);
		p.setVehicle(v);
		p.setAmount(fare);
		p.setPenaltyAmount(0);
		p.setPaymenttype(payType);
		p.setPaymentStatus("PAID");
		p.setPaymentDate(date);
		paymentRepo.save(p);
	}
}
