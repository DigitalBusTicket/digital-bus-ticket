package exceptions;

// Exception thrown when a ticket reference is invalid or already used.
public class InvalidTicketException extends Exception {
    public InvalidTicketException(String message) {
        super(message);
    }
}
