package com.alpha.FlashRide.DTO;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public class BookingDTO {

	@Min(value = 1, message = "Please select a valid vehicle")
	private int vehicleid;

	@NotBlank(message = "Pickup location is required")
	private String sourceLoc;

	@NotBlank(message = "Destination location is required")
	private String destinationLoc;

	private Integer distanceTravelled;
	private Integer fare;
	private Integer estimatedTime;
	private Double sourceLat;
	private Double sourceLon;
	private Double destLat;
	private Double destLon;

	public int getVehicleid() {
		return vehicleid;
	}

	public void setVehicleid(int vehicleid) {
		this.vehicleid = vehicleid;
	}

	public String getSourceLoc() {
		return sourceLoc;
	}

	public void setSourceLoc(String sourceLoc) {
		this.sourceLoc = sourceLoc;
	}

	public String getDestinationLoc() {
		return destinationLoc;
	}

	public void setDestinationLoc(String destinationLoc) {
		this.destinationLoc = destinationLoc;
	}

	public Integer getDistanceTravelled() {
		return distanceTravelled;
	}

	public void setDistanceTravelled(Integer distanceTravelled) {
		this.distanceTravelled = distanceTravelled;
	}

	public Integer getFare() {
		return fare;
	}

	public void setFare(Integer fare) {
		this.fare = fare;
	}

	public Integer getEstimatedTime() {
		return estimatedTime;
	}

	public void setEstimatedTime(Integer estimatedTime) {
		this.estimatedTime = estimatedTime;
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

	public BookingDTO(int vehicleid, String sourceLoc, String destinationLoc, Integer distanceTravelled, Integer fare,
			Integer estimatedTime) {
		this.vehicleid = vehicleid;
		this.sourceLoc = sourceLoc;
		this.destinationLoc = destinationLoc;
		this.distanceTravelled = distanceTravelled;
		this.fare = fare;
		this.estimatedTime = estimatedTime;
	}

	public BookingDTO() {
		super();
	}
}