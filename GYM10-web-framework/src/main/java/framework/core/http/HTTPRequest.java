package framework.core.http;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public class HTTPRequest {
    private final RequestLine requestLine;
    private final Headers headers;
    private final RequestBody requestBody;
    private Map<String, String> pathVariables = new LinkedHashMap<>();

    public HTTPRequest(RequestLine requestLine, Headers headers, RequestBody requestBody) {
        this.requestLine = requestLine;
        this.headers = headers;
        this.requestBody = requestBody;
    }

    public <T> T readBodyAsObject(Class<T> type) {
        return requestBody.read(type);
    }

    public String getContentType() {
        return headers.getContentType();
    }

    public String getHeader(String key) {
        return headers.get(key);
    }

    public HTTPMethod getHttpMethod() {
        return requestLine.getHttpMethod();
    }

    public String getPath() {
        return requestLine.getPath();
    }

    public String getPathVariable(String name) {
        return pathVariables.get(name);
    }

    public String getQueryParameter(String key) {
        return requestLine.getQueryParameter(key);
    }

    public void setPathVariables(Map<String, String> pathVariables) {
        this.pathVariables = pathVariables == null ? new LinkedHashMap<>() : new LinkedHashMap<>(pathVariables);
    }

    public Map<String, String> getPathVariables() {
        return Collections.unmodifiableMap(pathVariables);
    }

    public RequestBody getRequestBody() {
        return requestBody;
    }

    public Headers getHeaders() {
        return headers;
    }

    public RequestLine getRequestLine() {
        return requestLine;
    }
}
