package framework.scanner.parsers;

import framework.core.annotation.meta.Serialization;
import framework.scanner.core.AbstractParser;
import framework.scanner.core.ClassLevelDataFactory;
import framework.scanner.metadata.SerializationData;
import framework.scanner.util.AnnotationUtils;

import java.lang.annotation.Annotation;
import java.lang.reflect.AnnotatedElement;
import java.util.Set;


public class SerializationParser extends AbstractParser<SerializationData, Void> {

    public SerializationParser(AnnotationUtils utils) {
        super(utils, SerializationData.class);
        setClassLevelDataFactory(new SerializationDataFactory());
    }

    private class SerializationDataFactory implements ClassLevelDataFactory<SerializationData> {

        @Override
        public void parseByClass(Class<?> clazz) {
            SerializationData data = findClassLevelData(clazz, Serialization.class);
            if (data != null && !data.getTypes().isEmpty()) {
                putData(clazz, data);
            }
        }

        @Override
        public SerializationData createData(AnnotatedElement element, Annotation annotation) {
            Serialization serialization = (Serialization) annotation;
            return new SerializationData(
                    (Class<?>) element, Set.of(serialization.type()), serialization.mediaType());
        }
    }
}
