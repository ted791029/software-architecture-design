package framework.resolver;

import framework.core.annotation.meta.RequestParam;
import framework.core.http.HTTPRequest;
import framework.core.router.ArgumentResolver;
import framework.core.router.TypeConverter;

import java.lang.reflect.Parameter;

public class RequestParamResolver extends ArgumentResolver {
    public RequestParamResolver() {
        this(null, null);
    }

    public RequestParamResolver(TypeConverter typeConverter, ArgumentResolver next) {
        super(RequestParam.class, typeConverter, next);
    }

    
    @Override
    protected Object handling(Parameter parameter, HTTPRequest request) {
        RequestParam requestParam = parameter.getAnnotation(RequestParam.class);
        String name = firstNonEmpty(requestParam.value(), parameter.getName());
        String value = request.getQueryParameter(name);
        if (value == null && requestParam.required()) {
            throw new IllegalArgumentException("Missing required query parameter \"" + name + "\"");
        }
        return convert(value, parameter.getType(), name);
    }
}
