import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

class ReservationException extends Exception {
    public ReservationException(String message) {
        super(message);
    }
}

enum TicketStatus {
    CONFIRMED, CANCELLED
}

class Passenger {
    private final String name;
    private final int age;
    private final String gender;

    public Passenger(String name, int age, String gender) {
        this.name = name;
        this.age = age;
        this.gender = gender;
    }

    public String getName() { return name; }
    public int getAge() { return age; }
    public String getGender() { return gender; }

    @Override
    public String toString() {
        return String.format("%s (%d/%s)", name, age, gender);
    }
}

abstract class Coach {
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

class SleeperCoach extends Coach {
    private static final double RESERVATION_CHARGE = 20.0;

    public SleeperCoach(String coachNumber, int totalSeats) {
        super(coachNumber, totalSeats, 0.65);
    }

    @Override
    public String getCoachType() { return "Sleeper Class (SL)"; }

    @Override
    public double calculateFare(double distanceKm, boolean isSeniorCitizen) {
        double rawFare = (distanceKm * baseFarePerKm) + RESERVATION_CHARGE;
        return isSeniorCitizen ? rawFare * 0.80 : rawFare;
    }

    @Override
    public double calculateRefundAmount(double paidAmount, long hoursBeforeDeparture) {
        if (hoursBeforeDeparture < 0) return 0.0;
        if (hoursBeforeDeparture >= 48) return Math.max(0, paidAmount - 60.0);
        if (hoursBeforeDeparture >= 12) return paidAmount * 0.75;
        if (hoursBeforeDeparture >= 4) return paidAmount * 0.50;
        return 0.0;
    }
}

class AC3Tier extends Coach {
    private static final double RESERVATION_CHARGE = 40.0;
    private static final double GST_RATE = 0.05;

    public AC3Tier(String coachNumber, int totalSeats) {
        super(coachNumber, totalSeats, 1.45);
    }

    @Override
    public String getCoachType() { return "AC 3-Tier (3A)"; }

    @Override
    public double calculateFare(double distanceKm, boolean isSeniorCitizen) {
        double base = (distanceKm * baseFarePerKm) + RESERVATION_CHARGE;
        if (isSeniorCitizen) base *= 0.85;
        return base * (1 + GST_RATE);
    }

    @Override
    public double calculateRefundAmount(double paidAmount, long hoursBeforeDeparture) {
        if (hoursBeforeDeparture < 0) return 0.0;
        if (hoursBeforeDeparture >= 48) return Math.max(0, paidAmount - 180.0);
        if (hoursBeforeDeparture >= 12) return paidAmount * 0.70;
        if (hoursBeforeDeparture >= 4) return paidAmount * 0.40;
        return 0.0;
    }
}

class ChairCar extends Coach {
    private static final double RESERVATION_CHARGE = 30.0;
    private static final double GST_RATE = 0.05;

    public ChairCar(String coachNumber, int totalSeats) {
        super(coachNumber, totalSeats, 1.10);
    }

    @Override
    public String getCoachType() { return "AC Chair Car (CC)"; }

    @Override
    public double calculateFare(double distanceKm, boolean isSeniorCitizen) {
        double base = (distanceKm * baseFarePerKm) + RESERVATION_CHARGE;
        if (isSeniorCitizen) base *= 0.85;
        return base * (1 + GST_RATE);
    }

    @Override
    public double calculateRefundAmount(double paidAmount, long hoursBeforeDeparture) {
        if (hoursBeforeDeparture < 0) return 0.0;
        if (hoursBeforeDeparture >= 24) return Math.max(0, paidAmount - 120.0);
        if (hoursBeforeDeparture >= 6) return paidAmount * 0.65;
        if (hoursBeforeDeparture >= 2) return paidAmount * 0.30;
        return 0.0;
    }
}

class Ticket {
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
    public TicketStatus getStatus() { return status; }
    public Coach getCoach() { return coach; }
    public int getSeatNumber() { return seatNumber; }
    public double getFarePaid() { return farePaid; }
    public LocalDateTime getDepartureTime() { return departureTime; }

    public void cancel(double refundAmount) {
        this.status = TicketStatus.CANCELLED;
        this.refundIssued = Math.round(refundAmount * 100.0) / 100.0;
    }

    @Override
    public String toString() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd-MMM-yyyy HH:mm");
        String baseInfo = String.format(
            "[%s] %-18s | Route: %-22s | Dep: %s | %s (%s - Seat %d) | Paid: ₹%.2f | Status: %s",
            pnr, passenger, routeName, departureTime.format(fmt),
            coach.getCoachType(), coach.getCoachNumber(), seatNumber, farePaid, status
        );
        if (status == TicketStatus.CANCELLED) {
            baseInfo += String.format(" | Refunded: ₹%.2f", refundIssued);
        }
        return baseInfo;
    }
}

class ReservationSystem {
    private final String serviceName;
    private final String route;
    private final double distanceKm;
    private final LocalDateTime departureTime;
    private final Map<String, Coach> coaches = new LinkedHashMap<>();
    private final Map<String, Ticket> tickets = new LinkedHashMap<>();

    public ReservationSystem(String serviceName, String route, double distanceKm, LocalDateTime departureTime) {
        this.serviceName = serviceName;
        this.route = route;
        this.distanceKm = distanceKm;
        this.departureTime = departureTime;
    }

    public void addCoach(Coach coach) {
        coaches.put(coach.getCoachNumber(), coach);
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

    public void printCoachStatus() {
        System.out.println("\n--- Coach Availability for " + serviceName + " (" + route + ") ---");
        for (Coach c : coaches.values()) {
            System.out.printf("Coach %-4s | %-20s | Available Seats: %d%n",
                    c.getCoachNumber(), c.getCoachType(), c.getAvailableSeatsCount());
        }
    }

    public void printAllTickets() {
        System.out.println("\n--- Reservation Chart ---");
        tickets.values().forEach(System.out::println);
    }
}

public class TrainReservationSystem {
    public static void main(String[] args) {
        LocalDateTime now = LocalDateTime.of(2026, 12, 7, 10, 0);
        LocalDateTime departure = now.plusHours(72);

        ReservationSystem express = new ReservationSystem(
                "12627 Karnataka Express", "Chennai -> Bengaluru", 362.0, departure
        );

        express.addCoach(new SleeperCoach("S1", 72));
        express.addCoach(new AC3Tier("B1", 64));
        express.addCoach(new ChairCar("C1", 78));

        try {
            Ticket t1 = express.bookTicket(new Passenger("Hareesh Kumar", 21, "M"), "S1", 15);
            Ticket t2 = express.bookTicket(new Passenger("Meenakshi Sundaram", 65, "F"), "B1", 4);
            Ticket t3 = express.bookTicket(new Passenger("Arjun Nair", 29, "M"), "C1", null);

            express.printCoachStatus();
            express.printAllTickets();

            System.out.println("\n--- Processing Dynamic Cancellations ---");
            double refund1 = express.cancelTicket(t1.getPnr(), departure.minusHours(60));
            System.out.printf("Cancelled %s (60 hrs prior) -> Refund Issued: ₹%.2f%n", t1.getPnr(), refund1);

            double refund2 = express.cancelTicket(t2.getPnr(), departure.minusHours(18));
            System.out.printf("Cancelled %s (18 hrs prior) -> Refund Issued: ₹%.2f%n", t2.getPnr(), refund2);

            double refund3 = express.cancelTicket(t3.getPnr(), departure.minusHours(3));
            System.out.printf("Cancelled %s (3 hrs prior)  -> Refund Issued: ₹%.2f%n", t3.getPnr(), refund3);

            express.printCoachStatus();
            express.printAllTickets();
        } catch (ReservationException e) {
            System.out.println("Reservation Alert: " + e.getMessage());
        }
    }
}
