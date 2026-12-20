package framework.plugins.proxy;

import framework.core.ioc.Component;
import framework.core.ioc.ComponentProxy;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

/**
 * 以 JDK 動態代理實作 {@link ComponentProxy}，因此只能代理介面。
 */
public class JDKDynamicProxyComponentAdapter extends JDKDynamicProxyAdapter implements ComponentProxy {

   
    @Override
    public Object create(Component component) {
        return create(component.getClazz(), new ComponentResolvingHandler(component));
    }

    private static class ComponentResolvingHandler implements InvocationHandler {
        private final Component component;

        private ComponentResolvingHandler(Component component) {
            this.component = component;
        }

        /**
         * 每次呼叫才解析目標，代理因此能跨越 scope —— 單例的持有者握著同一個代理，
         * 背後的 request scope 實體則隨每個請求更換。
         */
        @Override
        public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
            Object target = component.resolveTarget();
            try {
                return method.invoke(target, args);
            } catch (InvocationTargetException e) {
                // 不解包的話，元件丟出的業務例外會被包成 UndeclaredThrowableException，例外處理鏈就接不到
                throw e.getCause() == null ? e : e.getCause();
            }
        }
    }
}
