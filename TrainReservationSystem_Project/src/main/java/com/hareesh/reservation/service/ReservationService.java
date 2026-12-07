package com.hareesh.reservation.service;

import com.hareesh.reservation.model.*;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class ReservationService {
    private final String serviceName = "12627 Karnataka Express";
    private final String route = "Chennai -> Bengaluru";
    private final double distanceKm = 362.0;
    private final LocalDateTime departureTime = LocalDateTime.now().plusHours(72);

    private final Map<String, Coach> coaches = new LinkedHashMap<>();
    private final Map<String, Ticket> tickets = new LinkedHashMap<>();

    @PostConstruct
    public void init() {
        coaches.put("S1", new SleeperCoach("S1", 72));
        coaches.put("B1", new AC3Tier("B1", 64));
        coaches.put("C1", new ChairCar("C1", 78));

        try {
            bookTicket(new Passenger("Hareesh Kumar", 21, "M"), "S1", 15);
            bookTicket(new Passenger("Meenakshi Sundaram", 65, "F"), "B1", 4);
            bookTicket(new Passenger("Arjun Nair", 29, "M"), "C1", null);
        } catch (ReservationException ignored) {}
    }

    public LocalDateTime getDepartureTime() {
        return departureTime;
    }

    public Collection<Coach> getAllCoaches() {
        return coaches.values();
    }

    public Collection<Ticket> getAllTickets() {
        return tickets.values();
    }

    public Ticket bookTicket(Passenger passenger, String coachNumber, Integer preferredSeat) throws ReservationException {
        Coach coach = coaches.get(coachNumber);
        if (coach == null) {
            throw new ReservationException("Coach " + coachNumber + " does not exist on " + serviceName);
        }
        int assignedSeat = coach.allocateSeat(preferredSeat);
        boolean isSenior = passenger.getAge() >= 60;
        double fare = coach.calculateFare(distanceKm, isSenior);

        Ticket ticket = new Ticket(route, distanceKm, departureTime, passenger, coach, assignedSeat, fare);
        tickets.put(ticket.getPnr(), ticket);
        return ticket;
    }

    public double cancelTicket(String pnr, LocalDateTime cancellationTime) throws ReservationException {
        Ticket ticket = tickets.get(pnr);
        if (ticket == null) {
            throw new ReservationException("Ticket with PNR " + pnr + " not found.");
        }
        if (ticket.getStatus() == TicketStatus.CANCELLED) {
            throw new ReservationException("Ticket " + pnr + " is already cancelled.");
        }

        long hoursBeforeDeparture = Duration.between(cancellationTime, ticket.getDepartureTime()).toHours();
        double refund = ticket.getCoach().calculateRefundAmount(ticket.getFarePaid(), hoursBeforeDeparture);

        ticket.getCoach().releaseSeat(ticket.getSeatNumber());
        ticket.cancel(refund);
        return refund;
    }
}
