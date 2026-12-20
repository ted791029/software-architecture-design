package framework.core.router;

import framework.core.http.HTTPRequest;

import java.lang.annotation.Annotation;
import java.lang.reflect.Executable;
import java.lang.reflect.Parameter;


public abstract class ArgumentResolver {
    private final Class<? extends Annotation> targetAnnotationClass;
    private TypeConverter typeConverter;
    private ArgumentResolver next;

    protected ArgumentResolver(Class<? extends Annotation> targetAnnotationClass, TypeConverter typeConverter) {
        this(targetAnnotationClass, typeConverter, null);
    }

    protected ArgumentResolver(Class<? extends Annotation> targetAnnotationClass, TypeConverter typeConverter,
                               ArgumentResolver next) {
        this.targetAnnotationClass = targetAnnotationClass;
        this.typeConverter = typeConverter;
        this.next = next;
    }

    
    public void add(ArgumentResolver resolver) {
        if (resolver == null) {
            return;
        }
        ArgumentResolver tail = last();
        if (tail == resolver) {
            return;
        }
        tail.next = resolver;
    }

    public ArgumentResolver last() {
        ArgumentResolver current = this;
        while (current.next != null) {
            current = current.next;
        }
        return current;
    }

    
    public Object handle(Parameter parameter, HTTPRequest request) {
        if (match(parameter, request)) {
            return handling(parameter, request);
        }
        if (next != null) {
            return next.handle(parameter, request);
        }
        throw new IllegalStateException(
                "Cannot resolve parameter \"" + parameter.getName() + "\" of " + declaringName(parameter));
    }

    protected boolean match(Parameter parameter, HTTPRequest request) {
        return targetAnnotationClass != null && parameter.getAnnotation(targetAnnotationClass) != null;
    }

    protected abstract Object handling(Parameter parameter, HTTPRequest request);

    
    protected Object convert(String value, Class<?> type, String name) {
        if (value == null) {
            if (type.isPrimitive()) {
                throw new IllegalArgumentException("Missing value \"" + name + "\" for primitive " + type.getName());
            }
            return null;
        }
        try {
            return typeConverter.handle(value, type);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    "Cannot convert \"" + name + "\"=\"" + value + "\" to " + type.getName(), e);
        }
    }

    protected static String firstNonEmpty(String value, String fallback) {
        return value == null || value.isBlank() ? fallback : value;
    }

    private static String declaringName(Parameter parameter) {
        Executable executable = parameter.getDeclaringExecutable();
        return executable.getDeclaringClass().getName() + "#" + executable.getName();
    }

    public ArgumentResolver getNext() {
        return next;
    }

    public void setTypeConverter(TypeConverter typeConverter) {
        this.typeConverter = typeConverter;
    }
}
