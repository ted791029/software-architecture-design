package framework.core.annotation.meta;

import framework.core.ioc.ScopeStrategy;
import framework.core.ioc.ProxyMode;
import framework.core.ioc.SingletonScope;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;



@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.TYPE, ElementType.ANNOTATION_TYPE})
public @interface Scope {

    Class<? extends ScopeStrategy> value() default SingletonScope.class;

    ProxyMode proxyMode() default ProxyMode.NO;
}
