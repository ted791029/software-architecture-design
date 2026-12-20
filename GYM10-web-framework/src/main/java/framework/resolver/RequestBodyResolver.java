package framework.resolver;

import framework.core.annotation.meta.RequestBody;
import framework.core.http.HTTPRequest;
import framework.core.router.ArgumentResolver;
import framework.core.router.TypeConverter;

import java.lang.reflect.Parameter;


public class RequestBodyResolver extends ArgumentResolver {
    public RequestBodyResolver() {
        this(null, null);
    }

    public RequestBodyResolver(TypeConverter typeConverter, ArgumentResolver next) {
        super(RequestBody.class, typeConverter, next);
    }

    @Override
    protected Object handling(Parameter parameter, HTTPRequest request) {
        return request.readBodyAsObject(parameter.getType());
    }
}
