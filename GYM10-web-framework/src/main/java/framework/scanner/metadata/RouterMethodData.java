package framework.scanner.metadata;

import framework.core.http.HTTPMethod;

import java.lang.reflect.Method;

public class RouterMethodData {
    private final Method method;
    private final String methodPath;
    private final HTTPMethod httpMethod;
    private final String produces;
    private Class<?> responseBody;

    public RouterMethodData(Method method, String methodPath, HTTPMethod httpMethod, String produces) {
        this.method = method;
        this.methodPath = methodPath == null ? "" : methodPath;
        this.httpMethod = httpMethod;
        this.produces = produces == null ? "" : produces;
    }

    public Method getMethod() {
        return method;
    }

    public String getMethodPath() {
        return methodPath;
    }

    public HTTPMethod getHttpMethod() {
        return httpMethod;
    }

    /** method 層級宣告的回應 content-type；空字串代表未宣告，交由 class 層級或框架預設決定。 */
    public String getProduces() {
        return produces;
    }

    /**
     * 當 Handler 宣告了 @ResponseBody 時，此處記錄其回傳型別；否則為 null。
     */
    public Class<?> getResponseBody() {
        return responseBody;
    }

    public void setResponseBody(Class<?> responseBody) {
        this.responseBody = responseBody;
    }
}
