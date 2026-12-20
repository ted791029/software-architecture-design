package framework.scanner.configurers;

import framework.core.ioc.IOCContainer;
import framework.core.serialization.Deserializer;
import framework.core.serialization.DeserializerRegistry;
import framework.core.serialization.Serializer;
import framework.core.serialization.SerializerRegistry;
import framework.scanner.core.AbstractConfigurer;
import framework.scanner.metadata.SerializationData;
import framework.core.serialization.SerializationType;

public class SerializationConfigurer extends AbstractConfigurer<SerializationData> {
    private final SerializerRegistry serializerRegistry;
    private final DeserializerRegistry deserializerRegistry;
    /** 掃描後才知道使用者的插件是哪個類別，只有這一處的取用非得等到執行期。 */
    private final IOCContainer iocContainer;

    public SerializationConfigurer(SerializerRegistry serializerRegistry,
                                   DeserializerRegistry deserializerRegistry,
                                   IOCContainer iocContainer) {
        super(SerializationData.class);
        this.serializerRegistry = serializerRegistry;
        this.deserializerRegistry = deserializerRegistry;
        this.iocContainer = iocContainer;
    }

    /**
     * 類別的註冊由 ComponentConfigurer 先行完成，此處只負責把插件掛進 Registry。
     */
    @Override
    protected void configureItem(SerializationData data) {
        Object instance = iocContainer.getComponent(data.getClazz());
        if (data.is(SerializationType.SERIALIZER)) {
            register(serializerRegistry, data, instance);
        }
        if (data.is(SerializationType.DESERIALIZER)) {
            register(deserializerRegistry, data, instance);
        }
    }

    private void register(SerializerRegistry registry, SerializationData data, Object instance) {
        Serializer serializer = cast(data, instance, Serializer.class);
        registry.register(mediaType(data, serializer.type()), serializer);
    }

    private void register(DeserializerRegistry registry, SerializationData data, Object instance) {
        Deserializer deserializer = cast(data, instance, Deserializer.class);
        registry.register(mediaType(data, deserializer.type()), deserializer);
    }

    private static <T> T cast(SerializationData data, Object instance, Class<T> spi) {
        if (!spi.isInstance(instance)) {
            throw new IllegalStateException(
                    data.getClazz().getName() + " is declared as " + spi.getSimpleName()
                            + " but does not implement " + spi.getName());
        }
        return spi.cast(instance);
    }

    /**
     * 註解未指定 mediaType 時，沿用插件自身回報的 Media type。
     */
    private static String mediaType(SerializationData data, String fallback) {
        return data.getMediaType().isEmpty() ? fallback : data.getMediaType();
    }
}
