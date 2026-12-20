package app.exception;

public class LoginFormatException extends RuntimeException {
    public LoginFormatException() {
        super("Login's format incorrect.");
    }
}
