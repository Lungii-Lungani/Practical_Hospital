package hospital.exceptions;

public class BedNotAvailableException extends Exception {

    public BedNotAvailableException(String message) {
        super(message);
    }
}