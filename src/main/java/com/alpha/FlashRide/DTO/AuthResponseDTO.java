package com.alpha.FlashRide.DTO;

public class AuthResponseDTO {

	private String token;
	private String tokenType = "Bearer";
	private String role;
	private long mobileNo;
	private Integer profileId;
	private String name;
	private String email;
	private long expiresInMs;

	public AuthResponseDTO() {
	}

	public AuthResponseDTO(String token, String role, long mobileNo, Integer profileId, String name, String email,
			long expiresInMs) {
		this.token = token;
		this.role = role;
		this.mobileNo = mobileNo;
		this.profileId = profileId;
		this.name = name;
		this.email = email;
		this.expiresInMs = expiresInMs;
	}

	public String getToken() {
		return token;
	}

	public void setToken(String token) {
		this.token = token;
	}

	public String getTokenType() {
		return tokenType;
	}

	public void setTokenType(String tokenType) {
		this.tokenType = tokenType;
	}

	public String getRole() {
		return role;
	}

	public void setRole(String role) {
		this.role = role;
	}

	public long getMobileNo() {
		return mobileNo;
	}

	public void setMobileNo(long mobileNo) {
		this.mobileNo = mobileNo;
	}

	public Integer getProfileId() {
		return profileId;
	}

	public void setProfileId(Integer profileId) {
		this.profileId = profileId;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public long getExpiresInMs() {
		return expiresInMs;
	}

	public void setExpiresInMs(long expiresInMs) {
		this.expiresInMs = expiresInMs;
	}
}
