package framework.resolver;

import framework.core.annotation.meta.PathVariable;
import framework.core.http.HTTPRequest;
import framework.core.router.ArgumentResolver;
import framework.core.router.TypeConverter;

import java.lang.reflect.Parameter;

public class PathVariableResolver extends ArgumentResolver {
    public PathVariableResolver() {
        this(null, null);
    }

    public PathVariableResolver(TypeConverter typeConverter, ArgumentResolver next) {
        super(PathVariable.class, typeConverter, next);
    }

    @Override
    protected Object handling(Parameter parameter, HTTPRequest request) {
        PathVariable pathVariable = parameter.getAnnotation(PathVariable.class);
        String name = firstNonEmpty(pathVariable.value(), parameter.getName());
        return convert(request.getPathVariable(name), parameter.getType(), name);
    }
}
