package framework.core;

import java.util.HashMap;
import java.util.Map;

public class RequestContext {
    private final ThreadLocal<Map<String, Object>> attributes = ThreadLocal.withInitial(HashMap::new);

    public Object getAttribute(String key) {
        return attributes.get().get(key);
    }

    @SuppressWarnings("unchecked")
    public <T> T getAttribute(String key, Class<T> type) {
        Object value = getAttribute(key);
        if (value == null) {
            return null;
        }
        return (T) value;
    }

    public void setAttribute(String key, Object object) {
        attributes.get().put(key, object);
    }

    public void clear() {
        attributes.remove();
    }
}
