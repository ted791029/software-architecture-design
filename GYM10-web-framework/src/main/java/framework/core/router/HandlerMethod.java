package framework.core.router;

import framework.core.exception.HandlerExecutionException;
import framework.core.http.HTTPRequest;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Parameter;

public class HandlerMethod {
    private final Class<?> controllerClass;
    private final Method method;
    private final ArgumentResolver argumentResolver;
    private final String responseContentType;

    public HandlerMethod(Class<?> controllerClass, Method method, ArgumentResolver argumentResolver,
                         String responseContentType) {
        this.controllerClass = controllerClass;
        this.method = method;
        this.argumentResolver = argumentResolver;
        this.responseContentType = responseContentType;
        this.method.setAccessible(true);
    }

    public Object invoke(Object instance, HTTPRequest request) throws Exception {
        try {
            return method.invoke(instance, resolveArguments(request));
        } catch (InvocationTargetException e) {
            Throwable cause = e.getCause() == null ? e : e.getCause();
            if (cause instanceof Exception) {
                throw (Exception) cause;
            }
            throw new HandlerExecutionException(cause.getMessage(), cause);
        } catch (IllegalAccessException e) {
            throw new HandlerExecutionException(e.getMessage(), e);
        }
    }

    
    private Object[] resolveArguments(HTTPRequest request) {
        Parameter[] parameters = method.getParameters();
        Object[] arguments = new Object[parameters.length];
        for (int i = 0; i < parameters.length; i++) {
            arguments[i] = argumentResolver.handle(parameters[i], request);
        }
        return arguments;
    }

    public Class<?> getControllerClass() {
        return controllerClass;
    }

    public Method getMethod() {
        return method;
    }


   
    public String getResponseContentType() {
        return responseContentType;
    }
}
