package busticket.model;

import java.time.LocalDateTime;

// Represents a booked intercity bus ticket for a scheduled trip.
public class Ticket {
    private String reference;
    private String tripId;
    private int seatNumber;
    private String passengerName;
    private String passengerPhone;
    private double amount;
    private String paymentTxnId;
    private String status;
    private LocalDateTime bookedAt;

    public Ticket(String reference, String tripId, int seatNumber, String passengerName,
                  String passengerPhone, double amount, String paymentTxnId,
                  String status, LocalDateTime bookedAt) {
        this.reference = reference;
        this.tripId = tripId;
        this.seatNumber = seatNumber;
        this.passengerName = passengerName;
        this.passengerPhone = passengerPhone;
        this.amount = amount;
        this.paymentTxnId = paymentTxnId;
        this.status = status;
        this.bookedAt = bookedAt;
    }

    public String getReference() {
        return reference;
    }

    public String getTripId() {
        return tripId;
    }

    public int getSeatNumber() {
        return seatNumber;
    }

    public String getPassengerName() {
        return passengerName;
    }

    public String getPassengerPhone() {
        return passengerPhone;
    }

    public double getAmount() {
        return amount;
    }

    public String getPaymentTxnId() {
        return paymentTxnId;
    }

    public String getStatus() {
        return status;
    }

    public LocalDateTime getBookedAt() {
        return bookedAt;
    }

    public boolean isBoarded() {
        return "BOARDED".equals(status);
    }

    public void markBoarded() {
        this.status = "BOARDED";
    }
}
