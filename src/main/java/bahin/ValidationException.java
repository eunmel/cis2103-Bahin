package bahin;

/**
 * Thrown when the user (or the program) gives Bahin bad data, such as a blank
 * name or a negative amount. The console menu catches it and shows the message
 * instead of crashing.
 */
public class ValidationException extends IllegalArgumentException {

    public ValidationException(String message) {
        super(message);
    }
}
