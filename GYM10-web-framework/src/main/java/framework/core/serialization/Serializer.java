package framework.core.serialization;

public interface Serializer {
    <T> byte[] serialize(T value);

    String type();
}
