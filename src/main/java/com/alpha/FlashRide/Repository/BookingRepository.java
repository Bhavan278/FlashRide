package com.alpha.FlashRide.Repository;

import java.sql.Date;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.alpha.FlashRide.entity.Booking;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Integer> {

	List<Booking> findByCustomerMobileNoOrderByIdDesc(Long mobileNo);

	List<Booking> findByCustomerMobileNo(Long mobileNo);

	@Query("""
			SELECT b FROM Booking b
			WHERE b.customer.mobileNo = :mobileNo
			AND UPPER(b.bookingStatus) IN ('BOOKED', 'ACCEPTED', 'IN_PROGRESS', 'PENDING')
			ORDER BY b.id DESC
			""")
	List<Booking> findActiveBookingsByCustomerMobile(@Param("mobileNo") Long mobileNo);

	@Query("""
			SELECT b FROM Booking b
			JOIN b.vehicle v
			JOIN v.driver d
			WHERE d.id = :driverId
			ORDER BY b.id DESC
			""")
	List<Booking> findByDriverIdOrderByIdDesc(@Param("driverId") int driverId);

	@Query("""
			SELECT b FROM Booking b
			JOIN b.vehicle v
			JOIN v.driver d
			WHERE d.id = :driverId
			AND b.bookingDate = :bookingDate
			""")
	List<Booking> findByDriverIdAndBookingDate(
			@Param("driverId") int driverId,
			@Param("bookingDate") Date bookingDate);

	@Query("""
			SELECT b FROM Booking b
			JOIN b.vehicle v
			JOIN v.driver d
			WHERE d.id = :driverId
			AND UPPER(b.bookingStatus) IN ('BOOKED', 'ACCEPTED', 'IN_PROGRESS', 'PENDING')
			""")
	List<Booking> findActiveBookingsByDriverId(@Param("driverId") int driverId);

	List<Booking> findAllByOrderByIdDesc();
}
