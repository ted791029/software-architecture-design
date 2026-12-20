package app.exception;

public class DuplicateEmailException extends RuntimeException {
    public DuplicateEmailException() {
        super("Duplicate email");
    }
}
