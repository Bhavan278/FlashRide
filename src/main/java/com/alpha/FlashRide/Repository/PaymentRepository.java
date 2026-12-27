package com.alpha.FlashRide.Repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.alpha.FlashRide.entity.Payment;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Integer> {

	List<Payment> findByCustomerMobileNoOrderByIdDesc(long mobileNo);

	@Query("""
			SELECT p FROM Payment p
			JOIN p.vehicle v
			JOIN v.driver d
			WHERE d.mobileno = :mobileNo
			ORDER BY p.id DESC
			""")
	List<Payment> findByDriverMobileNoOrderByIdDesc(@Param("mobileNo") long mobileNo);

	Optional<Payment> findByBookingId(int bookingId);

	List<Payment> findAllByOrderByIdDesc();
}
