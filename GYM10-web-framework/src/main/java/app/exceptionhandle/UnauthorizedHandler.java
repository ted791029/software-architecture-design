package app.exceptionhandle;

import app.exception.AuthenticationException;
import framework.core.ExceptionResponseHandler;
import framework.core.annotation.meta.ExceptionHandler;
import framework.core.http.HTTPResponse;

@ExceptionHandler
public class UnauthorizedHandler extends ExceptionResponseHandler {
    public UnauthorizedHandler() {
        super("401");
        add(AuthenticationException.class);
    }

    @Override
    protected HTTPResponse handling(Exception e) {
        return buildResponse(e);
    }
}
