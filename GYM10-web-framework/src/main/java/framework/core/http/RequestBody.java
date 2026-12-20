package framework.core.http;

import framework.core.serialization.SerializationManager;

import java.nio.charset.StandardCharsets;

public class RequestBody {
    private final String data;
    private final String contentType;
    private final SerializationManager serializationManager;

    
    public RequestBody(String data, String contentType, SerializationManager serializationManager) {
        this.data = data == null ? "" : data;
        this.contentType = contentType == null ? "" : contentType;
        this.serializationManager = serializationManager;
    }

    public String getData() {
        return data;
    }

    public String getContentType() {
        return contentType;
    }

    public <T> T read(Class<T> clazz) {
        byte[] datas = data.getBytes(StandardCharsets.UTF_8);
        return serializationManager.read(clazz, contentType, datas);
    }
}
