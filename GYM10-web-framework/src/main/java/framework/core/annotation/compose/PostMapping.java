package framework.core.annotation.compose;

import framework.core.annotation.meta.RequestMapping;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
@RequestMapping(method = "POST")
public @interface PostMapping {

    String path() default "";

    String produces() default "";
}
