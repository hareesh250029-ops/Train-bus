package com.hareesh.reservation.model;

public class AC3Tier extends Coach {
    private static final double RESERVATION_CHARGE = 40.0;
    private static final double GST_RATE = 0.05;

    public AC3Tier(String coachNumber, int totalSeats) {
        super(coachNumber, totalSeats, 1.45);
    }

    @Override
    public String getCoachType() {
        return "AC 3-Tier (3A)";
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
        if (hoursBeforeDeparture >= 48) {
            return Math.max(0, paidAmount - 180.0);
        } else if (hoursBeforeDeparture >= 12) {
            return paidAmount * 0.70;
        } else if (hoursBeforeDeparture >= 4) {
            return paidAmount * 0.40;
        } else {
            return 0.0;
        }
    }
}
