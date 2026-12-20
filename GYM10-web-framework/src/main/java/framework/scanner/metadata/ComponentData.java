package framework.scanner.metadata;

import framework.core.ioc.ScopeStrategy;
import framework.core.ioc.ProxyMode;

public class ComponentData {
    private final Class<?> clazz;
    private final ScopeStrategy scope;
    private final ProxyMode proxyMode;

    public ComponentData(Class<?> clazz, ScopeStrategy scope, ProxyMode proxyMode) {
        this.clazz = clazz;
        this.scope = scope;
        this.proxyMode = proxyMode;
    }

    public Class<?> getClazz() {
        return clazz;
    }

    public ScopeStrategy getScope() {
        return scope;
    }

    public ProxyMode getProxyMode() {
        return proxyMode;
    }
}
