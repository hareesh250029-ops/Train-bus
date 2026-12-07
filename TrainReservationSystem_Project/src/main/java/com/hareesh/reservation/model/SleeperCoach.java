package com.hareesh.reservation.model;

public class SleeperCoach extends Coach {
    private static final double RESERVATION_CHARGE = 20.0;

    public SleeperCoach(String coachNumber, int totalSeats) {
        super(coachNumber, totalSeats, 0.65);
    }

    @Override
    public String getCoachType() {
        return "Sleeper Class (SL)";
    }

    @Override
    public double calculateFare(double distanceKm, boolean isSeniorCitizen) {
        double rawFare = (distanceKm * baseFarePerKm) + RESERVATION_CHARGE;
        return isSeniorCitizen ? rawFare * 0.80 : rawFare;
    }

    @Override
    public double calculateRefundAmount(double paidAmount, long hoursBeforeDeparture) {
        if (hoursBeforeDeparture < 0) return 0.0;
        if (hoursBeforeDeparture >= 48) {
            return Math.max(0, paidAmount - 60.0);
        } else if (hoursBeforeDeparture >= 12) {
            return paidAmount * 0.75;
        } else if (hoursBeforeDeparture >= 4) {
            return paidAmount * 0.50;
        } else {
            return 0.0;
        }
    }
}
