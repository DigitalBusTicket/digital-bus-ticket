package busticket.model;

import busticket.exceptions.BusFullException;
import busticket.exceptions.InvalidInputException;
import busticket.exceptions.InvalidTicketException;
import busticket.payment.PaymentMethod;
import busticket.util.TimeFormat;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Collection;
import java.util.HashMap;
import java.util.Locale;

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
    private boolean arrivesNextDay;
    private double fare;
    private String status;
    private Seat[] seats;
    private HashMap<String, Ticket> tickets;
    private int ticketCounter;

    public Trip(String busCode, String origin, String destination, LocalDate date,
                LocalTime departure, LocalTime expectedArrival, double fare, int capacity) {
        this(busCode, origin, destination, date, departure, expectedArrival, false, fare, capacity);
    }

    public Trip(String busCode, String origin, String destination, LocalDate date,
                LocalTime departure, LocalTime expectedArrival, boolean arrivesNextDay,
                double fare, int capacity) {
        this(buildId(busCode, date, departure), busCode, origin, destination,
                date, departure, expectedArrival, arrivesNextDay, fare, "SCHEDULED", capacity);
    }

    public Trip(String id, String busCode, String origin, String destination, LocalDate date,
                LocalTime departure, LocalTime expectedArrival, double fare, String status, int capacity) {
        this(id, busCode, origin, destination, date, departure, expectedArrival, false, fare, status, capacity);
    }

    public Trip(String id, String busCode, String origin, String destination, LocalDate date,
                LocalTime departure, LocalTime expectedArrival, boolean arrivesNextDay,
                double fare, String status, int capacity) {
        this.id = id;
        this.busCode = (busCode == null) ? "" : busCode.trim().toUpperCase();
        this.origin = cleanCity(origin);
        this.destination = cleanCity(destination);
        this.date = date;
        this.departure = departure;
        this.expectedArrival = expectedArrival;
        this.arrivesNextDay = arrivesNextDay;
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

    public static String cleanText(String text) {
        if (text == null) {
            return "";
        }
        return text.trim().replaceAll("\\s+", " ");
    }

    public static String cleanCity(String city) {
        String cleaned = cleanText(city);
        if (cleaned.isEmpty()) {
            return "";
        }
        String[] words = cleaned.split(" ");
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < words.length; i++) {
            if (i > 0) {
                sb.append(' ');
            }
            String lower = words[i].toLowerCase(Locale.ENGLISH);
            sb.append(Character.toUpperCase(lower.charAt(0))).append(lower.substring(1));
        }
        return sb.toString();
    }

    private static String buildId(String busCode, LocalDate date, LocalTime departure) {
        String code = (busCode == null) ? "" : busCode.trim().toUpperCase();
        return "T" + code + "-" + date.format(ID_DATE_FORMAT) + "-" + departure.format(ID_TIME_FORMAT);
    }

    public static void validateSchedule(LocalTime departure, LocalTime arrival, boolean arrivesNextDay)
            throws InvalidInputException {
        if (departure == null || arrival == null) {
            throw new InvalidInputException("Departure and arrival times are required.");
        }
        if (!arrivesNextDay && !arrival.isAfter(departure)) {
            throw new InvalidInputException("Arrival must be after departure, or tick Arrives next day");
        }
    }

    public static boolean hasOverlap(Collection<Trip> existingTrips, String busCode,
                                     LocalDate date, LocalTime departure, LocalTime arrival,
                                     boolean arrivesNextDay) {
        if (existingTrips == null || busCode == null || date == null || departure == null || arrival == null) {
            return false;
        }
        String targetBus = busCode.trim().toUpperCase();
        LocalDateTime newStart = LocalDateTime.of(date, departure);
        LocalDateTime newEnd = LocalDateTime.of(arrivesNextDay ? date.plusDays(1) : date, arrival);

        for (Trip existing : existingTrips) {
            if ("CANCELLED".equals(existing.getStatus())) {
                continue;
            }
            if (!targetBus.equals(existing.getBusCode())) {
                continue;
            }
            LocalDateTime existingStart = existing.getDepartureDateTime();
            LocalDateTime existingEnd = existing.getArrivalDateTime();
            if (newStart.isBefore(existingEnd) && existingStart.isBefore(newEnd)) {
                return true;
            }
        }
        return false;
    }

    public boolean matchesSearch(String fromQuery, String toQuery, LocalDate selectedDate, LocalDateTime nowEat) {
        if (!"SCHEDULED".equals(status) || isFull()) {
            return false;
        }
        if (hasDeparted(nowEat)) {
            return false;
        }
        if (selectedDate != null && !date.isEqual(selectedDate)) {
            return false;
        }
        String cleanFrom = cleanText(fromQuery).toLowerCase(Locale.ENGLISH);
        String cleanTo = cleanText(toQuery).toLowerCase(Locale.ENGLISH);
        if (!cleanFrom.isEmpty() && !origin.toLowerCase(Locale.ENGLISH).contains(cleanFrom)) {
            return false;
        }
        if (!cleanTo.isEmpty() && !destination.toLowerCase(Locale.ENGLISH).contains(cleanTo)) {
            return false;
        }
        return true;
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

    public boolean isArrivesNextDay() {
        return arrivesNextDay;
    }

    public LocalDateTime getDepartureDateTime() {
        return LocalDateTime.of(date, departure);
    }

    public LocalDateTime getArrivalDateTime() {
        LocalDate arrivalDate = arrivesNextDay ? date.plusDays(1) : date;
        return LocalDateTime.of(arrivalDate, expectedArrival);
    }

    public boolean hasDeparted(LocalDateTime now) {
        return !getDepartureDateTime().isAfter(now);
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

    public Ticket findTicketByPhone(String phone) {
        String cleanPhone = cleanText(phone);
        if (cleanPhone.isEmpty()) {
            return null;
        }
        for (Ticket ticket : tickets.values()) {
            if (cleanPhone.equals(cleanText(ticket.getPassengerPhone()))) {
                return ticket;
            }
        }
        return null;
    }

    public Ticket sell(String name, String phone, PaymentMethod payment, String receiverTelebirr)
            throws BusFullException, InvalidInputException {
        if (isFull()) {
            throw new BusFullException("Bus " + busCode + " is full");
        }
        String cleanName = cleanText(name);
        if (cleanName.isEmpty()) {
            throw new InvalidInputException("Passenger name is required");
        }
        String cleanPhone = cleanText(phone);
        if (payment == null || !payment.pay(fare, cleanPhone, receiverTelebirr)) {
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
                cleanName,
                cleanPhone,
                fare,
                payment.getTransactionId(),
                "ACTIVE",
                TimeFormat.nowEat());

        chosenSeat.assign(reference);
        tickets.put(reference, ticket);
        return ticket;
    }

    public Ticket sell(String name, String phone, PaymentMethod payment, double receiverTelebirr)
            throws BusFullException, InvalidInputException {
        return sell(name, phone, payment, String.valueOf((long) receiverTelebirr));
    }

    public Ticket checkIn(String ref) throws InvalidTicketException {
        return checkIn(ref, TimeFormat.nowEat());
    }

    public Ticket checkIn(String ref, LocalDateTime now) throws InvalidTicketException {
        if ("FINISHED".equals(status)) {
            throw new InvalidTicketException("This trip is finished");
        }
        if (!"SCHEDULED".equals(status)) {
            throw new InvalidTicketException("This trip is not open for boarding");
        }

        LocalDateTime opensAt = getDepartureDateTime().minusHours(3);
        if (now != null && now.isBefore(opensAt)) {
            throw new InvalidTicketException(
                    "Check-in opens 3 hours before departure, at " + TimeFormat.time(opensAt.toLocalTime()));
        }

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

    public void cancel() throws InvalidInputException {
        if (!tickets.isEmpty()) {
            int count = tickets.size();
            String noun = (count == 1) ? "ticket" : "tickets";
            throw new InvalidInputException("This trip has " + count + " " + noun + " and cannot be cancelled");
        }
        if ("CANCELLED".equals(status)) {
            throw new InvalidInputException("Trip is already cancelled");
        }
        if ("FINISHED".equals(status)) {
            throw new InvalidInputException("Finished trip cannot be cancelled");
        }
        this.status = "CANCELLED";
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
