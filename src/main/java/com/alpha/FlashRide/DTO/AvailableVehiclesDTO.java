package com.alpha.FlashRide.DTO;

import java.util.List;

import com.alpha.FlashRide.entity.Customer;

public class AvailableVehiclesDTO {

	private Customer c;
	private double distance;
	private int durationMinutes;
	private String sourceLocation;
	private String destination;
	private Double sourceLat;
	private Double sourceLon;
	private Double destLat;
	private Double destLon;
	private boolean estimatedDistance;
	private List<VehicleDetailsDTO> availableVehicles;

	public Customer getC() {
		return c;
	}

	public void setC(Customer c) {
		this.c = c;
	}

	public double getDistance() {
		return distance;
	}

	public void setDistance(double d) {
		this.distance = d;
	}

	public int getDurationMinutes() {
		return durationMinutes;
	}

	public void setDurationMinutes(int durationMinutes) {
		this.durationMinutes = durationMinutes;
	}

	public String getSourceLocation() {
		return sourceLocation;
	}

	public void setSourceLocation(String sourceLocation) {
		this.sourceLocation = sourceLocation;
	}

	public String getDestination() {
		return destination;
	}

	public void setDestination(String destination) {
		this.destination = destination;
	}

	public Double getSourceLat() {
		return sourceLat;
	}

	public void setSourceLat(Double sourceLat) {
		this.sourceLat = sourceLat;
	}

	public Double getSourceLon() {
		return sourceLon;
	}

	public void setSourceLon(Double sourceLon) {
		this.sourceLon = sourceLon;
	}

	public Double getDestLat() {
		return destLat;
	}

	public void setDestLat(Double destLat) {
		this.destLat = destLat;
	}

	public Double getDestLon() {
		return destLon;
	}

	public void setDestLon(Double destLon) {
		this.destLon = destLon;
	}

	public boolean isEstimatedDistance() {
		return estimatedDistance;
	}

	public void setEstimatedDistance(boolean estimatedDistance) {
		this.estimatedDistance = estimatedDistance;
	}

	public List<VehicleDetailsDTO> getAvailableVehicles() {
		return availableVehicles;
	}

	public void setAvailableVehicles(List<VehicleDetailsDTO> availableVehicles) {
		this.availableVehicles = availableVehicles;
	}

	public AvailableVehiclesDTO(Customer c, int distance, String sourceLocation, String destination,
			List<VehicleDetailsDTO> availableVehicles) {
		super();
		this.c = c;
		this.distance = distance;
		this.sourceLocation = sourceLocation;
		this.destination = destination;
		this.availableVehicles = availableVehicles;
	}

	public AvailableVehiclesDTO() {
		super();
	}
}
