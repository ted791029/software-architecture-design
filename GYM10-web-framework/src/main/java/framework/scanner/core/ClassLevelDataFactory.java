package framework.scanner.core;

import java.lang.annotation.Annotation;
import java.lang.reflect.AnnotatedElement;

/**
 * 負責「類別層級」的註解解讀：判斷此類別是否由我負責，以及該產出何種 Metadata。
 */
public interface ClassLevelDataFactory<T> {

    void parseByClass(Class<?> clazz);

    T createData(AnnotatedElement element, Annotation annotation);
}
