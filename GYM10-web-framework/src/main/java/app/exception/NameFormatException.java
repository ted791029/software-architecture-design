package app.exception;

public class NameFormatException extends RuntimeException {
    public NameFormatException() {
        super("Name's format invalid.");
    }
}
