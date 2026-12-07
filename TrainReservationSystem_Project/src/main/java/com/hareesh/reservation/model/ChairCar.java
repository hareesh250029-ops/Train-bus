package com.hareesh.reservation.model;

public class ChairCar extends Coach {
    private static final double RESERVATION_CHARGE = 30.0;
    private static final double GST_RATE = 0.05;

    public ChairCar(String coachNumber, int totalSeats) {
        super(coachNumber, totalSeats, 1.10);
    }

    @Override
    public String getCoachType() {
        return "AC Chair Car (CC)";
    }

    @Override
    public double calculateFare(double distanceKm, boolean isSeniorCitizen) {
        double base = (distanceKm * baseFarePerKm) + RESERVATION_CHARGE;
        if (isSeniorCitizen) base *= 0.85;
        return base * (1 + GST_RATE);
    }

    @Override
    public double calculateRefundAmount(double paidAmount, long hoursBeforeDeparture) {
        if (hoursBeforeDeparture < 0) return 0.0;
        if (hoursBeforeDeparture >= 24) {
            return Math.max(0, paidAmount - 120.0);
        } else if (hoursBeforeDeparture >= 6) {
            return paidAmount * 0.65;
        } else if (hoursBeforeDeparture >= 2) {
            return paidAmount * 0.30;
        } else {
            return 0.0;
        }
    }
}
