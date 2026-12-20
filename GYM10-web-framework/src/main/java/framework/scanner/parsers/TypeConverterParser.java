package framework.scanner.parsers;

import framework.core.annotation.meta.TypeConverter;
import framework.scanner.core.AbstractParser;
import framework.scanner.core.ClassLevelDataFactory;
import framework.scanner.metadata.TypeConverterData;
import framework.scanner.util.AnnotationUtils;

import java.lang.annotation.Annotation;
import java.lang.reflect.AnnotatedElement;

public class TypeConverterParser extends AbstractParser<TypeConverterData, Void> {

    public TypeConverterParser(AnnotationUtils utils) {
        super(utils, TypeConverterData.class);
        setClassLevelDataFactory(new TypeConverterDataFactory());
    }

    private class TypeConverterDataFactory implements ClassLevelDataFactory<TypeConverterData> {

        @Override
        public void parseByClass(Class<?> clazz) {
            TypeConverterData data = findClassLevelData(
                    clazz, TypeConverter.class);
            if (data != null) {
                putData(clazz, data);
            }
        }

        @Override
        public TypeConverterData createData(AnnotatedElement element, Annotation annotation) {
            return new TypeConverterData((Class<?>) element);
        }
    }
}
