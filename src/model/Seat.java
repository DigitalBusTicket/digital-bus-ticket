package model;

// Represents a single numbered seat on a bus.
public class Seat {
    private int number;
    private boolean taken;
    private String ticketRef;

    public Seat(int number) {
        this.number = number;
        this.taken = false;
        this.ticketRef = null;
    }

    public void assign(String ref) {
        this.taken = true;
        this.ticketRef = ref;
    }

    public void free() {
        this.taken = false;
        this.ticketRef = null;
    }

    public boolean isTaken() {
        return taken;
    }

    public int getNumber() {
        return number;
    }

    public String getTicketRef() {
        return ticketRef;
    }
}
