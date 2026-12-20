package framework.scanner.configurers;

import framework.core.http.HTTPMethod;
import framework.core.router.Router;
import framework.scanner.core.AbstractConfigurer;
import framework.scanner.metadata.RouterData;
import framework.scanner.metadata.RouterMethodData;

import java.lang.reflect.Method;


public class RouterConfigurer extends AbstractConfigurer<RouterData> {
    /** spec [C]／[B2] 兩層宣告皆從缺時的回應格式。 */
    private static final String DEFAULT_PRODUCES = "application/json";

    private final Router router;

    public RouterConfigurer(Router router) {
        super(RouterData.class);
        this.router = router;
    }

    @Override
    protected void configureItem(RouterData data) {
        for (RouterMethodData methodData : data.getMethodDatas()) {
            String fullPath = joinPaths(data.getClassPath(), methodData.getMethodPath());
            register(methodData.getHttpMethod(), fullPath, data.getClazz(), methodData.getMethod(),
                    resolveProduces(data, methodData));
        }
    }

    private void register(HTTPMethod httpMethod, String path, Class<?> controllerClass, Method method,
                          String produces) {
        router.register(httpMethod, path, controllerClass, method, produces);
    }

   
    private static String resolveProduces(RouterData data, RouterMethodData methodData) {
        if (!methodData.getProduces().isBlank()) {
            return methodData.getProduces().trim();
        }
        if (!data.getClassProduces().isBlank()) {
            return data.getClassProduces().trim();
        }
        return DEFAULT_PRODUCES;
    }

    private static String joinPaths(String classPath, String methodPath) {
        String left = classPath == null ? "" : classPath.trim();
        String right = methodPath == null ? "" : methodPath.trim();
        if (left.isEmpty() && right.isEmpty()) {
            return "/";
        }
        if (left.isEmpty()) {
            return right.startsWith("/") ? right : "/" + right;
        }
        if (right.isEmpty()) {
            return left.startsWith("/") ? left : "/" + left;
        }
        if (left.endsWith("/") && right.startsWith("/")) {
            return left + right.substring(1);
        }
        if (!left.endsWith("/") && !right.startsWith("/")) {
            return left + "/" + right;
        }
        return left + right;
    }
}
