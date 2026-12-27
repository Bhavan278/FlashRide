package com.alpha.FlashRide.entity;

import java.sql.Date;
import java.time.Instant;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;

@Entity
public class Booking {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private int id;

	@ManyToOne
	@JoinColumn(name = "customer_id")
	private Customer customer;

	@ManyToOne
	@JsonIgnore
	@JoinColumn(name = "vehicle_id")
	private Vehicle vehicle;

	private String sourceLoc;
	private String destinationLoc;
	private int distanceTravelled;
	private int fare;
	private int estimatedTime;

	@Column(updatable = false)
	private Date bookingDate;

	@Column(name = "created_at", updatable = false)
	private Instant createdAt;

	private String bookingStatus = "BOOKED";
	private String paymentStatus = "NOT_PAID";

	@Column(name = "payment_type")
	private String paymentType;

	@Column(name = "penalty_amount")
	private Integer penaltyAmount = 0;

	@Column(name = "source_lat")
	private Double sourceLat;

	@Column(name = "source_lon")
	private Double sourceLon;

	@Column(name = "dest_lat")
	private Double destLat;

	@Column(name = "dest_lon")
	private Double destLon;

	@PrePersist
	protected void onCreate() {
		if (this.bookingDate == null) {
			this.bookingDate = new Date(System.currentTimeMillis());
		}
		if (this.createdAt == null) {
			this.createdAt = Instant.now();
		}
		if (this.penaltyAmount == null) {
			this.penaltyAmount = 0;
		}
	}

	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}

	public Customer getCustomer() {
		return customer;
	}

	public void setCustomer(Customer customer) {
		this.customer = customer;
	}

	public Vehicle getVehicle() {
		return vehicle;
	}

	public void setVehicle(Vehicle vehicle) {
		this.vehicle = vehicle;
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

	public int getDistanceTravelled() {
		return distanceTravelled;
	}

	public void setDistanceTravelled(int distanceTravelled) {
		this.distanceTravelled = distanceTravelled;
	}

	public int getFare() {
		return fare;
	}

	public void setFare(int fare) {
		this.fare = fare;
	}

	public int getEstimatedTime() {
		return estimatedTime;
	}

	public void setEstimatedTime(int estimatedTime) {
		this.estimatedTime = estimatedTime;
	}

	public Date getBookingDate() {
		return bookingDate;
	}

	public void setBookingDate(Date bookingDate) {
		this.bookingDate = bookingDate;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(Instant createdAt) {
		this.createdAt = createdAt;
	}

	public String getBookingStatus() {
		return bookingStatus;
	}

	public void setBookingStatus(String bookingStatus) {
		this.bookingStatus = bookingStatus;
	}

	public String getPaymentStatus() {
		return paymentStatus;
	}

	public void setPaymentStatus(String paymentStatus) {
		this.paymentStatus = paymentStatus;
	}

	public String getPaymentType() {
		return paymentType;
	}

	public void setPaymentType(String paymentType) {
		this.paymentType = paymentType;
	}

	public Integer getPenaltyAmount() {
		return penaltyAmount == null ? 0 : penaltyAmount;
	}

	public void setPenaltyAmount(Integer penaltyAmount) {
		this.penaltyAmount = penaltyAmount;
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

	public Booking(Customer customer, Vehicle vehicle, Driver driver, String sourceLoc, String destinationLoc,
			int distanceTravelled, int fare, int estimatedTime, Date bookingDate, String bookingStatus,
			String paymentStatus) {
		super();
		this.customer = customer;
		this.vehicle = vehicle;
		this.sourceLoc = sourceLoc;
		this.destinationLoc = destinationLoc;
		this.distanceTravelled = distanceTravelled;
		this.fare = fare;
		this.estimatedTime = estimatedTime;
		this.bookingDate = bookingDate;
		this.bookingStatus = bookingStatus;
		this.paymentStatus = paymentStatus;
	}

	public Booking() {
		super();
	}

	@Override
	public String toString() {
		return "Booking [id=" + id + ", sourceLoc=" + sourceLoc + ", destinationLoc=" + destinationLoc
				+ ", distanceTravelled=" + distanceTravelled + ", fare=" + fare + ", estimatedTime=" + estimatedTime
				+ ", bookingDate=" + bookingDate + ", bookingStatus=" + bookingStatus + ", paymentStatus="
				+ paymentStatus + "]";
	}
}
