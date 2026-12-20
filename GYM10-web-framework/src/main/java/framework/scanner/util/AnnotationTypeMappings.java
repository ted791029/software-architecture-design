package framework.scanner.util;

import framework.core.annotation.AliasFor;

import java.lang.annotation.Annotation;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 一個註解類別的完整 meta 鏈，以及鏈上所有屬性的別名對應。
 * 這些只由註解自身的宣告決定，跟它被標註在哪個類別上無關，
 * 因此整份以註解類別為 key 快取於 {@link AnnotationTypeMappingsCache}。
 */
public final class AnnotationTypeMappings {
    private final List<AnnotationTypeMapping> mappings;
    private final Map<Method, Method> aliases;

    static boolean isJdkAnnotation(Class<? extends Annotation> annotationType) {
        String name = annotationType.getName();
        return name.startsWith("java.lang.annotation.") || name.startsWith("jdk.internal.");
    }

    AnnotationTypeMappings(Class<? extends Annotation> rootType) {
        this.mappings = buildMappings(rootType);
        this.aliases = resolveAliases();
    }

    AnnotationTypeMapping get(Class<? extends Annotation> annotationType) {
        for (AnnotationTypeMapping mapping : mappings) {
            if (mapping.getAnnotationType().equals(annotationType)) {
                return mapping;
            }
        }
        return null;
    }

    /**
     * 此屬性覆寫的上一層屬性，沒有別名關係時為 null。別名一律指向 meta 方向，故串接時必定收斂。
     */
    public Method getAlias(Method attribute) {
        return aliases.get(attribute);
    }

    private static List<AnnotationTypeMapping> buildMappings(Class<? extends Annotation> rootType) {
        List<AnnotationTypeMapping> mappings = new ArrayList<>();
        mappings.add(new AnnotationTypeMapping(null, rootType, null));
        for (int i = 0; i < mappings.size(); i++) {
            AnnotationTypeMapping current = mappings.get(i);
            for (Annotation meta : current.getAnnotationType().getDeclaredAnnotations()) {
                Class<? extends Annotation> metaType = meta.annotationType();
                // 已在樹中代表循環或菱形組合，跳過即可避免無窮展開
                if (isJdkAnnotation(metaType) || contains(mappings, metaType)) {
                    continue;
                }
                mappings.add(new AnnotationTypeMapping(current, metaType, meta));
            }
        }
        return List.copyOf(mappings);
    }

    private Map<Method, Method> resolveAliases() {
        Map<Method, Method> resolved = new HashMap<>();
        for (AnnotationTypeMapping mapping : mappings) {
            // 同一層若有兩個屬性指向同一個目標，誰勝出將取決於反射回傳屬性的順序，故視為宣告錯誤
            Map<Method, Method> claimed = new HashMap<>();
            for (Method attribute : mapping.getAttributes()) {
                Method alias = resolveAlias(mapping, attribute);
                if (alias == null) {
                    continue;
                }
                Method previous = claimed.put(alias, attribute);
                if (previous != null) {
                    throw new IllegalStateException(describe(previous) + " and " + describe(attribute)
                            + " are both declared as aliases for " + describe(alias));
                }
                resolved.put(attribute, alias);
            }
        }
        return Map.copyOf(resolved);
    }

    private Method resolveAlias(AnnotationTypeMapping mapping, Method attribute) {
        AliasFor aliasFor = attribute.getAnnotation(AliasFor.class);
        return aliasFor == null
                ? conventionAlias(mapping, attribute)
                : explicitAlias(mapping, attribute, aliasFor);
    }

    private Method explicitAlias(AnnotationTypeMapping mapping, Method attribute, AliasFor aliasFor) {
        AnnotationTypeMapping target = get(aliasFor.annotation());
        if (target == null || !target.isMetaOf(mapping)) {
            throw new IllegalStateException(describe(attribute) + " declares @AliasFor "
                    + aliasFor.annotation().getName() + ", which is not a meta-annotation of "
                    + mapping.getAnnotationType().getName());
        }
        Method aliased = findAttribute(target, aliasFor.attribute());
        if (aliased == null) {
            throw new IllegalStateException(describe(attribute) + " declares @AliasFor attribute \""
                    + aliasFor.attribute() + "\", which " + target.getAnnotationType().getName()
                    + " does not declare");
        }
        if (!aliased.getReturnType().equals(attribute.getReturnType())) {
            throw new IllegalStateException(describe(attribute) + " and " + describe(aliased)
                    + " are declared as aliases but their types differ");
        }
        return aliased;
    }

    /**
     * 同名慣例只認「直接上一層」meta 註解，隔層的同名屬性必須用 @AliasFor 明講，
     * 避免語意無關卻剛好同名的屬性被誤判成別名。
     */
    private Method conventionAlias(AnnotationTypeMapping mapping, Method attribute) {
        Method found = null;
        for (AnnotationTypeMapping meta : mappings) {
            if (meta.getParent() != mapping) {
                continue;
            }
            Method candidate = findAttribute(meta, attribute.getName());
            if (candidate == null || !candidate.getReturnType().equals(attribute.getReturnType())) {
                continue;
            }
            if (found != null) {
                throw new IllegalStateException(describe(attribute) + " matches both " + describe(found)
                        + " and " + describe(candidate) + " by name; declare @AliasFor to disambiguate");
            }
            found = candidate;
        }
        return found;
    }

    private static Method findAttribute(AnnotationTypeMapping mapping, String name) {
        for (Method attribute : mapping.getAttributes()) {
            if (attribute.getName().equals(name)) {
                return attribute;
            }
        }
        return null;
    }

    private static boolean contains(List<AnnotationTypeMapping> mappings, Class<? extends Annotation> annotationType) {
        for (AnnotationTypeMapping mapping : mappings) {
            if (mapping.getAnnotationType().equals(annotationType)) {
                return true;
            }
        }
        return false;
    }

    private static String describe(Method attribute) {
        return attribute.getDeclaringClass().getName() + "#" + attribute.getName();
    }
}
