package framework.scanner.parsers;

import framework.core.annotation.meta.Controller;
import framework.core.http.HTTPMethod;
import framework.core.annotation.meta.RequestMapping;
import framework.core.annotation.meta.ResponseBody;
import framework.scanner.core.AbstractParser;
import framework.scanner.core.ClassLevelDataFactory;
import framework.scanner.core.MethodLevelDataFactory;
import framework.scanner.metadata.RouterData;
import framework.scanner.metadata.RouterMethodData;
import framework.scanner.util.AnnotationUtils;

import java.lang.annotation.Annotation;
import java.lang.reflect.AnnotatedElement;
import java.lang.reflect.Method;


public class RouterParser extends AbstractParser<RouterData, RouterMethodData> {

    public RouterParser(AnnotationUtils utils) {
        super(utils, RouterData.class);
        setClassLevelDataFactory(new RouterDataFactory());
        setMethodLevelDataFactory(new RouterMethodDataFactory());
    }

    private class RouterDataFactory implements ClassLevelDataFactory<RouterData> {

        @Override
        public void parseByClass(Class<?> clazz) {
            RouterData data = findClassLevelData(clazz, Controller.class);
            if (data != null) {
                putData(clazz, data);
            }
        }

        @Override
        public RouterData createData(AnnotatedElement element, Annotation annotation) {
            Class<?> clazz = (Class<?>) element;
            RouterData data = new RouterData(clazz);
            RequestMapping requestMapping = findAnnotation(clazz, RequestMapping.class);
            if (requestMapping != null) {
                data.setClassPath(requestMapping.path());
                data.setClassProduces(requestMapping.produces());
            }
            data.setResponseBody(findAnnotation(clazz, ResponseBody.class) != null);
            return data;
        }
    }

    private class RouterMethodDataFactory implements MethodLevelDataFactory<RouterData, RouterMethodData> {

        @Override
        public void parseByMethod(Method method, RouterData data) {
            RouterMethodData methodData = findMethodLevelData(method, RequestMapping.class);
            if (methodData == null) {
                return;
            }
            methodData.setResponseBody(data.isResponseBody() ? method.getReturnType() : null);
            data.add(methodData);
        }

        @Override
        public RouterMethodData createData(AnnotatedElement element, Annotation annotation) {
            RequestMapping mapping = (RequestMapping) annotation;
            return new RouterMethodData((Method) element, mapping.path(),
                    HTTPMethod.of(mapping.method()), mapping.produces());
        }
    }
}
