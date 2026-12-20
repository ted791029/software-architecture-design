package app.exception;

public class AuthenticationException extends RuntimeException {
    public AuthenticationException() {
        super("Can't authenticate who you are.");
    }
}
