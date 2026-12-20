package app.exceptionhandle;

import app.exception.DuplicateEmailException;
import app.exception.InvalidCredentialsException;
import app.exception.LoginFormatException;
import app.exception.NameFormatException;
import app.exception.RegistrationFormatException;
import framework.core.ExceptionResponseHandler;
import framework.core.annotation.meta.ExceptionHandler;
import framework.core.http.HTTPResponse;

@ExceptionHandler
public class BadRequestHandler extends ExceptionResponseHandler {
    public BadRequestHandler() {
        super("400");
        add(RegistrationFormatException.class);
        add(LoginFormatException.class);
        add(NameFormatException.class);
        add(InvalidCredentialsException.class);
        add(DuplicateEmailException.class);
    }

    @Override
    protected HTTPResponse handling(Exception e) {
        return buildResponse(e);
    }
}
