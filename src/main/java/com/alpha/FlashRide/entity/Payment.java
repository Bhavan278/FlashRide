package com.alpha.FlashRide.entity;

import java.sql.Date;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;

@Entity
public class Payment {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private int id;

	@ManyToOne
	@JoinColumn(name = "customer_id")
	private Customer customer;

	@ManyToOne
	@JoinColumn(name = "vehicle_id")
	private Vehicle vehicle;

	@ManyToOne
	@JoinColumn(name = "booking_id")
	private Booking booking;

	private int amount;

	private String paymenttype;

	@Column(name = "penalty_amount")
	private Integer penaltyAmount = 0;

	@Column(name = "payment_status")
	private String paymentStatus = "PAID";

	@Column(name = "payment_date", updatable = false)
	private Date paymentDate;

	@PrePersist
	protected void onCreate() {
		if (this.paymentDate == null) {
			this.paymentDate = new Date(System.currentTimeMillis());
		}
		if (this.penaltyAmount == null) {
			this.penaltyAmount = 0;
		}
		if (this.paymentStatus == null) {
			this.paymentStatus = "PAID";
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

	public Booking getBooking() {
		return booking;
	}

	public void setBooking(Booking booking) {
		this.booking = booking;
	}

	public int getAmount() {
		return amount;
	}

	public void setAmount(int amount) {
		this.amount = amount;
	}

	public String getPaymenttype() {
		return paymenttype;
	}

	public void setPaymenttype(String paymenttype) {
		this.paymenttype = paymenttype;
	}

	public Integer getPenaltyAmount() {
		return penaltyAmount == null ? 0 : penaltyAmount;
	}

	public void setPenaltyAmount(Integer penaltyAmount) {
		this.penaltyAmount = penaltyAmount;
	}

	public String getPaymentStatus() {
		return paymentStatus;
	}

	public void setPaymentStatus(String paymentStatus) {
		this.paymentStatus = paymentStatus;
	}

	public Date getPaymentDate() {
		return paymentDate;
	}

	public void setPaymentDate(Date paymentDate) {
		this.paymentDate = paymentDate;
	}

	public Payment(Customer customer, Vehicle vehicle, Booking booking, int amount, String paymenttype) {
		super();
		this.customer = customer;
		this.vehicle = vehicle;
		this.booking = booking;
		this.amount = amount;
		this.paymenttype = paymenttype;
	}

	public Payment() {
		super();
	}

	@Override
	public String toString() {
		return "Payment [id=" + id + ", amount=" + amount + ", paymenttype=" + paymenttype + ", paymentStatus="
				+ paymentStatus + ", paymentDate=" + paymentDate + "]";
	}
}
