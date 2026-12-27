package busticket.model;

// Represents a single numbered seat on a trip.
public class Seat {
    private int number;
    private boolean taken;
    private String ticketRef;

    public Seat(int number) {
        this.number = number;
        this.taken = false;
        this.ticketRef = null;
    }

    public void assign(String ticketRef) {
        this.taken = true;
        this.ticketRef = ticketRef;
    }

    public void free() {
        this.taken = false;
        this.ticketRef = null;
    }

    public int getNumber() {
        return number;
    }

    public boolean isTaken() {
        return taken;
    }

    public String getTicketRef() {
        return ticketRef;
    }
}
