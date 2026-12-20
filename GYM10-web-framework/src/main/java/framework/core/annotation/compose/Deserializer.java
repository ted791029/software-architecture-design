package framework.core.annotation.compose;

import framework.core.annotation.meta.Serialization;
import framework.core.serialization.SerializationType;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;


@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
@Serialization(type = SerializationType.DESERIALIZER)
public @interface Deserializer {

    String mediaType() default "";
}
