package model;

// Represents an issued bus ticket and its lifecycle status.
public class Ticket {
    private String reference;
    private String busCode;
    private int seatNumber;
    private String passengerId;
    private double amount;
    private String status;
    private String dateTime;

    public Ticket(String reference, String busCode, int seatNumber, String passengerId,
                  double amount, String status, String dateTime) {
        this.reference = reference;
        this.busCode = busCode;
        this.seatNumber = seatNumber;
        this.passengerId = passengerId;
        this.amount = amount;
        this.status = status;
        this.dateTime = dateTime;
    }

    public String getReference() {
        return reference;
    }

    public String getBusCode() {
        return busCode;
    }

    public int getSeatNumber() {
        return seatNumber;
    }

    public String getPassengerId() {
        return passengerId;
    }

    public double getAmount() {
        return amount;
    }

    public String getStatus() {
        return status;
    }

    public String getDateTime() {
        return dateTime;
    }

    public boolean isUsed() {
        return "USED".equals(status);
    }

    public void markUsed() {
        this.status = "USED";
    }

    public void markClosed() {
        this.status = "CLOSED";
    }

    @Override
    public String toString() {
        return String.format(
                "Ticket: %s | Bus: %s | Seat: %d | Amount: %.2f | Date: %s",
                reference, busCode, seatNumber, amount, dateTime);
    }
}
