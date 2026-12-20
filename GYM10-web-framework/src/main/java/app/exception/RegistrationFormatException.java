package app.exception;

public class RegistrationFormatException extends RuntimeException {
    public RegistrationFormatException() {
        super("Registration's format incorrect.");
    }
}
