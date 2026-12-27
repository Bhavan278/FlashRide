package com.alpha.FlashRide.controller;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.alpha.FlashRide.ResponseStructure;
import com.alpha.FlashRide.Service.LocationService;

@RestController
public class LocationController {

	@Autowired
	private LocationService locationService;

	@GetMapping("/locations/search")
	public ResponseEntity<ResponseStructure<List<Map<String, Object>>>> searchLocations(
			@RequestParam(defaultValue = "") String q) {
		List<Map<String, Object>> results = locationService.searchLocations(q);
		return ResponseEntity.ok(new ResponseStructure<>(200, "Locations fetched", results));
	}

	@GetMapping("/health")
	public ResponseEntity<ResponseStructure<Map<String, Object>>> health() {
		Map<String, Object> status = new LinkedHashMap<>();
		status.put("status", "UP");
		status.put("service", "FlashRide API");
		status.put("geocodingConfigured", locationService.isLocationIqConfigured());
		status.put("distanceMatrixConfigured", locationService.isDistanceMatrixConfigured());
		return ResponseEntity.ok(new ResponseStructure<>(200, "FlashRide API is healthy", status));
	}
}
