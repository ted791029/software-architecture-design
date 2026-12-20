package framework.scanner.core;

import java.lang.annotation.Annotation;
import java.lang.reflect.AnnotatedElement;
import java.lang.reflect.Method;

/**
 * 負責「方法層級」的註解解讀，解讀結果會被掛回其所屬類別的 Metadata 之上。
 */
public interface MethodLevelDataFactory<T, E> {

    void parseByMethod(Method method, T data);

    E createData(AnnotatedElement element, Annotation annotation);
}
