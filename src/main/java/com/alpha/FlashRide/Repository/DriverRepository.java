package com.alpha.FlashRide.Repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.alpha.FlashRide.entity.Driver;

@Repository
public interface DriverRepository extends JpaRepository<Driver, Integer> {

	Optional<Driver> findByMobileno(long mobileno);

	void deleteByMobileno(long mobileno);

	boolean existsByMobileno(long mobileno);
}