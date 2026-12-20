package framework.core.router;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 一次路徑比對的結果：命中的 Handler Method，以及從路徑中取出的路徑變數。
 */
public class MatchedRoute {
    private final HandlerMethod handlerMethod;
    private final Map<String, String> pathVariables;

    public MatchedRoute(HandlerMethod handlerMethod, Map<String, String> pathVariables) {
        this.handlerMethod = handlerMethod;
        this.pathVariables = pathVariables == null
                ? Collections.emptyMap()
                : new LinkedHashMap<>(pathVariables);
    }

    public HandlerMethod getHandlerMethod() {
        return handlerMethod;
    }

    public Map<String, String> getPathVariables() {
        return Collections.unmodifiableMap(pathVariables);
    }
}
