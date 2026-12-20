package app.exceptionhandle;

import app.exception.ForbiddenException;
import framework.core.ExceptionResponseHandler;
import framework.core.annotation.meta.ExceptionHandler;
import framework.core.http.HTTPResponse;

@ExceptionHandler
public class ForbiddenHandler extends ExceptionResponseHandler {
    public ForbiddenHandler() {
        super("403");
        add(ForbiddenException.class);
    }

    @Override
    protected HTTPResponse handling(Exception e) {
        return buildResponse(e);
    }
}
