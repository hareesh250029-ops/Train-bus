package com.hareesh.reservation.model;

import java.time.LocalDateTime;

public class Ticket {
    private static int pnrCounter = 4100850;
    private final String pnr;
    private final String routeName;
    private final double distanceKm;
    private final LocalDateTime departureTime;
    private final Passenger passenger;
    private final Coach coach;
    private final int seatNumber;
    private final double farePaid;
    private TicketStatus status;
    private double refundIssued;

    public Ticket(String routeName, double distanceKm, LocalDateTime departureTime,
                  Passenger passenger, Coach coach, int seatNumber, double farePaid) {
        this.pnr = "PNR" + (++pnrCounter);
        this.routeName = routeName;
        this.distanceKm = distanceKm;
        this.departureTime = departureTime;
        this.passenger = passenger;
        this.coach = coach;
        this.seatNumber = seatNumber;
        this.farePaid = Math.round(farePaid * 100.0) / 100.0;
        this.status = TicketStatus.CONFIRMED;
        this.refundIssued = 0.0;
    }

    public String getPnr() { return pnr; }
    public String getRouteName() { return routeName; }
    public double getDistanceKm() { return distanceKm; }
    public Passenger getPassenger() { return passenger; }
    public TicketStatus getStatus() { return status; }
    public Coach getCoach() { return coach; }
    public int getSeatNumber() { return seatNumber; }
    public double getFarePaid() { return farePaid; }
    public LocalDateTime getDepartureTime() { return departureTime; }
    public double getRefundIssued() { return refundIssued; }

    public void cancel(double refundAmount) {
        this.status = TicketStatus.CANCELLED;
        this.refundIssued = Math.round(refundAmount * 100.0) / 100.0;
    }
}
