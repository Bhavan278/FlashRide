package com.alpha.FlashRide.DTO;

import java.util.List;
import java.util.Map;

public class AdminStatsDTO {

	private long totalUsers;
	private long totalCustomers;
	private long totalDrivers;
	private long activeDrivers;
	private long blockedDrivers;
	private long totalVehicles;
	private long availableVehicles;
	private long totalBookings;
	private long activeBookings;
	private long completedBookings;
	private long cancelledBookings;
	private long totalRevenue;
	private long totalPenalties;
	private Map<String, Long> bookingsByStatus;
	private Map<String, Long> revenueByPaymentType;
	private Map<String, Long> ridesByVehicleType;
	private List<Map<String, Object>> revenueTrend;

	public long getTotalUsers() { return totalUsers; }
	public void setTotalUsers(long totalUsers) { this.totalUsers = totalUsers; }
	public long getTotalCustomers() { return totalCustomers; }
	public void setTotalCustomers(long totalCustomers) { this.totalCustomers = totalCustomers; }
	public long getTotalDrivers() { return totalDrivers; }
	public void setTotalDrivers(long totalDrivers) { this.totalDrivers = totalDrivers; }
	public long getActiveDrivers() { return activeDrivers; }
	public void setActiveDrivers(long activeDrivers) { this.activeDrivers = activeDrivers; }
	public long getBlockedDrivers() { return blockedDrivers; }
	public void setBlockedDrivers(long blockedDrivers) { this.blockedDrivers = blockedDrivers; }
	public long getTotalVehicles() { return totalVehicles; }
	public void setTotalVehicles(long totalVehicles) { this.totalVehicles = totalVehicles; }
	public long getAvailableVehicles() { return availableVehicles; }
	public void setAvailableVehicles(long availableVehicles) { this.availableVehicles = availableVehicles; }
	public long getTotalBookings() { return totalBookings; }
	public void setTotalBookings(long totalBookings) { this.totalBookings = totalBookings; }
	public long getActiveBookings() { return activeBookings; }
	public void setActiveBookings(long activeBookings) { this.activeBookings = activeBookings; }
	public long getCompletedBookings() { return completedBookings; }
	public void setCompletedBookings(long completedBookings) { this.completedBookings = completedBookings; }
	public long getCancelledBookings() { return cancelledBookings; }
	public void setCancelledBookings(long cancelledBookings) { this.cancelledBookings = cancelledBookings; }
	public long getTotalRevenue() { return totalRevenue; }
	public void setTotalRevenue(long totalRevenue) { this.totalRevenue = totalRevenue; }
	public long getTotalPenalties() { return totalPenalties; }
	public void setTotalPenalties(long totalPenalties) { this.totalPenalties = totalPenalties; }
	public Map<String, Long> getBookingsByStatus() { return bookingsByStatus; }
	public void setBookingsByStatus(Map<String, Long> bookingsByStatus) { this.bookingsByStatus = bookingsByStatus; }
	public Map<String, Long> getRevenueByPaymentType() { return revenueByPaymentType; }
	public void setRevenueByPaymentType(Map<String, Long> revenueByPaymentType) { this.revenueByPaymentType = revenueByPaymentType; }
	public Map<String, Long> getRidesByVehicleType() { return ridesByVehicleType; }
	public void setRidesByVehicleType(Map<String, Long> ridesByVehicleType) { this.ridesByVehicleType = ridesByVehicleType; }
	public List<Map<String, Object>> getRevenueTrend() { return revenueTrend; }
	public void setRevenueTrend(List<Map<String, Object>> revenueTrend) { this.revenueTrend = revenueTrend; }
}
