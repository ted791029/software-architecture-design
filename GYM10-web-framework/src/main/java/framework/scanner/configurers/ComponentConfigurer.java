package framework.scanner.configurers;

import framework.core.ioc.IOCContainer;
import framework.scanner.core.AbstractConfigurer;
import framework.scanner.metadata.ComponentData;

public class ComponentConfigurer extends AbstractConfigurer<ComponentData> {
    private final IOCContainer iocContainer;

    public ComponentConfigurer(IOCContainer iocContainer) {
        super(ComponentData.class);
        this.iocContainer = iocContainer;
    }

   
    @Override
    protected void configureItem(ComponentData data) {
        if (iocContainer.contains(data.getClazz())) {
            return;
        }
        iocContainer.register(data.getClazz(), data.getScope(), data.getProxyMode());
    }
}
