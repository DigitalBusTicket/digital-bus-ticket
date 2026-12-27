package busticket.exceptions;

// Thrown when a ticket reference is missing or already boarded.
public class InvalidTicketException extends Exception {
    public InvalidTicketException(String message) {
        super(message);
    }
}
