package framework.plugins.serialization;

import framework.core.annotation.meta.Serialization;
import framework.core.serialization.Deserializer;
import framework.core.serialization.Serializer;
import framework.core.serialization.SerializationType;

import java.nio.charset.StandardCharsets;

@Serialization(type = {SerializationType.SERIALIZER, SerializationType.DESERIALIZER})
public class TextPlainAdapter implements Serializer, Deserializer {
    @Override
    public <T> byte[] serialize(T value) {
        String text = value == null ? "" : String.valueOf(value);
        return text.getBytes(StandardCharsets.UTF_8);
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> T deserialize(byte[] datas, Class<T> clazz) {
        String text = datas == null ? "" : new String(datas, StandardCharsets.UTF_8);
        if (clazz == String.class) {
            return (T) text;
        }
        throw new IllegalStateException("text/plain can only deserialize to String, not " + clazz.getName());
    }

    @Override
    public String type() {
        return "text/plain";
    }
}
