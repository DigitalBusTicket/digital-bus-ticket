package exceptions;

// Exception thrown when a requested bus code does not exist.
public class InvalidBusCodeException extends Exception {
    public InvalidBusCodeException(String message) {
        super(message);
    }
}
