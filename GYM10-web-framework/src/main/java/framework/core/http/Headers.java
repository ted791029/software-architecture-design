package framework.core.http;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

public class Headers {
    private static final String CONTENT_TYPE = "content-type";
    private static final String WILDCARD = "*/*";

    private final Map<String, String> headers = new LinkedHashMap<>();

    public Headers() {
    }

    public Headers(Map<String, String> headers) {
        if (headers != null) {
            headers.forEach(this::set);
        }
    }

    public void set(String key, String value) {
        if (key == null) {
            return;
        }
        headers.put(normalize(key), value);
    }

    public String get(String key) {
        if (key == null) {
            return null;
        }
        return headers.get(normalize(key));
    }

    
    public String getContentType() {
        String value = get(CONTENT_TYPE);
        if (value == null || value.isBlank()) {
            return "";
        }
        int idx = value.indexOf(';');
        String mediaType = idx >= 0 ? value.substring(0, idx) : value;
        mediaType = mediaType.trim().toLowerCase(Locale.ROOT);
        return WILDCARD.equals(mediaType) ? "" : mediaType;
    }

    public boolean contains(String key) {
        return key != null && headers.containsKey(normalize(key));
    }

    public Map<String, String> asMap() {
        return Collections.unmodifiableMap(headers);
    }

    private static String normalize(String key) {
        return key.toLowerCase(Locale.ROOT);
    }
}
