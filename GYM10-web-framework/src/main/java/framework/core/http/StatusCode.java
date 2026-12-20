package framework.core.http;

import java.util.Objects;


public class StatusCode {
    public static final StatusCode OK = new StatusCode(200);
    public static final StatusCode CREATED = new StatusCode(201);
    public static final StatusCode NO_CONTENT = new StatusCode(204);
    public static final StatusCode BAD_REQUEST = new StatusCode(400);
    public static final StatusCode UNAUTHORIZED = new StatusCode(401);
    public static final StatusCode FORBIDDEN = new StatusCode(403);
    public static final StatusCode NOT_FOUND = new StatusCode(404);
    public static final StatusCode METHOD_NOT_ALLOWED = new StatusCode(405);
    public static final StatusCode INTERNAL_SERVER_ERROR = new StatusCode(500);

    private final int code;

    private StatusCode(int code) {
        this.code = code;
    }

    public static StatusCode of(String code) {
        String value = code == null ? "" : code.trim();
        return switch (value) {
            case "200" -> OK;
            case "201" -> CREATED;
            case "204" -> NO_CONTENT;
            case "400" -> BAD_REQUEST;
            case "401" -> UNAUTHORIZED;
            case "403" -> FORBIDDEN;
            case "404" -> NOT_FOUND;
            case "405" -> METHOD_NOT_ALLOWED;
            case "500" -> INTERNAL_SERVER_ERROR;
            default -> new StatusCode(Integer.parseInt(value));
        };
    }

    public int getCode() {
        return code;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof StatusCode)) {
            return false;
        }
        StatusCode other = (StatusCode) o;
        return code == other.code;
    }

    @Override
    public int hashCode() {
        return Objects.hash(code);
    }

    @Override
    public String toString() {
        return String.valueOf(code);
    }
}
