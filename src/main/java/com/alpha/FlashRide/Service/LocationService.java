package com.alpha.FlashRide.Service;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.alpha.FlashRide.exception.CoordinatesNotFoundException;
import com.alpha.FlashRide.exception.InvalidLocationException;

@Service
public class LocationService {

	private static final Logger log = LoggerFactory.getLogger(LocationService.class);

	public record GeoPoint(String displayName, String city, double lat, double lon, boolean estimated) {
	}

	public record DistanceResult(double distanceKm, double durationMinutes, boolean estimated) {
	}

	/**
	 * Built-in coordinate directory for common Indian cities and neighborhoods.
	 * Used only when external geocoding API keys are unset or unreachable.
	 */
	private static final List<GeoPoint> KNOWN_LOCATIONS = List.of(
			// Bengaluru
			new GeoPoint("Indiranagar, Bengaluru", "Bengaluru", 12.9784, 77.6408, true),
			new GeoPoint("Koramangala, Bengaluru", "Bengaluru", 12.9352, 77.6245, true),
			new GeoPoint("MG Road, Bengaluru", "Bengaluru", 12.9756, 77.6066, true),
			new GeoPoint("Whitefield, Bengaluru", "Bengaluru", 12.9698, 77.7500, true),
			new GeoPoint("Electronic City, Bengaluru", "Bengaluru", 12.8399, 77.6770, true),
			new GeoPoint("Kempegowda International Airport, Bengaluru", "Bengaluru", 13.1986, 77.7066, true),
			new GeoPoint("HSR Layout, Bengaluru", "Bengaluru", 12.9121, 77.6446, true),
			new GeoPoint("Jayanagar, Bengaluru", "Bengaluru", 12.9250, 77.5938, true),
			new GeoPoint("Bengaluru, Karnataka", "Bengaluru", 12.9716, 77.5946, true),
			// Hyderabad
			new GeoPoint("HITEC City, Hyderabad", "Hyderabad", 17.4435, 78.3772, true),
			new GeoPoint("Gachibowli, Hyderabad", "Hyderabad", 17.4401, 78.3489, true),
			new GeoPoint("Banjara Hills, Hyderabad", "Hyderabad", 17.4156, 78.4347, true),
			new GeoPoint("Jubilee Hills, Hyderabad", "Hyderabad", 17.4326, 78.4071, true),
			new GeoPoint("Secunderabad Railway Station, Hyderabad", "Hyderabad", 17.4344, 78.5013, true),
			new GeoPoint("Rajiv Gandhi International Airport, Hyderabad", "Hyderabad", 17.2403, 78.4294, true),
			new GeoPoint("Charminar, Hyderabad", "Hyderabad", 17.3616, 78.4747, true),
			new GeoPoint("Ameerpet, Hyderabad", "Hyderabad", 17.4375, 78.4483, true),
			new GeoPoint("Madhapur, Hyderabad", "Hyderabad", 17.4483, 78.3915, true),
			new GeoPoint("Hyderabad, Telangana", "Hyderabad", 17.3850, 78.4867, true),
			// Mumbai
			new GeoPoint("Bandra Kurla Complex, Mumbai", "Mumbai", 19.0653, 72.8687, true),
			new GeoPoint("Andheri West, Mumbai", "Mumbai", 19.1363, 72.8277, true),
			new GeoPoint("Colaba, Mumbai", "Mumbai", 18.9067, 72.8147, true),
			new GeoPoint("Chhatrapati Shivaji Airport, Mumbai", "Mumbai", 19.0896, 72.8656, true),
			new GeoPoint("Powai, Mumbai", "Mumbai", 19.1176, 72.9060, true),
			new GeoPoint("Mumbai, Maharashtra", "Mumbai", 19.0760, 72.8777, true),
			// Delhi NCR
			new GeoPoint("Connaught Place, New Delhi", "Delhi", 28.6315, 77.2167, true),
			new GeoPoint("Indira Gandhi International Airport, Delhi", "Delhi", 28.5562, 77.1000, true),
			new GeoPoint("Cyber City, Gurugram", "Delhi", 28.4950, 77.0895, true),
			new GeoPoint("Hauz Khas, New Delhi", "Delhi", 28.5494, 77.2001, true),
			new GeoPoint("Delhi, India", "Delhi", 28.6139, 77.2090, true),
			// Chennai & Pune
			new GeoPoint("T. Nagar, Chennai", "Chennai", 13.0418, 80.2341, true),
			new GeoPoint("Chennai Airport, Chennai", "Chennai", 12.9941, 80.1709, true),
			new GeoPoint("Hinjewadi, Pune", "Pune", 18.5913, 73.7389, true),
			new GeoPoint("Koregaon Park, Pune", "Pune", 18.5362, 73.8940, true));

	@Autowired
	private RestTemplate restTemplate;

	@Value("${locationiq.api.key:}")
	private String apiKey;

	@Value("${distancematrix.api.key:}")
	private String distanceMatrixApiKey;

	public boolean isLocationIqConfigured() {
		return apiKey != null && !apiKey.isBlank() && !apiKey.startsWith("<");
	}

	public boolean isDistanceMatrixConfigured() {
		return distanceMatrixApiKey != null && !distanceMatrixApiKey.isBlank() && !distanceMatrixApiKey.startsWith("<");
	}

	@SuppressWarnings("unchecked")
	public String getCityFromCoordinates(String lat, String lon) {
		if (lat == null || lon == null || lat.isBlank() || lon.isBlank()) {
			return "Bengaluru";
		}

		if (isLocationIqConfigured()) {
			try {
				String url = "https://us1.locationiq.com/v1/reverse?key=" + apiKey + "&lat="
						+ URLEncoder.encode(lat.trim(), StandardCharsets.UTF_8) + "&lon="
						+ URLEncoder.encode(lon.trim(), StandardCharsets.UTF_8) + "&format=json";
				Map<String, Object> response = restTemplate.getForObject(url, Map.class);
				if (response != null && response.get("address") instanceof Map<?, ?> address) {
					for (String key : List.of("city", "town", "village", "state_district", "county")) {
						Object val = address.get(key);
						if (val != null && !val.toString().isBlank()) {
							return val.toString();
						}
					}
				}
			} catch (Exception e) {
				log.warn("LocationIQ reverse geocoding failed, using nearest known city: {}", e.getMessage());
			}
		}

		try {
			double dLat = Double.parseDouble(lat.trim());
			double dLon = Double.parseDouble(lon.trim());
			GeoPoint nearest = KNOWN_LOCATIONS.get(0);
			double bestDist = Double.MAX_VALUE;
			for (GeoPoint p : KNOWN_LOCATIONS) {
				double d = haversineKm(dLat, dLon, p.lat(), p.lon());
				if (d < bestDist) {
					bestDist = d;
					nearest = p;
				}
			}
			return bestDist <= 120 ? nearest.city() : "Bengaluru";
		} catch (NumberFormatException e) {
			return "Bengaluru";
		}
	}

	@SuppressWarnings("unchecked")
	public List<Map<String, Object>> searchLocations(String query) {
		String normalized = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
		List<Map<String, Object>> results = new ArrayList<>();

		if (normalized.length() >= 2 && isLocationIqConfigured()) {
			try {
				String url = "https://us1.locationiq.com/v1/search.php?key=" + apiKey
						+ "&format=json&limit=6&q=" + URLEncoder.encode(query.trim(), StandardCharsets.UTF_8);
				List<Map<String, Object>> apiResults = restTemplate.getForObject(url, List.class);
				if (apiResults != null && !apiResults.isEmpty()) {
					for (Map<String, Object> item : apiResults) {
						Map<String, Object> entry = new LinkedHashMap<>();
						String display = String.valueOf(item.getOrDefault("display_name", query));
						entry.put("displayName", display);
						entry.put("city", extractCityFromDisplayName(display));
						entry.put("lat", parseDoubleSafe(item.get("lat"), 0.0));
						entry.put("lon", parseDoubleSafe(item.get("lon"), 0.0));
						entry.put("estimated", false);
						results.add(entry);
					}
					return results;
				}
			} catch (Exception e) {
				log.warn("LocationIQ search unavailable, falling back to directory: {}", e.getMessage());
			}
		}

		for (GeoPoint p : KNOWN_LOCATIONS) {
			if (normalized.isEmpty() || p.displayName().toLowerCase(Locale.ROOT).contains(normalized)
					|| p.city().toLowerCase(Locale.ROOT).contains(normalized)) {
				Map<String, Object> entry = new LinkedHashMap<>();
				entry.put("displayName", p.displayName());
				entry.put("city", p.city());
				entry.put("lat", p.lat());
				entry.put("lon", p.lon());
				entry.put("estimated", true);
				results.add(entry);
				if (results.size() >= 8) {
					break;
				}
			}
		}
		return results;
	}

	@SuppressWarnings("unchecked")
	public GeoPoint getCoordinatesSafe(String place) {
		if (place == null || place.isBlank()) {
			throw new InvalidLocationException("Location name cannot be blank");
		}
		String trimmed = place.trim();

		// Exact/partial match against known directory when API key absent or as fast fallback
		GeoPoint directoryMatch = findInDirectory(trimmed);

		if (isLocationIqConfigured()) {
			try {
				String url = "https://us1.locationiq.com/v1/search.php?key=" + apiKey + "&format=json&limit=1&q="
						+ URLEncoder.encode(trimmed, StandardCharsets.UTF_8);
				List<Map<String, Object>> res = restTemplate.getForObject(url, List.class);
				if (res != null && !res.isEmpty()) {
					Map<String, Object> loc = res.get(0);
					double lat = parseDoubleSafe(loc.get("lat"), Double.NaN);
					double lon = parseDoubleSafe(loc.get("lon"), Double.NaN);
					if (!Double.isNaN(lat) && !Double.isNaN(lon)) {
						String display = String.valueOf(loc.getOrDefault("display_name", trimmed));
						return new GeoPoint(display, extractCityFromDisplayName(display), lat, lon, false);
					}
				}
			} catch (Exception e) {
				log.warn("LocationIQ lookup failed for '{}': {}", trimmed, e.getMessage());
			}
		}

		if (directoryMatch != null) {
			return directoryMatch;
		}

		throw new CoordinatesNotFoundException(
				"Could not resolve coordinates for '" + trimmed + "'. Pick a suggested location or configure LOCATIONIQ_API_KEY.");
	}

	@SuppressWarnings("unchecked")
	public DistanceResult getDistanceSafe(double slat, double slon, double dlat, double dlon) {
		if (isDistanceMatrixConfigured()) {
			try {
				String url = "https://api-v2.distancematrix.ai/maps/api/distancematrix/json" + "?origins=" + slat + ","
						+ slon + "&destinations=" + dlat + "," + dlon + "&key=" + distanceMatrixApiKey;
				Map<String, Object> response = restTemplate.getForObject(url, Map.class);
				if (response != null && response.get("rows") instanceof List<?> rows && !rows.isEmpty()
						&& rows.get(0) instanceof Map<?, ?> row0
						&& row0.get("elements") instanceof List<?> elements && !elements.isEmpty()
						&& elements.get(0) instanceof Map<?, ?> elem0
						&& elem0.get("distance") instanceof Map<?, ?> dist
						&& elem0.get("duration") instanceof Map<?, ?> dur) {
					double distanceMeters = Double.parseDouble(dist.get("value").toString());
					double durationSeconds = Double.parseDouble(dur.get("value").toString());
					double km = Math.max(0.5, Math.round((distanceMeters / 1000.0) * 100.0) / 100.0);
					double mins = Math.max(2.0, Math.round((durationSeconds / 60.0) * 10.0) / 10.0);
					return new DistanceResult(km, mins, false);
				}
			} catch (Exception e) {
				log.warn("DistanceMatrix API unavailable, using Haversine road-factor estimate: {}", e.getMessage());
			}
		}

		double straightKm = haversineKm(slat, slon, dlat, dlon);
		double estimatedRoadKm = Math.max(1.2, Math.round((straightKm * 1.28) * 100.0) / 100.0);
		double estimatedMinutes = Math.max(4.0, Math.round((estimatedRoadKm / 28.0) * 60.0));
		return new DistanceResult(estimatedRoadKm, estimatedMinutes, true);
	}

	public String extractCityMatch(String text) {
		if (text == null || text.isBlank()) {
			return "Bengaluru";
		}
		GeoPoint match = findInDirectory(text);
		if (match != null) {
			return match.city();
		}
		return extractCityFromDisplayName(text);
	}

	public double haversineKm(double lat1, double lon1, double lat2, double lon2) {
		final double R = 6371.0;
		double dLat = Math.toRadians(lat2 - lat1);
		double dLon = Math.toRadians(lon2 - lon1);
		double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
				+ Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
						* Math.sin(dLon / 2) * Math.sin(dLon / 2);
		double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
		return R * c;
	}

	private GeoPoint findInDirectory(String query) {
		String q = query.trim().toLowerCase(Locale.ROOT);
		for (GeoPoint p : KNOWN_LOCATIONS) {
			if (p.displayName().toLowerCase(Locale.ROOT).equals(q)) {
				return p;
			}
		}
		for (GeoPoint p : KNOWN_LOCATIONS) {
			if (p.displayName().toLowerCase(Locale.ROOT).contains(q)
					|| q.contains(p.displayName().toLowerCase(Locale.ROOT))) {
				return p;
			}
		}
		for (GeoPoint p : KNOWN_LOCATIONS) {
			String neighborhood = p.displayName().split(",")[0].trim().toLowerCase(Locale.ROOT);
			if (q.contains(neighborhood) || neighborhood.contains(q)) {
				return p;
			}
		}
		for (GeoPoint p : KNOWN_LOCATIONS) {
			if (q.contains(p.city().toLowerCase(Locale.ROOT))) {
				return p;
			}
		}
		return null;
	}

	private String extractCityFromDisplayName(String displayName) {
		if (displayName == null || displayName.isBlank()) {
			return "Bengaluru";
		}
		String[] parts = displayName.split(",");
		if (parts.length >= 2) {
			return parts[1].trim();
		}
		return parts[0].trim();
	}

	private double parseDoubleSafe(Object value, double fallback) {
		if (value == null) {
			return fallback;
		}
		try {
			return Double.parseDouble(value.toString());
		} catch (NumberFormatException e) {
			return fallback;
		}
	}
}
