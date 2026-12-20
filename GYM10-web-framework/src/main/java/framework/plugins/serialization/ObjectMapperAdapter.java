package framework.plugins.serialization;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;

import framework.core.annotation.meta.Serialization;
import framework.core.serialization.Deserializer;
import framework.core.serialization.Serializer;
import framework.core.serialization.SerializationType;

import java.nio.charset.StandardCharsets;

@Serialization(type = {SerializationType.SERIALIZER, SerializationType.DESERIALIZER})
public class ObjectMapperAdapter implements Serializer, Deserializer {
    private final ObjectMapper objectMapper;

    public ObjectMapperAdapter() {
        this.objectMapper = new ObjectMapper()
                .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    }

    @Override
    public <T> byte[] serialize(T value) {
        try {
            return objectMapper.writeValueAsString(value).getBytes(StandardCharsets.UTF_8);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to serialize JSON", e);
        }
    }

    @Override
    public <T> T deserialize(byte[] datas, Class<T> clazz) {
        try {
            return objectMapper.readValue(datas, clazz);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to deserialize JSON", e);
        }
    }

    @Override
    public String type() {
        return "application/json";
    }
}
