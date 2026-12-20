package framework.scanner.core;

import framework.scanner.util.AnnotationUtils;

import java.lang.annotation.Annotation;
import java.lang.reflect.AnnotatedElement;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 註解解讀的樣板：走訪掃描到的類別，委派給類別層級 / 方法層級的 DataFactory 產出 Metadata。
 * 解讀只在「啟動期」發生一次，解讀結果由 parse 交出，後續如何使用不由 Parser 決定。
 *
 * @param <T> 類別層級的 Metadata 型別
 * @param <E> 方法層級的 Metadata 型別
 */
public class AbstractParser<T, E> {
    private final AnnotationUtils utils;
    private final Class<T> dataType;
    private final Map<Class<?>, T> datas = new LinkedHashMap<>();
    private ClassLevelDataFactory<T> classLevelDataFactory;
    private MethodLevelDataFactory<T, E> methodLevelDataFactory;

    protected AbstractParser(AnnotationUtils utils, Class<T> dataType) {
        this.utils = utils;
        this.dataType = dataType;
    }

    
    public Class<T> getDataType() {
        return dataType;
    }

    public List<T> parse(List<Class<?>> clazzs) {
        datas.clear();
        for (Class<?> clazz : clazzs) {
            // 使用者自訂的組合註解也會被掃到，但註解本身是宣告而非元件，不該被解讀成 Metadata
            if (clazz.isAnnotation()) {
                continue;
            }
            if (classLevelDataFactory != null) {
                classLevelDataFactory.parseByClass(clazz);
            }
            T data = datas.get(clazz);
            if (methodLevelDataFactory == null || data == null) {
                continue;
            }
            for (Method method : clazz.getDeclaredMethods()) {
                if (method.isSynthetic() || method.isBridge()) {
                    continue;
                }
                methodLevelDataFactory.parseByMethod(method, data);
            }
        }
        return getDatas();
    }

    public List<T> getDatas() {
        return new ArrayList<>(datas.values());
    }

    protected void setClassLevelDataFactory(ClassLevelDataFactory<T> classLevelDataFactory) {
        this.classLevelDataFactory = classLevelDataFactory;
    }

    protected void setMethodLevelDataFactory(MethodLevelDataFactory<T, E> methodLevelDataFactory) {
        this.methodLevelDataFactory = methodLevelDataFactory;
    }

    protected void putData(Class<?> clazz, T data) {
        datas.put(clazz, data);
    }

    protected <A extends Annotation> A findAnnotation(AnnotatedElement element, Class<A> annotationClass) {
        return utils.findAnnotation(element, annotationClass);
    }

    protected <A extends Annotation> T findClassLevelData(AnnotatedElement element, Class<A> annotationClass) {
        A annotation = utils.findAnnotation(element, annotationClass);
        return annotation == null ? null : classLevelDataFactory.createData(element, annotation);
    }

    protected <A extends Annotation> E findMethodLevelData(AnnotatedElement element, Class<A> annotationClass) {
        A annotation = utils.findAnnotation(element, annotationClass);
        return annotation == null ? null : methodLevelDataFactory.createData(element, annotation);
    }
}
