package framework.core.annotation;

import java.lang.annotation.Annotation;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;


/**
 * 宣告此屬性是某個 meta 註解屬性的別名，讓組合註解不必沿用 meta 註解的屬性名稱。
 * 例如 {@code @Route} 想用 url 表達路徑：
 * <pre>
 * &#64;RequestMapping
 * public &#64;interface Route {
 *     &#64;AliasFor(annotation = RequestMapping.class, attribute = "path")
 *     String url() default "";
 * }
 * </pre>
 * 屬性名稱相同時不需要此註解，掃描器會自動視為對「直接上一層」meta 註解的別名。
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface AliasFor {

    Class<? extends Annotation> annotation();

    String attribute();
}
