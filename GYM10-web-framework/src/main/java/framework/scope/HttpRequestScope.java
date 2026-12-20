package framework.scope;

import framework.core.RequestContext;
import framework.core.ioc.Component;
import framework.core.ioc.ScopeStrategy;

public class HttpRequestScope implements ScopeStrategy {
    @Override
    public Object resolve(Component component) {
        RequestContext requestContext = component.getContainer().getComponent(RequestContext.class);
        String key = component.getClazz().getName();
        Object instance = requestContext.getAttribute(key);
        if (instance == null) {
            instance = component.createInstance();
            requestContext.setAttribute(key, instance);
        }
        return instance;
    }
}
