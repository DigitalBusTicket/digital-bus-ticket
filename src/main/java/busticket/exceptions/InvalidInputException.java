package busticket.exceptions;

// Thrown when user input or payment validation fails.
public class InvalidInputException extends Exception {
    public InvalidInputException(String message) {
        super(message);
    }
}
