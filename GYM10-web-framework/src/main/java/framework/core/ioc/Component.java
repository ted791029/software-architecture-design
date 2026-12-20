package framework.core.ioc;

import java.lang.reflect.Constructor;
import java.util.Arrays;

public class Component {
    private final Class<?> clazz;
    private final ScopeStrategy scope;
    private final ProxyMode proxyMode;
    private final IOCContainer container;
    private final ComponentProxy componentProxy;
    private Object instance;
    private Object proxy;

    public Component(Class<?> clazz, ScopeStrategy scope, ProxyMode proxyMode, IOCContainer container) {
        this(clazz, scope, proxyMode, container, null);
    }

    public Component(Class<?> clazz, ScopeStrategy scope, ProxyMode proxyMode, IOCContainer container,
                     ComponentProxy componentProxy) {
        // 宣告了代理卻交不出代理策略，是組裝上的缺漏；與其等到第一次 resolve 才 NPE，不如當場講明
        if (proxyMode != ProxyMode.NO) {
            if (componentProxy == null) {
                throw new IllegalStateException(clazz.getName() + " 宣告了 " + proxyMode
                        + "，但未取得 ComponentProxy");
            }
            componentProxy.validateProxyable(clazz);
        }
        this.clazz = clazz;
        this.scope = scope;
        this.proxyMode = proxyMode;
        this.container = container;
        this.componentProxy = componentProxy;
    }


    public Object resolve() {
        return proxyMode == ProxyMode.NO ? resolveTarget() : proxy();
    }


    public Object resolveTarget() {
        return scope.resolve(this);
    }

    public Object createInstance() {
        Constructor<?> constructor = selectConstructor();
        try {
            constructor.setAccessible(true);
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            Object[] arguments = new Object[parameterTypes.length];
            for (int i = 0; i < parameterTypes.length; i++) {
                arguments[i] = container.getComponent(parameterTypes[i]);
            }
            return constructor.newInstance(arguments);
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            throw new IllegalStateException("Failed to create instance of " + clazz.getName(), e);
        }
    }

    private Object proxy() {
        if (proxy == null) {
            proxy = componentProxy.create(this);
        }
        return proxy;
    }

    /**
     * 單一建構子即為注入點；若有多個，則採用無參數建構子，
     * 以免容器在多個多載之間任意挑選（好比誤將責任鏈的 next 注入進去）。
     */
    private Constructor<?> selectConstructor() {
        Constructor<?>[] constructors = clazz.getDeclaredConstructors();
        if (constructors.length == 1) {
            return constructors[0];
        }
        return Arrays.stream(constructors)
                .filter(constructor -> constructor.getParameterCount() == 0)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException(
                        clazz.getName() + " declares " + constructors.length
                                + " constructors; provide a single constructor or a no-arg one"));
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

    public IOCContainer getContainer() {
        return container;
    }

    public Object getInstance() {
        return instance;
    }

    public void setInstance(Object instance) {
        this.instance = instance;
    }
}
