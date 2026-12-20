package framework.core.ioc;

import java.util.LinkedHashMap;
import java.util.Map;

public class IOCContainer {
    private final Map<Class<?>, Component> registeredComponents = new LinkedHashMap<>();
    private ComponentProxy componentProxy;

    public IOCContainer() {
        registerInstance(IOCContainer.class, this);
    }

    public void register(Class<?> clazz) {
        register(clazz, new SingletonScope(), ProxyMode.NO);
    }

    public void register(Class<?> clazz, ScopeStrategy scope) {
        register(clazz, scope, ProxyMode.NO);
    }

    public void register(Class<?> clazz, ScopeStrategy scope, ProxyMode proxyMode) {
        ScopeStrategy resolvedScope = scope == null ? new SingletonScope() : scope;
        ProxyMode resolvedProxyMode = proxyMode == null ? ProxyMode.NO : proxyMode;
        registeredComponents.put(clazz, new Component(clazz, resolvedScope, resolvedProxyMode, this,
            componentProxy));
    }



    /**
     * 註冊已建好的實體，容器只負責保管與提供，不參與建構。
     * 用於容器自身，或建構參數無法由容器解析的元件。實體既然已存在，就沒有代理的餘地。
     */
    public void registerInstance(Class<?> clazz, Object instance) {
        Component component = new Component(clazz, new SingletonScope(), ProxyMode.NO, this);
        component.setInstance(instance);
        registeredComponents.put(clazz, component);
    }

    @SuppressWarnings("unchecked")
    public <T> T getComponent(Class<T> clazz) {
        Component exist = registeredComponents.get(clazz);
        if (exist == null) {
            exist = findByType(clazz);
        }
        if (exist == null) {
            throw new IllegalStateException("元件 " + clazz.getName() + " 尚未註冊至 IoC 容器");
        }
        return (T) exist.resolve();
    }

    /**
     * 精確型別查不到時，改找唯一一個型別相容的元件。
     * INTERFACES 模式的代理只實作介面、並非目標類別的子型別，注入點因此必須以介面宣告，
     * 沒有這層解析的話代理就無處可注。多於一個相符者屬於宣告不明確，交由使用者釐清。
     * EX: @Repository 標在 UserRepositoryImpl 上，註冊的 key 是 UserRepositoryImpl；
     * 但 AuthService 的建構子參數宣告為 UserRepository，精確查找落空，
     * 由此方法找到 UserRepositoryImpl 元件，再交出實作 UserRepository 的代理。
    **/
    private Component findByType(Class<?> clazz) {
        Component found = null;
        for (Component candidate : registeredComponents.values()) {
            if (!clazz.isAssignableFrom(candidate.getClazz())) {
                continue;
            }
            if (found != null) {
                throw new IllegalStateException("元件 " + clazz.getName() + " 對應到多個註冊項："
                        + found.getClazz().getName() + " 與 " + candidate.getClazz().getName());
            }
            found = candidate;
        }
        return found;
    }

    public boolean contains(Class<?> clazz) {
        return registeredComponents.containsKey(clazz);
    }

    public void setComponentProxy(ComponentProxy componentProxy) {
        this.componentProxy = componentProxy;
    }
}
