package exceptions;

// Exception thrown when attempting to sell a ticket on a bus with no free seats.
public class BusFullException extends Exception {
    public BusFullException(String message) {
        super(message);
    }
}
