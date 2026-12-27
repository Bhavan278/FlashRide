package com.alpha.FlashRide.DTO;

import java.sql.Date;

import com.alpha.FlashRide.entity.Payment;

public class PaymentResponseDTO {

	private int id;
	private Integer bookingId;
	private String sourceLoc;
	private String destinationLoc;
	private String customerName;
	private Long customerMobile;
	private String driverName;
	private String vehicleName;
	private String vehicleNo;
	private int amount;
	private int penaltyAmount;
	private String paymentType;
	private String paymentStatus;
	private Date paymentDate;

	public static PaymentResponseDTO from(Payment p) {
		PaymentResponseDTO dto = new PaymentResponseDTO();
		dto.setId(p.getId());
		dto.setAmount(p.getAmount());
		dto.setPenaltyAmount(p.getPenaltyAmount());
		dto.setPaymentType(p.getPaymenttype());
		dto.setPaymentStatus(p.getPaymentStatus());
		dto.setPaymentDate(p.getPaymentDate());
		if (p.getBooking() != null) {
			dto.setBookingId(p.getBooking().getId());
			dto.setSourceLoc(p.getBooking().getSourceLoc());
			dto.setDestinationLoc(p.getBooking().getDestinationLoc());
		}
		if (p.getCustomer() != null) {
			dto.setCustomerName(p.getCustomer().getName());
			dto.setCustomerMobile(p.getCustomer().getMobileNo());
		}
		if (p.getVehicle() != null) {
			dto.setVehicleName(p.getVehicle().getName());
			dto.setVehicleNo(p.getVehicle().getVehicleNo());
			if (p.getVehicle().getDriver() != null) {
				dto.setDriverName(p.getVehicle().getDriver().getName());
			}
		}
		return dto;
	}

	public int getId() { return id; }
	public void setId(int id) { this.id = id; }
	public Integer getBookingId() { return bookingId; }
	public void setBookingId(Integer bookingId) { this.bookingId = bookingId; }
	public String getSourceLoc() { return sourceLoc; }
	public void setSourceLoc(String sourceLoc) { this.sourceLoc = sourceLoc; }
	public String getDestinationLoc() { return destinationLoc; }
	public void setDestinationLoc(String destinationLoc) { this.destinationLoc = destinationLoc; }
	public String getCustomerName() { return customerName; }
	public void setCustomerName(String customerName) { this.customerName = customerName; }
	public Long getCustomerMobile() { return customerMobile; }
	public void setCustomerMobile(Long customerMobile) { this.customerMobile = customerMobile; }
	public String getDriverName() { return driverName; }
	public void setDriverName(String driverName) { this.driverName = driverName; }
	public String getVehicleName() { return vehicleName; }
	public void setVehicleName(String vehicleName) { this.vehicleName = vehicleName; }
	public String getVehicleNo() { return vehicleNo; }
	public void setVehicleNo(String vehicleNo) { this.vehicleNo = vehicleNo; }
	public int getAmount() { return amount; }
	public void setAmount(int amount) { this.amount = amount; }
	public int getPenaltyAmount() { return penaltyAmount; }
	public void setPenaltyAmount(int penaltyAmount) { this.penaltyAmount = penaltyAmount; }
	public String getPaymentType() { return paymentType; }
	public void setPaymentType(String paymentType) { this.paymentType = paymentType; }
	public String getPaymentStatus() { return paymentStatus; }
	public void setPaymentStatus(String paymentStatus) { this.paymentStatus = paymentStatus; }
	public Date getPaymentDate() { return paymentDate; }
	public void setPaymentDate(Date paymentDate) { this.paymentDate = paymentDate; }
}
