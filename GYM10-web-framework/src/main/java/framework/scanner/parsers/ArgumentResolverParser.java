package framework.scanner.parsers;

import framework.core.annotation.meta.ArgumentResolver;
import framework.scanner.core.AbstractParser;
import framework.scanner.core.ClassLevelDataFactory;
import framework.scanner.metadata.ArgumentResolverData;
import framework.scanner.util.AnnotationUtils;

import java.lang.annotation.Annotation;
import java.lang.reflect.AnnotatedElement;


public class ArgumentResolverParser extends AbstractParser<ArgumentResolverData, Void> {

    public ArgumentResolverParser(AnnotationUtils utils) {
        super(utils, ArgumentResolverData.class);
        setClassLevelDataFactory(new ArgumentResolverDataFactory());
    }

    private class ArgumentResolverDataFactory implements ClassLevelDataFactory<ArgumentResolverData> {

        @Override
        public void parseByClass(Class<?> clazz) {
            ArgumentResolverData data = findClassLevelData(
                    clazz, ArgumentResolver.class);
            if (data != null) {
                putData(clazz, data);
            }
        }

        @Override
        public ArgumentResolverData createData(AnnotatedElement element, Annotation annotation) {
            return new ArgumentResolverData((Class<?>) element);
        }
    }
}
