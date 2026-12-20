package framework.core.ioc;

/**
 * 容器的預設生命週期：整份程式執行期間只存在一份實體。
 * 由於 IOCContainer 沒有它就無法運作，它屬於核心而非可插拔的擴充。
 */
public class SingletonScope implements ScopeStrategy {
    @Override
    public Object resolve(Component component) {
        if (component.getInstance() == null) {
            Object instance = component.createInstance();
            component.setInstance(instance);
            return instance;
        }
        return component.getInstance();
    }
}
