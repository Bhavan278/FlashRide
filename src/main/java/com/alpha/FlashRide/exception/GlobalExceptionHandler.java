package com.alpha.FlashRide.exception;

import java.util.LinkedHashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import com.alpha.FlashRide.ResponseStructure;

@RestControllerAdvice
public class GlobalExceptionHandler {

	private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

	@ExceptionHandler(MobileAlreadyRegisteredException.class)
	public ResponseEntity<ResponseStructure<String>> handleMobileExists(MobileAlreadyRegisteredException ex) {
		return build(HttpStatus.CONFLICT, ex.getMessage(), null);
	}

	@ExceptionHandler(DriverNotFoundException.class)
	public ResponseEntity<ResponseStructure<String>> handleDriverNotFound(DriverNotFoundException ex) {
		return build(HttpStatus.NOT_FOUND, ex.getMessage() != null ? ex.getMessage() : "Driver not found", null);
	}

	@ExceptionHandler(CustomerNotFoundException.class)
	public ResponseEntity<ResponseStructure<String>> handleCustomerNotFound(CustomerNotFoundException ex) {
		return build(HttpStatus.NOT_FOUND, ex.getMessage() != null ? ex.getMessage() : "Customer not found", null);
	}

	@ExceptionHandler(VehicleNotFoundException.class)
	public ResponseEntity<ResponseStructure<String>> handleVehicleNotFound(VehicleNotFoundException ex) {
		return build(HttpStatus.NOT_FOUND, ex.getMessage() != null ? ex.getMessage() : "Vehicle not found", null);
	}

	@ExceptionHandler(BookingNotFoundException.class)
	public ResponseEntity<ResponseStructure<String>> handleBookingNotFound(BookingNotFoundException ex) {
		return build(HttpStatus.NOT_FOUND, ex.getMessage(), null);
	}

	@ExceptionHandler(NoCurrentBookingException.class)
	public ResponseEntity<ResponseStructure<String>> handleNoCurrentBooking(NoCurrentBookingException ex) {
		return build(HttpStatus.NOT_FOUND, ex.getMessage(), null);
	}

	@ExceptionHandler(BookingConflictException.class)
	public ResponseEntity<ResponseStructure<String>> handleBookingConflict(BookingConflictException ex) {
		return build(HttpStatus.CONFLICT, ex.getMessage(), null);
	}

	@ExceptionHandler(UnauthorizedActionException.class)
	public ResponseEntity<ResponseStructure<String>> handleUnauthorizedAction(UnauthorizedActionException ex) {
		return build(HttpStatus.FORBIDDEN, ex.getMessage(), null);
	}

	@ExceptionHandler(CoordinatesNotFoundException.class)
	public ResponseEntity<ResponseStructure<String>> handleCoordinatesError(CoordinatesNotFoundException ex) {
		return build(HttpStatus.SERVICE_UNAVAILABLE, ex.getMessage(), null);
	}

	@ExceptionHandler(DistanceCalculationFailedException.class)
	public ResponseEntity<ResponseStructure<String>> handleDistanceError(DistanceCalculationFailedException ex) {
		return build(HttpStatus.SERVICE_UNAVAILABLE, ex.getMessage(), null);
	}

	@ExceptionHandler(InvalidLocationException.class)
	public ResponseEntity<ResponseStructure<String>> handleInvalidLocation(InvalidLocationException ex) {
		return build(HttpStatus.BAD_REQUEST, ex.getMessage(), null);
	}

	@ExceptionHandler({ BadCredentialsException.class, AuthenticationException.class })
	public ResponseEntity<ResponseStructure<String>> handleAuthError(Exception ex) {
		return build(HttpStatus.UNAUTHORIZED, "Invalid mobile number or password", null);
	}

	@ExceptionHandler(AccessDeniedException.class)
	public ResponseEntity<ResponseStructure<String>> handleAccessDenied(AccessDeniedException ex) {
		return build(HttpStatus.FORBIDDEN, "You do not have permission to perform this action", null);
	}

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<ResponseStructure<Map<String, String>>> handleValidation(MethodArgumentNotValidException ex) {
		Map<String, String> errors = new LinkedHashMap<>();
		for (FieldError error : ex.getBindingResult().getFieldErrors()) {
			errors.put(error.getField(), error.getDefaultMessage());
		}
		String summary = errors.isEmpty() ? "Validation failed" : errors.values().iterator().next();
		ResponseStructure<Map<String, String>> response = new ResponseStructure<>(HttpStatus.BAD_REQUEST.value(),
				summary, errors);
		return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
	}

	@ExceptionHandler({ IllegalArgumentException.class, MissingServletRequestParameterException.class,
			MethodArgumentTypeMismatchException.class, HttpMessageNotReadableException.class })
	public ResponseEntity<ResponseStructure<String>> handleBadRequest(Exception ex) {
		log.warn("Bad request ({}): {}", ex.getClass().getSimpleName(), ex.getMessage());
		String message = ex instanceof IllegalArgumentException ? ex.getMessage() : "Invalid request payload or parameter";
		return build(HttpStatus.BAD_REQUEST, message, null);
	}

	@ExceptionHandler(DataIntegrityViolationException.class)
	public ResponseEntity<ResponseStructure<String>> handleDataIntegrity(DataIntegrityViolationException ex) {
		log.warn("Data integrity violation: {}", ex.getMostSpecificCause().getMessage());
		return build(HttpStatus.CONFLICT, "Operation conflicts with existing records", null);
	}

	@ExceptionHandler(Exception.class)
	public ResponseEntity<ResponseStructure<String>> handleGenericException(Exception ex) {
		log.error("Unhandled server exception", ex);
		return build(HttpStatus.INTERNAL_SERVER_ERROR, "An unexpected server error occurred. Please try again.", null);
	}

	private <T> ResponseEntity<ResponseStructure<T>> build(HttpStatus status, String message, T data) {
		ResponseStructure<T> response = new ResponseStructure<>(status.value(), message, data);
		return new ResponseEntity<>(response, status);
	}
}
