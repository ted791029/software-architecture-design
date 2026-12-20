package framework.scanner.configurers;

import framework.core.ExceptionResponseHandler;
import framework.core.ioc.IOCContainer;
import framework.scanner.core.AbstractConfigurer;
import framework.scanner.metadata.ExceptionHandlerData;

public class ExceptionHandlerConfigurer extends AbstractConfigurer<ExceptionHandlerData> {
    private final ExceptionResponseHandler defaultHandler;
    /** 掃描後才知道使用者的處理器是哪個類別，只有這一處的取用非得等到執行期。 */
    private final IOCContainer iocContainer;

    public ExceptionHandlerConfigurer(ExceptionResponseHandler defaultHandler,
                                      IOCContainer iocContainer) {
        super(ExceptionHandlerData.class);
        this.defaultHandler = defaultHandler;
        this.iocContainer = iocContainer;
    }

    /**
     * 類別的註冊由 ComponentConfigurer 先行完成，此處只負責把處理器接上責任鏈。
     */
    @Override
    protected void configureItem(ExceptionHandlerData data) {
        if (!ExceptionResponseHandler.class.isAssignableFrom(data.getClazz())) {
            throw new IllegalStateException(
                    data.getClazz().getName() + " is annotated with @ExceptionHandler but does not extend "
                            + ExceptionResponseHandler.class.getName());
        }
        ExceptionResponseHandler newHandler =
                (ExceptionResponseHandler) iocContainer.getComponent(data.getClazz());
        defaultHandler.add(newHandler);
    }
}
