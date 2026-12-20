package framework.core.serialization;

import java.util.LinkedHashMap;
import java.util.Map;

public class SerializerRegistry {
    private final Map<String, Serializer> serializers = new LinkedHashMap<>();

    public void register(String mediaType, Serializer serializer) {
        serializers.put(mediaType, serializer);
    }

    public Serializer get(String mediaType) {
        return serializers.get(mediaType);
    }
}
