package framework.core.annotation.meta;

import framework.core.serialization.SerializationType;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;


@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.TYPE, ElementType.ANNOTATION_TYPE})
@Component
public @interface Serialization {

    SerializationType[] type();

    String mediaType() default "";
}
