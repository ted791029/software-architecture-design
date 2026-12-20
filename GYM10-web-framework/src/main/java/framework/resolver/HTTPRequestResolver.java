package framework.resolver;

import framework.core.http.HTTPRequest;
import framework.core.router.ArgumentResolver;
import framework.core.router.TypeConverter;

import java.lang.reflect.Parameter;


public class HTTPRequestResolver extends ArgumentResolver {
    public HTTPRequestResolver() {
        this(null, null);
    }

    public HTTPRequestResolver(TypeConverter typeConverter, ArgumentResolver next) {
        super(null, typeConverter, next);
    }

    @Override
    protected boolean match(Parameter parameter, HTTPRequest request) {
        return HTTPRequest.class.isAssignableFrom(parameter.getType());
    }

    @Override
    protected Object handling(Parameter parameter, HTTPRequest request) {
        return request;
    }
}
