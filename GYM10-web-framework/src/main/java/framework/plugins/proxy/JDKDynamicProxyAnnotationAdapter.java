package framework.plugins.proxy;

import java.lang.annotation.Annotation;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;

import framework.scanner.util.AnnotationProxy;
import framework.scanner.util.AnnotationTypeMapping;
import framework.scanner.util.MergedAnnotation;

public class JDKDynamicProxyAnnotationAdapter extends JDKDynamicProxyAdapter implements AnnotationProxy{

    @Override
    public Object create(MergedAnnotation<?> merged, AnnotationTypeMapping mapping) {
        Class<? extends Annotation> type = mapping.getAnnotationType();
        return create(type, new AnnotationResolvingHandler(merged, mapping));
    }

    private static class AnnotationResolvingHandler implements InvocationHandler {
        private final MergedAnnotation<?> merged;
        private final AnnotationTypeMapping mapping;

        private AnnotationResolvingHandler(MergedAnnotation<?> merged, AnnotationTypeMapping mapping) {
            this.merged = merged;
            this.mapping = mapping;
        }

        @Override
        public Object invoke(Object proxy, Method method, Object[] args) {
            if (method.getDeclaringClass() == Object.class) {
                return merged.invokeObjectMethod(proxy, method, args);
            }
            if ("annotationType".equals(method.getName()) && method.getParameterCount() == 0) {
                return mapping.getAnnotationType();
            }
            return merged.getValue(method);
        }
    }
}
