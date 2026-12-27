package busticket.model;

import busticket.exceptions.BusFullException;
import busticket.exceptions.InvalidInputException;
import busticket.exceptions.InvalidTicketException;
import busticket.payment.PaymentMethod;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;

// Represents a scheduled intercity trip with seats, tickets, and boarding state.
public class Trip {
    private static final DateTimeFormatter ID_DATE_FORMAT = DateTimeFormatter.ofPattern("yyyyMMdd");
    private static final DateTimeFormatter ID_TIME_FORMAT = DateTimeFormatter.ofPattern("HHmm");
    private static final DateTimeFormatter REF_DATE_FORMAT = DateTimeFormatter.ofPattern("ddMMyy");

    private String id;
    private String busCode;
    private String origin;
    private String destination;
    private LocalDate date;
    private LocalTime departure;
    private LocalTime expectedArrival;
    private double fare;
    private String status;
    private Seat[] seats;
    private HashMap<String, Ticket> tickets;
    private int ticketCounter;

    public Trip(String busCode, String origin, String destination, LocalDate date,
                LocalTime departure, LocalTime expectedArrival, double fare, int capacity) {
        this(buildId(busCode, date, departure), busCode, origin, destination,
                date, departure, expectedArrival, fare, "SCHEDULED", capacity);
    }

    public Trip(String id, String busCode, String origin, String destination, LocalDate date,
                LocalTime departure, LocalTime expectedArrival, double fare, String status, int capacity) {
        this.id = id;
        this.busCode = (busCode == null) ? "" : busCode.trim().toUpperCase();
        this.origin = origin;
        this.destination = destination;
        this.date = date;
        this.departure = departure;
        this.expectedArrival = expectedArrival;
        this.fare = fare;
        this.status = status;
        this.seats = new Seat[capacity];
        // Seat number n is stored at array index n - 1.
        for (int i = 0; i < capacity; i++) {
            this.seats[i] = new Seat(i + 1);
        }
        this.tickets = new HashMap<>();
        this.ticketCounter = 0;
    }

    private static String buildId(String busCode, LocalDate date, LocalTime departure) {
        String code = (busCode == null) ? "" : busCode.trim().toUpperCase();
        return "T" + code + "-" + date.format(ID_DATE_FORMAT) + "-" + departure.format(ID_TIME_FORMAT);
    }

    public String getId() {
        return id;
    }

    public String getBusCode() {
        return busCode;
    }

    public String getOrigin() {
        return origin;
    }

    public String getDestination() {
        return destination;
    }

    public LocalDate getDate() {
        return date;
    }

    public LocalTime getDeparture() {
        return departure;
    }

    public LocalTime getExpectedArrival() {
        return expectedArrival;
    }

    public double getFare() {
        return fare;
    }

    public String getStatus() {
        return status;
    }

    public Seat[] getSeats() {
        return seats;
    }

    public HashMap<String, Ticket> getTickets() {
        return tickets;
    }

    public int getTicketCounter() {
        return ticketCounter;
    }

    public int getCapacity() {
        return seats.length;
    }

    public int getFreeSeats() {
        int free = 0;
        for (Seat seat : seats) {
            if (!seat.isTaken()) {
                free++;
            }
        }
        return free;
    }

    public boolean isFull() {
        return getFreeSeats() == 0;
    }

    public Ticket sell(String name, String phone, PaymentMethod payment, String receiverTelebirr)
            throws BusFullException, InvalidInputException {
        if (isFull()) {
            throw new BusFullException("Bus " + busCode + " is full");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new InvalidInputException("Passenger name is required");
        }
        String trimmedPhone = (phone == null) ? "" : phone.trim();
        if (payment == null || !payment.pay(fare, trimmedPhone, receiverTelebirr)) {
            throw new InvalidInputException("Payment failed");
        }

        Seat chosenSeat = null;
        for (Seat seat : seats) {
            if (!seat.isTaken()) {
                chosenSeat = seat;
                break;
            }
        }
        if (chosenSeat == null) {
            throw new BusFullException("Bus " + busCode + " is full");
        }

        ticketCounter++;
        String reference = String.format("TKT-%s-%s-%03d",
                busCode, date.format(REF_DATE_FORMAT), ticketCounter);
        Ticket ticket = new Ticket(
                reference,
                id,
                chosenSeat.getNumber(),
                name.trim(),
                trimmedPhone,
                fare,
                payment.getTransactionId(),
                "ACTIVE",
                LocalDateTime.now());

        chosenSeat.assign(reference);
        tickets.put(reference, ticket);
        return ticket;
    }

    public Ticket sell(String name, String phone, PaymentMethod payment, double receiverTelebirr)
            throws BusFullException, InvalidInputException {
        return sell(name, phone, payment, String.valueOf((long) receiverTelebirr));
    }

    public Ticket checkIn(String ref) throws InvalidTicketException {
        String key = (ref == null) ? "" : ref.trim();
        Ticket ticket = tickets.get(key);
        if (ticket == null) {
            throw new InvalidTicketException("Ticket not found for this trip");
        }
        if (ticket.isBoarded()) {
            throw new InvalidTicketException("Ticket already used");
        }
        ticket.markBoarded();
        return ticket;
    }

    public int getBoardedCount() {
        int boarded = 0;
        for (Ticket ticket : tickets.values()) {
            if (ticket.isBoarded()) {
                boarded++;
            }
        }
        return boarded;
    }

    public void finish() {
        this.status = "FINISHED";
    }

    public void restoreTicket(Ticket t) {
        if (t == null) {
            return;
        }
        tickets.put(t.getReference(), t);
        int index = t.getSeatNumber() - 1;
        if (index >= 0 && index < seats.length) {
            seats[index].assign(t.getReference());
        }
        // Keep ticketCounter at or above any restored ticket number to prevent collisions.
        String ref = t.getReference();
        if (ref != null) {
            int lastDash = ref.lastIndexOf('-');
            if (lastDash >= 0 && lastDash + 1 < ref.length()) {
                try {
                    int num = Integer.parseInt(ref.substring(lastDash + 1));
                    if (num > ticketCounter) {
                        ticketCounter = num;
                    }
                } catch (NumberFormatException ignored) {
                }
            }
        }
    }
}
