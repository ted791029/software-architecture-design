package framework.plugins.serialization;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.dataformat.xml.XmlMapper;

import framework.core.annotation.meta.Serialization;
import framework.core.serialization.Deserializer;
import framework.core.serialization.Serializer;
import framework.core.serialization.SerializationType;

import java.nio.charset.StandardCharsets;

@Serialization(type = {SerializationType.SERIALIZER, SerializationType.DESERIALIZER})
public class XmlMapperAdapter implements Serializer, Deserializer {
    private final XmlMapper xmlMapper;

    public XmlMapperAdapter() {
        this.xmlMapper = new XmlMapper();
        this.xmlMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    }

    @Override
    public <T> byte[] serialize(T value) {
        try {
            return xmlMapper.writeValueAsString(value).getBytes(StandardCharsets.UTF_8);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to serialize XML", e);
        }
    }

    @Override
    public <T> T deserialize(byte[] datas, Class<T> clazz) {
        try {
            return xmlMapper.readValue(datas, clazz);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to deserialize XML", e);
        }
    }

    @Override
    public String type() {
        return "application/xml";
    }
}
