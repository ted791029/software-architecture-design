package framework.scanner.util;

import java.lang.annotation.Annotation;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;


public final class AnnotationTypeMappingsCache {
    private final Map<Class<? extends Annotation>, AnnotationTypeMappings> cache = new ConcurrentHashMap<>();

    
    AnnotationTypeMappings get(Class<? extends Annotation> annotationType) {
        return cache.computeIfAbsent(annotationType, AnnotationTypeMappings::new);
    }
}
