package framework.core.http;

import framework.core.serialization.SerializationManager;

public class ResponseBody {
    private final String contentType;
    private final SerializationManager serializationManager;
    private byte[] data = new byte[0];

    /**
     * contentType 需為已正規化的 Media type，見 Headers#getContentType。
     */
    public ResponseBody(String contentType, SerializationManager serializationManager) {
        this.contentType = contentType == null ? "" : contentType;
        this.serializationManager = serializationManager;
    }

    public <T> byte[] write(T value) {
        this.data = serializationManager.write(value, contentType);
        return this.data;
    }

    public byte[] getData() {
        return data;
    }

    public String getContentType() {
        return contentType;
    }
}
