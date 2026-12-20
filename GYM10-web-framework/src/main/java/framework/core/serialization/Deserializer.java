package framework.core.serialization;

public interface Deserializer {
    <T> T deserialize(byte[] datas, Class<T> clazz);

    String type();
}
