package com.alpha.FlashRide.DTO;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class LoginRequestDTO {

	@Min(value = 1000000000L, message = "Enter a valid 10-digit mobile number")
	private long mobileNo;

	@NotBlank(message = "Password is required")
	@Size(min = 4, message = "Password is required")
	private String password;

	public long getMobileNo() {
		return mobileNo;
	}

	public void setMobileNo(long mobileNo) {
		this.mobileNo = mobileNo;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}
}
