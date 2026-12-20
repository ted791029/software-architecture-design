package e2e.support;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.net.http.HttpResponse;
import java.util.Optional;

/**
 * 一筆 HTTP 回應的唯讀視圖。刻意保留 status / header / 原始 body 三者，
 * 因為 spec 對每一個案例的驗收條件同時包含這三項（好比 A3-R4 要求 204 且「不存在」content-type）。
 */
public final class ApiResponse {
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    private final HttpResponse<String> raw;

    ApiResponse(HttpResponse<String> raw) {
        this.raw = raw;
    }

    public int status() {
        return raw.statusCode();
    }

    /**
     * HTTP 標頭名稱不分大小寫，此處一併吸收掉底層 HTTP Server 對名稱大小寫的正規化差異。
     */
    public String header(String name) {
        return raw.headers().firstValue(name).orElse(null);
    }

    public boolean hasHeader(String name) {
        return raw.headers().firstValue(name).isPresent();
    }

    public String body() {
        return raw.body();
    }

    public JsonNode json() {
        try {
            return OBJECT_MAPPER.readTree(raw.body());
        } catch (Exception e) {
            throw new AssertionError("回應主體不是合法的 JSON：" + raw.body(), e);
        }
    }

    public String token() {
        return Optional.ofNullable(json().get("token"))
                .map(JsonNode::asText)
                .orElseThrow(() -> new AssertionError("回應主體中沒有 token 欄位：" + raw.body()));
    }

    public int id() {
        return Optional.ofNullable(json().get("id"))
                .map(JsonNode::asInt)
                .orElseThrow(() -> new AssertionError("回應主體中沒有 id 欄位：" + raw.body()));
    }

    @Override
    public String toString() {
        return "status=" + status() + ", content-type=" + header("content-type") + ", body=" + body();
    }
}
