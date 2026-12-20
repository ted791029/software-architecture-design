package framework.exceptionhandle;

import framework.core.ExceptionResponseHandler;
import framework.core.http.HTTPResponse;
import framework.core.exception.RouteNotFoundException;

public class NotFoundHandler extends ExceptionResponseHandler {
    public NotFoundHandler() {
        this(null);
    }

    public NotFoundHandler(ExceptionResponseHandler next) {
        super("404", next);
        add(RouteNotFoundException.class);
    }

    @Override
    protected HTTPResponse handling(Exception e) {
        return buildResponse(e);
    }
}
