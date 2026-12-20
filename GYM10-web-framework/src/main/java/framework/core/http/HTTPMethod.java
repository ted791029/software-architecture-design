package framework.core.http;

import java.util.Objects;


public class HTTPMethod {
    public static final HTTPMethod GET = new HTTPMethod("GET");
    public static final HTTPMethod POST = new HTTPMethod("POST");
    public static final HTTPMethod PUT = new HTTPMethod("PUT");
    public static final HTTPMethod PATCH = new HTTPMethod("PATCH");
    public static final HTTPMethod DELETE = new HTTPMethod("DELETE");
    public static final HTTPMethod HEAD = new HTTPMethod("HEAD");
    public static final HTTPMethod OPTIONS = new HTTPMethod("OPTIONS");
    public static final HTTPMethod TRACE = new HTTPMethod("TRACE");
    public static final HTTPMethod CONNECT = new HTTPMethod("CONNECT");

    private final String name;

    private HTTPMethod(String name) {
        this.name = name;
    }

    public static HTTPMethod of(String type) {
        String name = type == null ? "" : type.trim().toUpperCase();
        return switch (name) {
            case "GET" -> GET;
            case "POST" -> POST;
            case "PUT" -> PUT;
            case "PATCH" -> PATCH;
            case "DELETE" -> DELETE;
            case "HEAD" -> HEAD;
            case "OPTIONS" -> OPTIONS;
            case "TRACE" -> TRACE;
            case "CONNECT" -> CONNECT;
            default -> new HTTPMethod(name);
        };
    }

    public String name() {
        return name;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof HTTPMethod)) {
            return false;
        }
        HTTPMethod other = (HTTPMethod) o;
        return Objects.equals(name, other.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name);
    }

    @Override
    public String toString() {
        return name;
    }
}
