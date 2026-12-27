package com.alpha.FlashRide.controller;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.alpha.FlashRide.ResponseStructure;
import com.alpha.FlashRide.Repository.VehicleRepository;
import com.alpha.FlashRide.entity.Vehicle;

@RestController
@RequestMapping("/vehicles")
public class VehicleController {

	@Autowired
	private VehicleRepository vehicleRepository;

	@GetMapping("/categories")
	@Transactional(readOnly = true)
	public ResponseEntity<ResponseStructure<List<Map<String, Object>>>> getRideCategories() {
		List<Vehicle> vehicles = vehicleRepository.findAll();
		Map<String, List<Vehicle>> grouped = new LinkedHashMap<>();
		for (Vehicle v : vehicles) {
			String type = v.getType() == null ? "SEDAN" : v.getType().trim().toUpperCase();
			grouped.computeIfAbsent(type, k -> new ArrayList<>()).add(v);
		}

		List<Map<String, Object>> categories = new ArrayList<>();
		for (Map.Entry<String, List<Vehicle>> entry : grouped.entrySet()) {
			List<Vehicle> group = entry.getValue();
			int minPrice = group.stream().mapToInt(Vehicle::getPricePerKM).min().orElse(12);
			int maxCap = group.stream().mapToInt(Vehicle::getCapacity).max().orElse(4);
			long available = group.stream()
					.filter(v -> "AVAILABLE".equalsIgnoreCase(v.getAvailableStatus())).count();
			List<String> cities = group.stream()
					.map(Vehicle::getCurrentCity)
					.filter(c -> c != null && !c.isBlank())
					.distinct()
					.toList();

			Map<String, Object> cat = new LinkedHashMap<>();
			cat.put("type", entry.getKey());
			cat.put("label", labelForType(entry.getKey()));
			cat.put("description", descForType(entry.getKey()));
			cat.put("startingPricePerKm", minPrice);
			cat.put("maxCapacity", maxCap);
			cat.put("totalVehicles", group.size());
			cat.put("availableCount", available);
			cat.put("cities", cities);
			categories.add(cat);
		}

		return ResponseEntity.ok(new ResponseStructure<>(200, "Ride categories fetched", categories));
	}

	@GetMapping("/public")
	@Transactional(readOnly = true)
	public ResponseEntity<ResponseStructure<List<Map<String, Object>>>> getPublicFleet(
			@RequestParam(required = false) String city) {
		List<Vehicle> vehicles = (city != null && !city.isBlank())
				? vehicleRepository.findVehiclesByCity(city, "AVAILABLE")
				: vehicleRepository.findByAvailableStatusIgnoreCase("AVAILABLE");

		List<Map<String, Object>> safeList = vehicles.stream().map(v -> {
			Map<String, Object> m = new LinkedHashMap<>();
			m.put("id", v.getId());
			m.put("name", v.getName());
			m.put("type", v.getType());
			m.put("model", v.getModel());
			m.put("capacity", v.getCapacity());
			m.put("currentCity", v.getCurrentCity());
			m.put("pricePerKM", v.getPricePerKM());
			m.put("availableStatus", v.getAvailableStatus());
			return m;
		}).toList();

		return ResponseEntity.ok(new ResponseStructure<>(200, "Available fleet fetched", safeList));
	}

	private String labelForType(String type) {
		return switch (type) {
			case "BIKE" -> "Flash Moto";
			case "AUTO" -> "Flash Auto";
			case "MINI" -> "Flash Mini";
			case "SUV" -> "Flash XL";
			default -> "Flash Sedan";
		};
	}

	private String descForType(String type) {
		return switch (type) {
			case "BIKE" -> "Electric two-wheelers built to beat city rush hour.";
			case "AUTO" -> "Quick neighborhood hops with transparent metered pricing.";
			case "MINI" -> "Agile compact EVs ideal for daily urban commutes.";
			case "SUV" -> "Spacious 6-seat electric crossovers for groups and airport runs.";
			default -> "Quiet, executive-grade sedans for comfortable cross-city travel.";
		};
	}
}
