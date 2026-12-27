package com.alpha.FlashRide.DTO;

public class UpiDTO {

	private double fare;
	private String upiId;
	private String upiUri;
	private byte[] qr;

	public double getFare() {
		return fare;
	}

	public void setFare(double fare) {
		this.fare = fare;
	}

	public String getUpiId() {
		return upiId;
	}

	public void setUpiId(String upiId) {
		this.upiId = upiId;
	}

	public String getUpiUri() {
		return upiUri;
	}

	public void setUpiUri(String upiUri) {
		this.upiUri = upiUri;
	}

	public byte[] getQr() {
		return qr;
	}

	public void setQr(byte[] qr) {
		this.qr = qr;
	}
}
