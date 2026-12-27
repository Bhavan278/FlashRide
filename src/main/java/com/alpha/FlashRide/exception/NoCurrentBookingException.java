package com.alpha.FlashRide.exception;

public class NoCurrentBookingException extends RuntimeException {

	public NoCurrentBookingException() {
		super("No active booking found");
	}

	public NoCurrentBookingException(String message) {
		super(message);
	}
}
