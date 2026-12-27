package com.alpha.FlashRide.exception;

public class InvalidLocationException extends RuntimeException {

	public InvalidLocationException() {
		super("Please provide a valid pickup and destination location");
	}

	public InvalidLocationException(String message) {
		super(message);
	}
}