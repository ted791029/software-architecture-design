package framework.core.serialization;

import java.util.LinkedHashMap;
import java.util.Map;

public class DeserializerRegistry {
    private final Map<String, Deserializer> deserializers = new LinkedHashMap<>();

    public void register(String mediaType, Deserializer deserializer) {
        deserializers.put(mediaType, deserializer);
    }

    public Deserializer get(String mediaType) {
        return deserializers.get(mediaType);
    }
}
