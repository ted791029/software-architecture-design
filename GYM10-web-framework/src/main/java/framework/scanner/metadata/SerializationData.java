package framework.scanner.metadata;

import framework.core.serialization.SerializationType;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;

public class SerializationData {
    private final Class<?> clazz;
    private final Set<SerializationType> types;
    private final String mediaType;

    public SerializationData(Class<?> clazz, Set<SerializationType> types, String mediaType) {
        this.clazz = clazz;
        this.types = types.isEmpty()
                ? Collections.emptySet()
                : Collections.unmodifiableSet(EnumSet.copyOf(types));
        this.mediaType = mediaType == null ? "" : mediaType.trim();
    }

    public Class<?> getClazz() {
        return clazz;
    }

    public Set<SerializationType> getTypes() {
        return types;
    }

    public String getMediaType() {
        return mediaType;
    }

    public boolean is(SerializationType type) {
        return types.contains(type);
    }
}
