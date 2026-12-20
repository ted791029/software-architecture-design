package framework.core.http;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public class HTTPURL {
    private static final int UNDEFINED_PORT = -1;

    private final String scheme;
    private final String host;
    private final int port;
    private final String path;
    private final String queryString;
    private final Map<String, String> queryParameters;

    private HTTPURL(String scheme, String host, int port, String path, String queryString) {
        this.scheme = scheme;
        this.host = host;
        this.port = port;
        this.path = path == null || path.isEmpty() ? "/" : path;
        this.queryString = queryString == null ? "" : queryString;
        this.queryParameters = new LinkedHashMap<>();
        parseQueryString();
    }

    public static HTTPURL fromAuthority(String scheme, String authority, String path, String queryString) {
        String host = parseHost(authority);
        int port = parsePort(authority);
        return new HTTPURL(scheme, host, port, path, queryString);
    }

    private static String parseHost(String authority) {
        if (authority == null || authority.isBlank()) {
            return "";
        }
        String value = stripUserInfo(authority.trim());
        if (value.startsWith("[")) {
            int end = value.indexOf(']');
            return end < 0 ? value : value.substring(0, end + 1);
        }
        int idx = value.indexOf(':');
        return idx < 0 ? value : value.substring(0, idx);
    }

    private static int parsePort(String authority) {
        if (authority == null || authority.isBlank()) {
            return UNDEFINED_PORT;
        }
        String value = stripUserInfo(authority.trim());
        int idx = value.startsWith("[") ? value.indexOf(':', value.indexOf(']') + 1) : value.indexOf(':');
        if (idx < 0 || idx == value.length() - 1) {
            return UNDEFINED_PORT;
        }
        try {
            return Integer.parseInt(value.substring(idx + 1));
        } catch (NumberFormatException e) {
            return UNDEFINED_PORT;
        }
    }

    private static String stripUserInfo(String authority) {
        int idx = authority.lastIndexOf('@');
        return idx < 0 ? authority : authority.substring(idx + 1);
    }

    private void parseQueryString() {
        if (queryString == null || queryString.isBlank()) {
            return;
        }
        String[] pairs = queryString.split("&");
        for (String pair : pairs) {
            if (pair.isEmpty()) {
                continue;
            }
            int idx = pair.indexOf('=');
            if (idx < 0) {
                queryParameters.put(decode(pair), "");
            } else {
                queryParameters.put(decode(pair.substring(0, idx)), decode(pair.substring(idx + 1)));
            }
        }
    }

    private static String decode(String value) {
        try {
            return java.net.URLDecoder.decode(value, java.nio.charset.StandardCharsets.UTF_8);
        } catch (Exception e) {
            return value;
        }
    }

    public String getScheme() {
        return scheme;
    }

    public String getHost() {
        return host;
    }

    public int getPort() {
        return port;
    }

    public String getPath() {
        return path;
    }

    public String getQueryString() {
        return queryString;
    }

    public Map<String, String> getQueryParameters() {
        return Collections.unmodifiableMap(queryParameters);
    }

    public String getQueryParameter(String key) {
        return queryParameters.get(key);
    }
}
