package framework.scanner.parsers;

import framework.core.annotation.meta.Component;
import framework.core.annotation.meta.Scope;
import framework.core.ioc.ScopeStrategy;
import framework.core.ioc.ProxyMode;
import framework.core.ioc.SingletonScope;
import framework.scanner.core.AbstractParser;
import framework.scanner.core.ClassLevelDataFactory;
import framework.scanner.metadata.ComponentData;
import framework.scanner.util.AnnotationUtils;

import java.lang.annotation.Annotation;
import java.lang.reflect.AnnotatedElement;


public class ComponentParser extends AbstractParser<ComponentData, Void> {

    public ComponentParser(AnnotationUtils utils) {
        super(utils, ComponentData.class);
        setClassLevelDataFactory(new ComponentDataFactory());
    }

    private class ComponentDataFactory implements ClassLevelDataFactory<ComponentData> {

        @Override
        public void parseByClass(Class<?> clazz) {
            ComponentData data = findClassLevelData(clazz, Component.class);
            if (data != null) {
                putData(clazz, data);
            }
        }

        
        @Override
        public ComponentData createData(AnnotatedElement element, Annotation annotation) {
            Scope scope = findAnnotation(element, Scope.class);
            if (scope == null) {
                return new ComponentData((Class<?>) element, new SingletonScope(), ProxyMode.NO);
            }
            return new ComponentData((Class<?>) element, ScopeStrategy.of(scope.value()), scope.proxyMode());
        }
    }
}
