package framework.scanner.configurers;

import framework.core.ioc.IOCContainer;
import framework.core.router.ArgumentResolver;
import framework.scanner.core.AbstractConfigurer;
import framework.scanner.metadata.ArgumentResolverData;

public class ArgumentResolverConfigurer extends AbstractConfigurer<ArgumentResolverData> {
    private final ArgumentResolver defaultResolver;
    /** 掃描後才知道使用者的解析器是哪個類別，只有這一處的取用非得等到執行期。 */
    private final IOCContainer iocContainer;

    public ArgumentResolverConfigurer(ArgumentResolver defaultResolver, IOCContainer iocContainer) {
        super(ArgumentResolverData.class);
        this.defaultResolver = defaultResolver;
        this.iocContainer = iocContainer;
    }

  
    @Override
    protected void configureItem(ArgumentResolverData data) {
        if (!ArgumentResolver.class.isAssignableFrom(data.getClazz())) {
            throw new IllegalStateException(
                    data.getClazz().getName() + " is annotated with @ArgumentResolver but does not extend "
                            + ArgumentResolver.class.getName());
        }
        ArgumentResolver newResolver = (ArgumentResolver) iocContainer.getComponent(data.getClazz());
        defaultResolver.add(newResolver);
    }
}
