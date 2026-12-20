package framework.core.ioc;


public interface ComponentProxy {

    Object create(Component component);


    void validateProxyable(Class<?> clazz);
}
