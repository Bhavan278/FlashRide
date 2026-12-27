package com.alpha.FlashRide.Repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.alpha.FlashRide.entity.Vehicle;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;

@Repository
public interface VehicleRepository extends JpaRepository<Vehicle, Integer> {

	@Query("""
			SELECT v FROM Vehicle v
			LEFT JOIN v.driver d
			WHERE LOWER(TRIM(v.currentCity)) LIKE LOWER(CONCAT('%', TRIM(:city), '%'))
			AND LOWER(TRIM(v.availableStatus)) = LOWER(TRIM(:status))
			AND (d IS NULL OR UPPER(COALESCE(d.status, 'AVAILABLE')) NOT IN ('BLOCKED', 'OFFLINE'))
			""")
	List<Vehicle> findVehiclesByCity(@Param("city") String city, @Param("status") String status);

	@Query("""
			SELECT v FROM Vehicle v
			LEFT JOIN v.driver d
			WHERE LOWER(TRIM(v.availableStatus)) = LOWER(TRIM(:status))
			AND (d IS NULL OR UPPER(COALESCE(d.status, 'AVAILABLE')) NOT IN ('BLOCKED', 'OFFLINE'))
			""")
	List<Vehicle> findByAvailableStatusIgnoreCase(@Param("status") String status);

	List<Vehicle> findByAvailableStatus(String status);

	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("SELECT v FROM Vehicle v WHERE v.id = :id")
	Optional<Vehicle> findByIdForUpdate(@Param("id") int id);
}
