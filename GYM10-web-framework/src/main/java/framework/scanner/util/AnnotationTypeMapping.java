package framework.scanner.util;

import java.lang.annotation.Annotation;
import java.lang.reflect.Method;

/**
 * meta 註解鏈上的一層。由 {@link AnnotationTypeMappings} 在「某個註解類別第一次被用到時」建立，
 * 之後不論該註解被標註在多少個類別上都共用同一份，不會重算。
 */
public final class AnnotationTypeMapping {
    private final AnnotationTypeMapping parent;
    private final Class<? extends Annotation> annotationType;
    private final Annotation annotation;
    private final Method[] attributes;

    AnnotationTypeMapping(AnnotationTypeMapping parent,
                          Class<? extends Annotation> annotationType,
                          Annotation annotation) {
        this.parent = parent;
        this.annotationType = annotationType;
        this.annotation = annotation;
        this.attributes = annotationType.getDeclaredMethods();
    }

    /**
     * 宣告了本層註解的那一層，root 為 null。parent 比自己更靠近使用者實際標註的位置，
     * 因此「由 parent 往回走到 root」就是由內層 meta 走向外層組合註解。
     */
    public AnnotationTypeMapping getParent() {
        return parent;
    }

    public Class<? extends Annotation> getAnnotationType() {
        return annotationType;
    }

    /**
     * 本層 meta 註解的實例，例如 {@code @GetMapping} 上宣告的 {@code @RequestMapping(method = GET)}。
     * root 沒有實例，其實例來自被標註的 element，查找當下才會給。
     */
    public Annotation getAnnotation() {
        return annotation;
    }

    public Method[] getAttributes() {
        return attributes;
    }

    /**
     * 自己是否位於 other 的 meta 鏈之下，也就是 other 能不能沿著組合關係走到自己。
     */
    boolean isMetaOf(AnnotationTypeMapping other) {
        for (AnnotationTypeMapping current = parent; current != null; current = current.parent) {
            if (current == other) {
                return true;
            }
        }
        return false;
    }
}
