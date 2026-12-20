package framework.plugins.proxy;

import java.lang.reflect.InvocationHandler;

import java.lang.reflect.Proxy;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

public class JDKDynamicProxyAdapter {

    /**
     * 代理必須能注入到任何一個以該元件的介面宣告的注入點，
     * 而造代理的當下還不知道會有誰來要，故沿繼承鏈把所有介面都披上。
     */
    protected Object create(Class<?> clazz, InvocationHandler invocationHandler) {
        return Proxy.newProxyInstance(clazz.getClassLoader(),
                requireProxyableInterfaces(clazz), invocationHandler);
    }


    public void validateProxyable(Class<?> clazz) {
        requireProxyableInterfaces(clazz);
    }

    private static Class<?>[] requireProxyableInterfaces(Class<?> clazz) {
        Class<?>[] interfaces = interfacesOf(clazz);
        if (interfaces.length == 0) {
            throw new IllegalStateException(clazz.getName() + " cannot be proxied because it implements no interface");
        }
        return interfaces;
    }

    private static Class<?>[] interfacesOf(Class<?> clazz) {
        if (clazz.isInterface()) {
            return new Class<?>[] { clazz };
        }
        Set<Class<?>> interfaces = new LinkedHashSet<>();
        for (Class<?> current = clazz; current != null && current != Object.class; current = current.getSuperclass()) {
            Collections.addAll(interfaces, current.getInterfaces());
        }
        return interfaces.toArray(new Class<?>[0]);
    }
}
