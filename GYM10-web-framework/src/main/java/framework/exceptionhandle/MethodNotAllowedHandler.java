package framework.exceptionhandle;

import framework.core.ExceptionResponseHandler;
import framework.core.http.HTTPResponse;
import framework.core.exception.MethodNotAllowedException;

public class MethodNotAllowedHandler extends ExceptionResponseHandler {
    public MethodNotAllowedHandler() {
        this(null);
    }

    public MethodNotAllowedHandler(ExceptionResponseHandler next) {
        super("405", next);
        add(MethodNotAllowedException.class);
    }

    @Override
    protected HTTPResponse handling(Exception e) {
        return buildResponse(e);
    }
}
