package framework.scanner.util;

import java.lang.annotation.Annotation;
import java.lang.reflect.AnnotatedElement;

/**
 * 註解查找的進入點：從 element 直接宣告的註解出發，沿各自的 meta 鏈尋找目標註解。
 * meta 鏈的形狀由 {@link AnnotationTypeMappingsCache} 保管，此處只負責「這個 element 標了什麼」。
 */
public final class MergedAnnotations {
    private final AnnotatedElement element;
    private final AnnotationTypeMappingsCache cache;
    private final AnnotationProxy proxy;

    public MergedAnnotations(AnnotatedElement element, AnnotationTypeMappingsCache cache, AnnotationProxy proxy) {
        this.element = element;
        this.cache = cache;
        this.proxy = proxy;
    }

    public <A extends Annotation> MergedAnnotation<A> get(Class<A> annotationType) {
        for (Annotation declared : element.getDeclaredAnnotations()) {
            if (AnnotationTypeMappings.isJdkAnnotation(declared.annotationType())) {
                continue;
            }
            AnnotationTypeMappings mappings = cache.get(declared.annotationType());
            AnnotationTypeMapping mapping = mappings.get(annotationType);
            if (mapping != null) {
                return new MergedAnnotation<>(mappings, declared, mapping, proxy);
            }
        }
        return null;
    }
}
