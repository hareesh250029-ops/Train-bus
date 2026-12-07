package com.hareesh.reservation.controller;

import com.hareesh.reservation.model.*;
import com.hareesh.reservation.service.ReservationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.*;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class ReservationController {

    private final ReservationService service;

    public ReservationController(ReservationService service) {
        this.service = service;
    }

    @GetMapping("/coaches")
    public Collection<Coach> getCoaches() {
        return service.getAllCoaches();
    }

    @PostMapping("/book")
    public ResponseEntity<?> bookTicket(@RequestBody Map<String, Object> payload) {
        try {
            String name = (String) payload.get("name");
            int age = Integer.parseInt(payload.get("age").toString());
            String gender = (String) payload.get("gender");
            String coachNumber = (String) payload.get("coachNumber");
            Integer seatNumber = payload.get("seatNumber") != null && !payload.get("seatNumber").toString().isEmpty()
                    ? Integer.parseInt(payload.get("seatNumber").toString()) : null;

            Ticket ticket = service.bookTicket(new Passenger(name, age, gender), coachNumber, seatNumber);
            return ResponseEntity.ok(ticket);
        } catch (ReservationException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/cancel/{pnr}")
    public ResponseEntity<?> cancelTicket(@PathVariable String pnr, @RequestParam long hoursBeforeDeparture) {
        try {
            LocalDateTime simulatedCancelTime = service.getDepartureTime().minusHours(hoursBeforeDeparture);
            double refund = service.cancelTicket(pnr, simulatedCancelTime);
            return ResponseEntity.ok(Map.of("pnr", pnr, "refund", refund, "status", "CANCELLED"));
        } catch (ReservationException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/tickets")
    public Collection<Ticket> getAllTickets() {
        return service.getAllTickets();
    }
}
