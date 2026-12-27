package com.alpha.FlashRide.DTO;

import java.sql.Date;
import java.time.Instant;

import com.alpha.FlashRide.entity.Booking;
import com.alpha.FlashRide.entity.Customer;
import com.alpha.FlashRide.entity.Driver;
import com.alpha.FlashRide.entity.Vehicle;

public class BookingResponseDTO {

	private int id;
	private String sourceLoc;
	private String destinationLoc;
	private int distanceTravelled;
	private int fare;
	private int estimatedTime;
	private Date bookingDate;
	private Instant createdAt;
	private String bookingStatus;
	private String paymentStatus;
	private String paymentType;
	private int penaltyAmount;
	private Double sourceLat;
	private Double sourceLon;
	private Double destLat;
	private Double destLon;

	private Integer customerId;
	private String customerName;
	private Long customerMobile;
	private String customerEmail;

	private Integer vehicleId;
	private String vehicleName;
	private String vehicleNo;
	private String vehicleType;
	private String vehicleModel;
	private Integer vehicleCapacity;
	private String vehicleCity;
	private String vehicleStatus;
	private Integer pricePerKM;

	private Integer driverId;
	private String driverName;
	private Long driverMobile;
	private String driverUpiId;
	private String driverStatus;

	public static BookingResponseDTO from(Booking b) {
		BookingResponseDTO dto = new BookingResponseDTO();
		dto.setId(b.getId());
		dto.setSourceLoc(b.getSourceLoc());
		dto.setDestinationLoc(b.getDestinationLoc());
		dto.setDistanceTravelled(b.getDistanceTravelled());
		dto.setFare(b.getFare());
		dto.setEstimatedTime(b.getEstimatedTime());
		dto.setBookingDate(b.getBookingDate());
		dto.setCreatedAt(b.getCreatedAt());
		dto.setBookingStatus(b.getBookingStatus());
		dto.setPaymentStatus(b.getPaymentStatus());
		dto.setPaymentType(b.getPaymentType());
		dto.setPenaltyAmount(b.getPenaltyAmount());
		dto.setSourceLat(b.getSourceLat());
		dto.setSourceLon(b.getSourceLon());
		dto.setDestLat(b.getDestLat());
		dto.setDestLon(b.getDestLon());

		Customer c = b.getCustomer();
		if (c != null) {
			dto.setCustomerId(c.getId());
			dto.setCustomerName(c.getName());
			dto.setCustomerMobile(c.getMobileNo());
			dto.setCustomerEmail(c.getEmailId());
		}

		Vehicle v = b.getVehicle();
		if (v != null) {
			dto.setVehicleId(v.getId());
			dto.setVehicleName(v.getName());
			dto.setVehicleNo(v.getVehicleNo());
			dto.setVehicleType(v.getType());
			dto.setVehicleModel(v.getModel());
			dto.setVehicleCapacity(v.getCapacity());
			dto.setVehicleCity(v.getCurrentCity());
			dto.setVehicleStatus(v.getAvailableStatus());
			dto.setPricePerKM(v.getPricePerKM());

			Driver d = v.getDriver();
			if (d != null) {
				dto.setDriverId(d.getId());
				dto.setDriverName(d.getName());
				dto.setDriverMobile(d.getMobileno());
				dto.setDriverUpiId(d.getUpiid());
				dto.setDriverStatus(d.getStatus());
			}
		}
		return dto;
	}

	public int getId() { return id; }
	public void setId(int id) { this.id = id; }
	public String getSourceLoc() { return sourceLoc; }
	public void setSourceLoc(String sourceLoc) { this.sourceLoc = sourceLoc; }
	public String getDestinationLoc() { return destinationLoc; }
	public void setDestinationLoc(String destinationLoc) { this.destinationLoc = destinationLoc; }
	public int getDistanceTravelled() { return distanceTravelled; }
	public void setDistanceTravelled(int distanceTravelled) { this.distanceTravelled = distanceTravelled; }
	public int getFare() { return fare; }
	public void setFare(int fare) { this.fare = fare; }
	public int getEstimatedTime() { return estimatedTime; }
	public void setEstimatedTime(int estimatedTime) { this.estimatedTime = estimatedTime; }
	public Date getBookingDate() { return bookingDate; }
	public void setBookingDate(Date bookingDate) { this.bookingDate = bookingDate; }
	public Instant getCreatedAt() { return createdAt; }
	public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
	public String getBookingStatus() { return bookingStatus; }
	public void setBookingStatus(String bookingStatus) { this.bookingStatus = bookingStatus; }
	public String getPaymentStatus() { return paymentStatus; }
	public void setPaymentStatus(String paymentStatus) { this.paymentStatus = paymentStatus; }
	public String getPaymentType() { return paymentType; }
	public void setPaymentType(String paymentType) { this.paymentType = paymentType; }
	public int getPenaltyAmount() { return penaltyAmount; }
	public void setPenaltyAmount(int penaltyAmount) { this.penaltyAmount = penaltyAmount; }
	public Double getSourceLat() { return sourceLat; }
	public void setSourceLat(Double sourceLat) { this.sourceLat = sourceLat; }
	public Double getSourceLon() { return sourceLon; }
	public void setSourceLon(Double sourceLon) { this.sourceLon = sourceLon; }
	public Double getDestLat() { return destLat; }
	public void setDestLat(Double destLat) { this.destLat = destLat; }
	public Double getDestLon() { return destLon; }
	public void setDestLon(Double destLon) { this.destLon = destLon; }
	public Integer getCustomerId() { return customerId; }
	public void setCustomerId(Integer customerId) { this.customerId = customerId; }
	public String getCustomerName() { return customerName; }
	public void setCustomerName(String customerName) { this.customerName = customerName; }
	public Long getCustomerMobile() { return customerMobile; }
	public void setCustomerMobile(Long customerMobile) { this.customerMobile = customerMobile; }
	public String getCustomerEmail() { return customerEmail; }
	public void setCustomerEmail(String customerEmail) { this.customerEmail = customerEmail; }
	public Integer getVehicleId() { return vehicleId; }
	public void setVehicleId(Integer vehicleId) { this.vehicleId = vehicleId; }
	public String getVehicleName() { return vehicleName; }
	public void setVehicleName(String vehicleName) { this.vehicleName = vehicleName; }
	public String getVehicleNo() { return vehicleNo; }
	public void setVehicleNo(String vehicleNo) { this.vehicleNo = vehicleNo; }
	public String getVehicleType() { return vehicleType; }
	public void setVehicleType(String vehicleType) { this.vehicleType = vehicleType; }
	public String getVehicleModel() { return vehicleModel; }
	public void setVehicleModel(String vehicleModel) { this.vehicleModel = vehicleModel; }
	public Integer getVehicleCapacity() { return vehicleCapacity; }
	public void setVehicleCapacity(Integer vehicleCapacity) { this.vehicleCapacity = vehicleCapacity; }
	public String getVehicleCity() { return vehicleCity; }
	public void setVehicleCity(String vehicleCity) { this.vehicleCity = vehicleCity; }
	public String getVehicleStatus() { return vehicleStatus; }
	public void setVehicleStatus(String vehicleStatus) { this.vehicleStatus = vehicleStatus; }
	public Integer getPricePerKM() { return pricePerKM; }
	public void setPricePerKM(Integer pricePerKM) { this.pricePerKM = pricePerKM; }
	public Integer getDriverId() { return driverId; }
	public void setDriverId(Integer driverId) { this.driverId = driverId; }
	public String getDriverName() { return driverName; }
	public void setDriverName(String driverName) { this.driverName = driverName; }
	public Long getDriverMobile() { return driverMobile; }
	public void setDriverMobile(Long driverMobile) { this.driverMobile = driverMobile; }
	public String getDriverUpiId() { return driverUpiId; }
	public void setDriverUpiId(String driverUpiId) { this.driverUpiId = driverUpiId; }
	public String getDriverStatus() { return driverStatus; }
	public void setDriverStatus(String driverStatus) { this.driverStatus = driverStatus; }
}
