package com.alpha.FlashRide.DTO;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class RegisterDriverVehicleDTO {

	@NotNull(message = "License number is required")
	private Long licenseNo;

	@NotBlank(message = "UPI ID is required")
	private String upiID;

	@NotBlank(message = "Driver name is required")
	@Size(min = 2, max = 80, message = "Name must be 2 to 80 characters")
	private String driverName;

	@NotNull(message = "Age is required")
	@Min(value = 18, message = "Driver must be at least 18 years old")
	@Max(value = 80, message = "Enter a valid age")
	private Integer age;

	@Min(value = 1000000000L, message = "Enter a valid 10-digit mobile number")
	@Max(value = 999999999999L, message = "Enter a valid mobile number")
	private long mobileNo;

	@NotBlank(message = "Gender is required")
	private String gender;

	@NotBlank(message = "Email address is required")
	@Email(message = "Enter a valid email address")
	private String mailId;

	@NotBlank(message = "Vehicle name is required")
	private String vehicleName;

	@NotBlank(message = "Vehicle registration number is required")
	private String vehicleNo;

	@NotBlank(message = "Vehicle type is required")
	private String vehicleType;

	@NotBlank(message = "Vehicle model is required")
	private String model;

	@NotNull(message = "Vehicle capacity is required")
	@Min(value = 1, message = "Capacity must be at least 1")
	@Max(value = 12, message = "Capacity cannot exceed 12")
	private Integer vehicleCapacity;

	private String latitude;
	private String longitude;
	private String city;

	@NotNull(message = "Price per KM is required")
	@Min(value = 1, message = "Price per KM must be positive")
	private Integer pricePerKM;

	@Min(value = 10, message = "Average speed must be at least 10 km/h")
	private int averageSpeed = 35;

	@NotBlank(message = "Password is required")
	@Size(min = 6, max = 100, message = "Password must be at least 6 characters")
	private String password;

	public RegisterDriverVehicleDTO() {
		super();
	}

	public Long getLicenseNo() {
		return licenseNo;
	}

	public void setLicenseNo(Long licenseNo) {
		this.licenseNo = licenseNo;
	}

	public String getUpiID() {
		return upiID;
	}

	public void setUpiID(String upiID) {
		this.upiID = upiID;
	}

	public String getDriverName() {
		return driverName;
	}

	public void setDriverName(String driverName) {
		this.driverName = driverName;
	}

	public Integer getAge() {
		return age;
	}

	public void setAge(Integer age) {
		this.age = age;
	}

	public long getMobileNo() {
		return mobileNo;
	}

	public void setMobileNo(long mobileNo) {
		this.mobileNo = mobileNo;
	}

	public String getGender() {
		return gender;
	}

	public void setGender(String gender) {
		this.gender = gender;
	}

	public String getMailId() {
		return mailId;
	}

	public void setMailId(String mailId) {
		this.mailId = mailId;
	}

	public String getVehicleName() {
		return vehicleName;
	}

	public void setVehicleName(String vehicleName) {
		this.vehicleName = vehicleName;
	}

	public String getVehicleNo() {
		return vehicleNo;
	}

	public void setVehicleNo(String vehicleNo) {
		this.vehicleNo = vehicleNo;
	}

	public String getVehicleType() {
		return vehicleType;
	}

	public void setVehicleType(String vehicleType) {
		this.vehicleType = vehicleType;
	}

	public String getModel() {
		return model;
	}

	public void setModel(String model) {
		this.model = model;
	}

	public Integer getVehicleCapacity() {
		return vehicleCapacity;
	}

	public void setVehicleCapacity(Integer vehicleCapacity) {
		this.vehicleCapacity = vehicleCapacity;
	}

	public String getLatitude() {
		return latitude;
	}

	public void setLatitude(String latitude) {
		this.latitude = latitude;
	}

	public String getLongitude() {
		return longitude;
	}

	public void setLongitude(String longitude) {
		this.longitude = longitude;
	}

	public String getCity() {
		return city;
	}

	public void setCity(String city) {
		this.city = city;
	}

	public Integer getPricePerKM() {
		return pricePerKM;
	}

	public void setPricePerKM(Integer pricePerKM) {
		this.pricePerKM = pricePerKM;
	}

	public int getAverageSpeed() {
		return averageSpeed;
	}

	public void setAverageSpeed(int averageSpeed) {
		this.averageSpeed = averageSpeed;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}
}
