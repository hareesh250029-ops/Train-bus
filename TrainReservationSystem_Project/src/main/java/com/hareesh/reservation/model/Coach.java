package com.hareesh.reservation.model;

import java.util.HashSet;
import java.util.Set;

public abstract class Coach {
    protected final String coachNumber;
    protected final int totalSeats;
    protected final double baseFarePerKm;
    protected final Set<Integer> bookedSeats;

    public Coach(String coachNumber, int totalSeats, double baseFarePerKm) {
        this.coachNumber = coachNumber;
        this.totalSeats = totalSeats;
        this.baseFarePerKm = baseFarePerKm;
        this.bookedSeats = new HashSet<>();
    }

    public String getCoachNumber() { return coachNumber; }
    public int getTotalSeats() { return totalSeats; }
    public Set<Integer> getBookedSeats() { return bookedSeats; }
    public int getAvailableSeatsCount() { return totalSeats - bookedSeats.size(); }

    public synchronized int allocateSeat(Integer preferredSeat) throws ReservationException {
        if (bookedSeats.size() >= totalSeats) {
            throw new ReservationException("Coach " + coachNumber + " is completely full!");
        }
        if (preferredSeat != null) {
            if (preferredSeat < 1 || preferredSeat > totalSeats) {
                throw new ReservationException("Invalid seat number " + preferredSeat + " for coach " + coachNumber);
            }
            if (bookedSeats.contains(preferredSeat)) {
                throw new ReservationException("Seat " + preferredSeat + " is already booked in " + coachNumber);
            }
            bookedSeats.add(preferredSeat);
            return preferredSeat;
        }
        for (int i = 1; i <= totalSeats; i++) {
            if (!bookedSeats.contains(i)) {
                bookedSeats.add(i);
                return i;
            }
        }
        throw new ReservationException("No seats available.");
    }

    public synchronized void releaseSeat(int seatNumber) {
        bookedSeats.remove(seatNumber);
    }

    public abstract String getCoachType();
    public abstract double calculateFare(double distanceKm, boolean isSeniorCitizen);
    public abstract double calculateRefundAmount(double paidAmount, long hoursBeforeDeparture);
}
