package com.alpha.FlashRide.DTO;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class RegisterCustomerDTO {

	@NotBlank(message = "Full name is required")
	@Size(min = 2, max = 80, message = "Name must be 2 to 80 characters")
	private String name;

	@Min(value = 13, message = "Minimum age is 13")
	@Max(value = 120, message = "Enter a valid age")
	private int age;

	@NotBlank(message = "Gender is required")
	private String gender;

	@Min(value = 1000000000L, message = "Enter a valid 10-digit mobile number")
	@Max(value = 999999999999L, message = "Enter a valid mobile number")
	private long mobileNo;

	@NotBlank(message = "Email address is required")
	@Email(message = "Enter a valid email address")
	private String emailId;

	private String latitude;
	private String longitude;
	private String city;

	@NotBlank(message = "Password is required")
	@Size(min = 6, max = 100, message = "Password must be at least 6 characters")
	private String password;

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public int getAge() {
		return age;
	}

	public void setAge(int age) {
		this.age = age;
	}

	public String getGender() {
		return gender;
	}

	public void setGender(String gender) {
		this.gender = gender;
	}

	public long getMobileNo() {
		return mobileNo;
	}

	public void setMobileNo(long mobileNo) {
		this.mobileNo = mobileNo;
	}

	public String getEmailId() {
		return emailId;
	}

	public void setEmailId(String emailId) {
		this.emailId = emailId;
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

	public RegisterCustomerDTO(String name, int age, String gender, long mobileNo, String emailId, String latitude,
			String longitude, String password) {
		super();
		this.name = name;
		this.age = age;
		this.gender = gender;
		this.mobileNo = mobileNo;
		this.emailId = emailId;
		this.latitude = latitude;
		this.longitude = longitude;
		this.password = password;
	}

	public RegisterCustomerDTO() {
		super();
	}
}
