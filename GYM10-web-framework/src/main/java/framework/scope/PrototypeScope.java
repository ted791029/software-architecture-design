package framework.scope;

import framework.core.ioc.Component;
import framework.core.ioc.ScopeStrategy;

public class PrototypeScope implements ScopeStrategy {
    @Override
    public Object resolve(Component component) {
        return component.createInstance();
    }
}
