package framework.resolver;

import framework.core.annotation.meta.RequestHeader;
import framework.core.http.HTTPRequest;
import framework.core.router.ArgumentResolver;
import framework.core.router.TypeConverter;

import java.lang.reflect.Parameter;

public class RequestHeaderResolver extends ArgumentResolver {
    public RequestHeaderResolver() {
        this(null, null);
    }

    public RequestHeaderResolver(TypeConverter typeConverter, ArgumentResolver next) {
        super(RequestHeader.class, typeConverter, next);
    }

    @Override
    protected Object handling(Parameter parameter, HTTPRequest request) {
        RequestHeader requestHeader = parameter.getAnnotation(RequestHeader.class);
        String name = firstNonEmpty(requestHeader.value(), parameter.getName());
        return convert(request.getHeader(name), parameter.getType(), name);
    }
}
