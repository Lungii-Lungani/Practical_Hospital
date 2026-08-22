package hospital.exceptions;

public class DuplicatePatientIdException extends Exception {

    public DuplicatePatientIdException(String message) {
        super(message);
    }
}