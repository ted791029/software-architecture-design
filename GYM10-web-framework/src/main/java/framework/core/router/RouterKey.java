package framework.core.router;

import framework.core.http.HTTPMethod;

import java.util.Objects;

public class RouterKey {
    private final HTTPMethod httpMethod;
    private final String path;

    public RouterKey(HTTPMethod httpMethod, String path) {
        this.httpMethod = httpMethod;
        this.path = path;
    }

    public HTTPMethod getHttpMethod() {
        return httpMethod;
    }

    public String getPath() {
        return path;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof RouterKey)) {
            return false;
        }
        RouterKey routerKey = (RouterKey) o;
        return Objects.equals(httpMethod, routerKey.httpMethod) && Objects.equals(path, routerKey.path);
    }

    @Override
    public int hashCode() {
        return Objects.hash(httpMethod, path);
    }
}
