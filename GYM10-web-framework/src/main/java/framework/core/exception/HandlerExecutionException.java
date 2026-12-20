package framework.core.exception;

public class HandlerExecutionException extends RuntimeException {
    public HandlerExecutionException(String message) {
        super(message);
    }

    public HandlerExecutionException(String message, Throwable cause) {
        super(message, cause);
    }
}
