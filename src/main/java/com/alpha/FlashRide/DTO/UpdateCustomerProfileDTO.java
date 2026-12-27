package com.alpha.FlashRide.DTO;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class UpdateCustomerProfileDTO {

	@NotBlank(message = "Full name is required")
	@Size(min = 2, max = 80, message = "Name must be 2 to 80 characters")
	private String name;

	@Min(value = 13, message = "Minimum age is 13")
	@Max(value = 120, message = "Enter a valid age")
	private int age;

	@NotBlank(message = "Gender is required")
	private String gender;

	@NotBlank(message = "Email address is required")
	@Email(message = "Enter a valid email address")
	private String emailId;

	@NotBlank(message = "Current city is required")
	private String currentLoc;

	public String getName() { return name; }
	public void setName(String name) { this.name = name; }
	public int getAge() { return age; }
	public void setAge(int age) { this.age = age; }
	public String getGender() { return gender; }
	public void setGender(String gender) { this.gender = gender; }
	public String getEmailId() { return emailId; }
	public void setEmailId(String emailId) { this.emailId = emailId; }
	public String getCurrentLoc() { return currentLoc; }
	public void setCurrentLoc(String currentLoc) { this.currentLoc = currentLoc; }
}
