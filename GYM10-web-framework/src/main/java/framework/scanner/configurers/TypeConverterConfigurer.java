package framework.scanner.configurers;

import framework.core.ioc.IOCContainer;
import framework.core.router.TypeConverter;
import framework.scanner.core.AbstractConfigurer;
import framework.scanner.metadata.TypeConverterData;

public class TypeConverterConfigurer extends AbstractConfigurer<TypeConverterData> {
    private final TypeConverter defaultConverter;
    /** 掃描後才知道使用者的轉換器是哪個類別，只有這一處的取用非得等到執行期。 */
    private final IOCContainer iocContainer;

    public TypeConverterConfigurer(TypeConverter defaultConverter, IOCContainer iocContainer) {
        super(TypeConverterData.class);
        this.defaultConverter = defaultConverter;
        this.iocContainer = iocContainer;
    }

  
    @Override
    protected void configureItem(TypeConverterData data) {
        if (!TypeConverter.class.isAssignableFrom(data.getClazz())) {
            throw new IllegalStateException(
                    data.getClazz().getName() + " is annotated with @TypeConverter but does not extend "
                            + TypeConverter.class.getName());
        }
        TypeConverter newConverter = (TypeConverter) iocContainer.getComponent(data.getClazz());
        defaultConverter.add(newConverter);
    }
}
