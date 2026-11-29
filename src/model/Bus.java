package model;

import exceptions.BusFullException;
import exceptions.InvalidBusCodeException;
import exceptions.InvalidTicketException;
import payment.PaymentMethod;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;

// Represents a bus, its seats, active trip tickets, and ticket sales history.
public class Bus {
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private String code;
    private String plate;
    private Route route;
    private double fare;
    private int capacity;
    private Seat[] seats;
    private HashMap<String, Ticket> tickets;
    private ArrayList<Ticket> allTickets;
    private int ticketCounter;

    public Bus(String code, String plate, Route route, double fare, int capacity) {
        this.code = code.trim().toUpperCase();
        this.plate = plate;
        this.route = route;
        this.fare = fare;
        this.capacity = capacity;
        this.seats = new Seat[capacity];
        // Seat number n is stored at array index n - 1.
        for (int i = 0; i < capacity; i++) {
            this.seats[i] = new Seat(i + 1);
        }
        this.tickets = new HashMap<>();
        this.allTickets = new ArrayList<>();
        this.ticketCounter = 0;
    }

    public String getCode() {
        return code;
    }

    public String getPlate() {
        return plate;
    }

    public Route getRoute() {
        return route;
    }

    public double getFare() {
        return fare;
    }

    public int getCapacity() {
        return capacity;
    }

    public Seat[] getSeats() {
        return seats;
    }

    public HashMap<String, Ticket> getTickets() {
        return tickets;
    }

    public ArrayList<Ticket> getAllTickets() {
        return allTickets;
    }

    public int getTicketCounter() {
        return ticketCounter;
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

    public Ticket sellTicket(String passengerId, String phone, PaymentMethod payment) throws BusFullException {
        if (isFull()) {
            throw new BusFullException("Bus " + code + " is full");
        }
        if (payment == null || !payment.pay(fare, phone)) {
            return null;
        }

        Seat chosenSeat = null;
        for (Seat seat : seats) {
            if (!seat.isTaken()) {
                chosenSeat = seat;
                break;
            }
        }
        if (chosenSeat == null) {
            throw new BusFullException("Bus " + code + " is full");
        }

        ticketCounter++;
        String reference = String.format("TKT-%s-%03d", code, ticketCounter);
        String now = LocalDateTime.now().format(DATE_FORMAT);
        Ticket ticket = new Ticket(reference, code, chosenSeat.getNumber(), passengerId, fare, "ACTIVE", now);

        chosenSeat.assign(reference);
        tickets.put(reference, ticket);
        allTickets.add(ticket);
        return ticket;
    }

    public Ticket verifyTicket(String ref) throws InvalidTicketException {
        String key = (ref == null) ? "" : ref.trim();
        Ticket ticket = tickets.get(key);
        if (ticket == null) {
            throw new InvalidTicketException("Ticket not found for this bus");
        }
        if (ticket.isUsed()) {
            throw new InvalidTicketException("Ticket already used");
        }
        ticket.markUsed();
        return ticket;
    }

    public void resetTrip() {
        for (Ticket ticket : tickets.values()) {
            ticket.markClosed();
        }
        tickets.clear();
        for (Seat seat : seats) {
            seat.free();
        }
    }

    public void restoreTicket(Ticket t) {
        allTickets.add(t);
        if (!"CLOSED".equals(t.getStatus())) {
            tickets.put(t.getReference(), t);
            int index = t.getSeatNumber() - 1;
            if (index >= 0 && index < seats.length) {
                seats[index].assign(t.getReference());
            }
        }
        // Keep ticketCounter above any loaded ticket number to prevent duplicate references.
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

    public static Bus find(HashMap<String, Bus> buses, String code) throws InvalidBusCodeException {
        String normalized = (code == null) ? "" : code.trim().toUpperCase();
        if (buses == null || !buses.containsKey(normalized)) {
            throw new InvalidBusCodeException("No bus with code " + normalized);
        }
        return buses.get(normalized);
    }
}
