package com.alpha.FlashRide.DTO;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class UpdateDriverProfileDTO {

	@NotBlank(message = "Driver name is required")
	@Size(min = 2, max = 80, message = "Name must be 2 to 80 characters")
	private String name;

	@Min(value = 18, message = "Driver must be at least 18")
	@Max(value = 80, message = "Enter a valid age")
	private int age;

	@NotBlank(message = "Gender is required")
	private String gender;

	@NotBlank(message = "Email address is required")
	@Email(message = "Enter a valid email address")
	private String mailid;

	@NotBlank(message = "UPI ID is required")
	private String upiid;

	private String currentCity;
	private Integer pricePerKM;

	public String getName() { return name; }
	public void setName(String name) { this.name = name; }
	public int getAge() { return age; }
	public void setAge(int age) { this.age = age; }
	public String getGender() { return gender; }
	public void setGender(String gender) { this.gender = gender; }
	public String getMailid() { return mailid; }
	public void setMailid(String mailid) { this.mailid = mailid; }
	public String getUpiid() { return upiid; }
	public void setUpiid(String upiid) { this.upiid = upiid; }
	public String getCurrentCity() { return currentCity; }
	public void setCurrentCity(String currentCity) { this.currentCity = currentCity; }
	public Integer getPricePerKM() { return pricePerKM; }
	public void setPricePerKM(Integer pricePerKM) { this.pricePerKM = pricePerKM; }
}
