package framework.core.serialization;

import framework.core.exception.UnsupportedMediaTypeException;

public class SerializationManager {
    private final SerializerRegistry serializerRegistry;
    private final DeserializerRegistry deserializerRegistry;

    public SerializationManager(SerializerRegistry serializerRegistry,
                                DeserializerRegistry deserializerRegistry) {
        this.serializerRegistry = serializerRegistry;
        this.deserializerRegistry = deserializerRegistry;
    }

    public <T> T read(Class<T> clazz, String contentType, byte[] datas) {
        Deserializer deserializer = deserializerRegistry.get(contentType);
        if (deserializer == null) {
            throw new UnsupportedMediaTypeException("Unsupported content-type: " + contentType);
        }
        return deserializer.deserialize(datas, clazz);
    }

    public <T> byte[] write(T value, String contentType) {
        Serializer serializer = serializerRegistry.get(contentType);
        if (serializer == null) {
            throw new UnsupportedMediaTypeException("Unsupported content-type: " + contentType);
        }
        return serializer.serialize(value);
    }
}
