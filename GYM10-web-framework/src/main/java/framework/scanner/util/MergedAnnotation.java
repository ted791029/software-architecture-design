package framework.scanner.util;

import java.lang.annotation.Annotation;
import java.lang.reflect.Method;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 某個 meta 註解在特定標註處的合併視圖。
 * 屬性值不預先攤平成一張表，而是查詢當下才沿 {@link AnnotationTypeMappings} 算好的別名關係回推來源。
 */
public final class MergedAnnotation<A extends Annotation> {
    private final AnnotationTypeMappings mappings;
    private final Annotation rootAnnotation;
    private final AnnotationTypeMapping mapping;
    private final AnnotationProxy proxy;

    MergedAnnotation(AnnotationTypeMappings mappings, Annotation rootAnnotation, AnnotationTypeMapping mapping, AnnotationProxy proxy) {
        this.mappings = mappings;
        this.rootAnnotation = rootAnnotation;
        this.mapping = mapping;
        this.proxy = proxy;
    }

    @SuppressWarnings("unchecked")
    public A synthesize() {
            return (A) proxy.create(this, mapping);
    }

    public Object invokeObjectMethod(Object proxy, Method method, Object[] args) {
        switch (method.getName()) {
            case "toString":
                return "@" + mapping.getAnnotationType().getName() + attributeValues();
            case "hashCode":
                return Objects.hash(mapping.getAnnotationType(), attributeValues());
            case "equals":
                return equalsAnnotation(proxy, args[0]);
            default:
                throw new UnsupportedOperationException(method.toString());
        }
    }

    /**
     * 由最外層（使用者實際標註的位置）往內逐層找覆寫者，第一個有明確賦值的勝出；
     * 都沒有覆寫時，用目標層自己宣告的值。
     */
    public Object getValue(Method attribute) {
        for (AnnotationTypeMapping current : overridingMappings()) {
            for (Method candidate : current.getAttributes()) {
                if (!overrides(candidate, attribute)) {
                    continue;
                }
                Object value = read(candidate, instanceOf(current));
                if (!isDefaultValue(candidate, value)) {
                    return value;
                }
            }
        }
        return read(attribute, instanceOf(mapping));
    }

    /**
     * 目標層與 root 之間的所有層，由外往內排列——越外層代表越接近使用者的宣告，優先權越高。
     */
    private List<AnnotationTypeMapping> overridingMappings() {
        LinkedList<AnnotationTypeMapping> lineage = new LinkedList<>();
        for (AnnotationTypeMapping current = mapping.getParent(); current != null; current = current.getParent()) {
            lineage.addFirst(current);
        }
        return lineage;
    }

    private boolean overrides(Method candidate, Method attribute) {
        for (Method current = mappings.getAlias(candidate); current != null; current = mappings.getAlias(current)) {
            if (current.equals(attribute)) {
                return true;
            }
        }
        return false;
    }

    private Annotation instanceOf(AnnotationTypeMapping target) {
        return target.getParent() == null ? rootAnnotation : target.getAnnotation();
    }

    /**
     * 註解無法區分「沒填」與「填了跟預設值一樣的值」，一律視為沒填，讓內層的宣告得以保留。
     */
    private static boolean isDefaultValue(Method attribute, Object value) {
        return Objects.deepEquals(value, attribute.getDefaultValue());
    }

    private static Object read(Method attribute, Annotation annotation) {
        try {
            return attribute.invoke(annotation);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot read attribute \"" + attribute.getName()
                    + "\" from " + annotation.annotationType().getName(), e);
        }
    }

    private Map<String, Object> attributeValues() {
        Map<String, Object> values = new LinkedHashMap<>();
        for (Method attribute : mapping.getAttributes()) {
            values.put(attribute.getName(), getValue(attribute));
        }
        return values;
    }

    private boolean equalsAnnotation(Object proxy, Object other) {
        if (proxy == other) {
            return true;
        }
        if (!mapping.getAnnotationType().isInstance(other)) {
            return false;
        }
        for (Method attribute : mapping.getAttributes()) {
            if (!Objects.deepEquals(getValue(attribute), read(attribute, (Annotation) other))) {
                return false;
            }
        }
        return true;
    }
}
