package busticket.exceptions;

// Thrown when attempting to book a seat on a full trip.
public class BusFullException extends Exception {
    public BusFullException(String message) {
        super(message);
    }
}
