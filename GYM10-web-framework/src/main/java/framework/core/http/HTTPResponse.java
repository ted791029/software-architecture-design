package framework.core.http;

import java.nio.charset.StandardCharsets;

public class HTTPResponse {
    private final StatusLine statusLine;
    private final Headers headers;
    private final byte[] body;
    private final Object entity;

    private HTTPResponse(StatusLine statusLine, Headers headers, byte[] body) {
        this(statusLine, headers, body, null);
    }

    private HTTPResponse(StatusLine statusLine, Headers headers, byte[] body, Object entity) {
        this.statusLine = statusLine;
        this.headers = headers == null ? new Headers() : headers;
        this.body = body == null ? new byte[0] : body;
        this.entity = entity;
    }

    public StatusLine getStatusLine() {
        return statusLine;
    }

    public Headers getHeaders() {
        return headers;
    }

    public byte[] getBody() {
        return body;
    }

    public int getStatusCode() {
        return statusLine.getStatusCode().getCode();
    }

    public static HTTPResponse noContent() {
        return new HTTPResponse(
                new StatusLine(HTTPVersion.HTTP_1_1, StatusCode.NO_CONTENT),
                new Headers(),
                new byte[0]
        );
    }

    public Object getEntity() {
        return entity;
    }

    public static HTTPResponse ok(Object body) {
        return new HTTPResponse(
                new StatusLine(HTTPVersion.HTTP_1_1, StatusCode.OK),
                new Headers(),
                new byte[0],
                body
        );
    }

    public static HTTPResponse ok(byte[] body, String contentType) {
        Headers headers = new Headers();
        headers.set("content-type", contentType);
        headers.set("content-encoding", "UTF-8");
        return new HTTPResponse(
                new StatusLine(HTTPVersion.HTTP_1_1, StatusCode.OK),
                headers,
                body
        );
    }

    public static HTTPResponse of(StatusCode statusCode, String plainTextBody) {
        Headers headers = new Headers();
        headers.set("content-type", "text/plain");
        headers.set("content-encoding", "UTF-8");
        byte[] body = plainTextBody == null
                ? new byte[0]
                : plainTextBody.getBytes(StandardCharsets.UTF_8);
        return new HTTPResponse(
                new StatusLine(HTTPVersion.HTTP_1_1, statusCode),
                headers,
                body
        );
    }

    public static HTTPResponse internalServerError(String message) {
        return of(StatusCode.INTERNAL_SERVER_ERROR, message);
    }
}
