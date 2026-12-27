package busticket.exceptions;

// Thrown when creating a bus or user with a duplicate identifier.
public class DuplicateException extends Exception {
    public DuplicateException(String message) {
        super(message);
    }
}
