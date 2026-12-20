package framework.core.router;

import framework.core.exception.MethodNotAllowedException;
import framework.core.exception.RouteNotFoundException;
import framework.core.http.HTTPMethod;
import framework.core.http.HTTPRequest;
import framework.core.http.HTTPResponse;
import framework.core.http.ResponseBody;
import framework.core.ioc.IOCContainer;
import framework.core.serialization.SerializationManager;

import java.lang.reflect.Method;
import java.util.LinkedHashMap;
import java.util.Map;

public class Router {
    private final Map<RouterKey, HandlerMethod> routes = new LinkedHashMap<>();
    private final ArgumentResolver argumentResolver;
    private final SerializationManager serializationManager;
    /**
     * 分派時才知道要取哪個 controller，而且它可能是請求範圍的元件，每次都得重新解析，
     * 這種動態取用沒辦法用注入取代，故此處仍保留容器。
     */
    private final IOCContainer iocContainer;

    public Router(ArgumentResolver argumentResolver, SerializationManager serializationManager,
                  IOCContainer iocContainer) {
        this.argumentResolver = argumentResolver;
        this.serializationManager = serializationManager;
        this.iocContainer = iocContainer;
    }

    public HTTPResponse dispatch(HTTPRequest request) throws Exception {
        String requestPath = request.getPath();
        HTTPMethod method = request.getHttpMethod();
        MatchedRoute matched = findRoute(method, requestPath);
        if (matched != null) {
            request.setPathVariables(matched.getPathVariables());
            HandlerMethod handlerMethod = matched.getHandlerMethod();
            Object instance = iocContainer.getComponent(handlerMethod.getControllerClass());
            Object result = handlerMethod.invoke(instance, request);
            return createHTTPResponse(result, handlerMethod.getResponseContentType());
        }
        if (pathExists(requestPath)) {
            throw new MethodNotAllowedException(
                    "The method \"" + method.name() + "\" is not allowed on the path \"" + requestPath + "\"");
        }
        throw new RouteNotFoundException("Cannot find the path \"" + requestPath + "\"");
    }

    public void register(HTTPMethod httpMethod, String path, Class<?> controllerClass, Method method,
                         String produces) {
        RouterKey key = new RouterKey(httpMethod, path);
        HandlerMethod existing = routes.get(key);
        if (existing != null) {
            throw new IllegalStateException(
                    "Duplicate mapping " + httpMethod + " " + path + ": "
                            + existing.getControllerClass().getName() + "#" + existing.getMethod().getName()
                            + " and " + controllerClass.getName() + "#" + method.getName());
        }
        routes.put(key, new HandlerMethod(controllerClass, method, argumentResolver, produces));
    }

    private HTTPResponse createHTTPResponse(Object result, String responseContentType) {
        if (result instanceof HTTPResponse response) {
            if (response.getEntity() != null) {
                return serialize(response.getEntity(), responseContentType);
            }
            return response;
        }
        return serialize(result, responseContentType);
    }

    private HTTPResponse serialize(Object value, String responseContentType) {
        ResponseBody writer = new ResponseBody(responseContentType, serializationManager);
        return HTTPResponse.ok(writer.write(value), writer.getContentType());
    }

    private MatchedRoute findRoute(HTTPMethod method, String requestPath) {
        for (Map.Entry<RouterKey, HandlerMethod> entry : routes.entrySet()) {
            RouterKey key = entry.getKey();
            if (!key.getHttpMethod().equals(method)) {
                continue;
            }
            Map<String, String> variables = extractPathVariables(key.getPath(), requestPath);
            if (variables != null) {
                return new MatchedRoute(entry.getValue(), variables);
            }
        }
        return null;
    }

    private boolean pathExists(String requestPath) {
        for (RouterKey key : routes.keySet()) {
            if (extractPathVariables(key.getPath(), requestPath) != null) {
                return true;
            }
        }
        return false;
    }

    private Map<String, String> extractPathVariables(String routePath, String requestPath) {
        String[] routeParts = split(routePath);
        String[] requestParts = split(requestPath);
        if (routeParts.length != requestParts.length) {
            return null;
        }
        Map<String, String> variables = new LinkedHashMap<>();
        for (int i = 0; i < routeParts.length; i++) {
            String routePart = routeParts[i];
            String requestPart = requestParts[i];
            if (routePart.startsWith("{") && routePart.endsWith("}")) {
                String name = routePart.substring(1, routePart.length() - 1);
                variables.put(name, requestPart);
            } else if (!routePart.equals(requestPart)) {
                return null;
            }
        }
        return variables;
    }

    private static String[] split(String path) {
        String normalized = path;
        if (normalized.startsWith("/")) {
            normalized = normalized.substring(1);
        }
        if (normalized.isEmpty()) {
            return new String[0];
        }
        return normalized.split("/");
    }
}
