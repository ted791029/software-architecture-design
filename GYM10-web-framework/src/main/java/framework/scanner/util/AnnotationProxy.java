package framework.scanner.util;

public interface AnnotationProxy {

    Object create(MergedAnnotation<?> merged, AnnotationTypeMapping mapping);

    void validateProxyable(Class<?> clazz);
}
