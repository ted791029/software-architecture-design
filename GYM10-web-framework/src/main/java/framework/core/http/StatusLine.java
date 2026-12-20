package framework.core.http;

public class StatusLine {
    private final HTTPVersion httpVersion;
    private final StatusCode statusCode;

    public StatusLine(HTTPVersion httpVersion, StatusCode statusCode) {
        this.httpVersion = httpVersion;
        this.statusCode = statusCode;
    }

    public HTTPVersion getHttpVersion() {
        return httpVersion;
    }

    public StatusCode getStatusCode() {
        return statusCode;
    }
}
