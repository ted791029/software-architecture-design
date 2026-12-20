package framework.core.http;

public class RequestLine {
    private final HTTPMethod httpMethod;
    private final HTTPURL httpUrl;
    private final HTTPVersion httpVersion;

    public RequestLine(HTTPMethod httpMethod, HTTPURL httpUrl, HTTPVersion httpVersion) {
        this.httpMethod = httpMethod;
        this.httpUrl = httpUrl;
        this.httpVersion = httpVersion;
    }

    public HTTPMethod getHttpMethod() {
        return httpMethod;
    }

    public HTTPURL getHttpUrl() {
        return httpUrl;
    }

    public HTTPVersion getHttpVersion() {
        return httpVersion;
    }

    public String getPath() {
        return httpUrl.getPath();
    }

    public String getQueryParameter(String key) {
        return httpUrl.getQueryParameter(key);
    }
}
