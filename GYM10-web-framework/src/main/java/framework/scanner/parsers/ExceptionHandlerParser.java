package framework.scanner.parsers;

import framework.core.annotation.meta.ExceptionHandler;
import framework.scanner.core.AbstractParser;
import framework.scanner.core.ClassLevelDataFactory;
import framework.scanner.metadata.ExceptionHandlerData;
import framework.scanner.util.AnnotationUtils;

import java.lang.annotation.Annotation;
import java.lang.reflect.AnnotatedElement;

public class ExceptionHandlerParser extends AbstractParser<ExceptionHandlerData, Void> {

    public ExceptionHandlerParser(AnnotationUtils utils) {
        super(utils, ExceptionHandlerData.class);
        setClassLevelDataFactory(new ExceptionHandlerDataFactory());
    }

    private class ExceptionHandlerDataFactory implements ClassLevelDataFactory<ExceptionHandlerData> {

        @Override
        public void parseByClass(Class<?> clazz) {
            ExceptionHandlerData data = findClassLevelData(clazz, ExceptionHandler.class);
            if (data != null) {
                putData(clazz, data);
            }
        }

        @Override
        public ExceptionHandlerData createData(AnnotatedElement element, Annotation annotation) {
            return new ExceptionHandlerData((Class<?>) element);
        }
    }
}
