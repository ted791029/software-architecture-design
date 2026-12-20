package e2e.support;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

/**
 * 以真實 HTTP 請求驅動 spec [A] 章節的四項使用案例。
 *
 * 這一層只負責「把請求送出去、把回應原封不動帶回來」，不做任何斷言：
 * spec 的驗收條件全部留在測試方法裡，讀測試的人才不必翻兩個檔案才知道期望是什麼。
 * request body 一律以 Jackson 組出，避免手刻 JSON 字串時被引號與非 ASCII 字元絆倒。
 */
public final class ApiClient {
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();
    private static final String USERS = "/api/users";
    private static final String LOGIN = "/api/users/login";
    private static final String JSON = "application/json";

    private final String baseUrl;
    private final HttpClient httpClient;

    public ApiClient(String baseUrl) {
        this.baseUrl = baseUrl;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(5))
                .build();
    }

    // ---------- A1 會員註冊 ----------

    public ApiResponse register(String email, String name, String password) {
        ObjectNode body = OBJECT_MAPPER.createObjectNode();
        body.put("email", email);
        body.put("name", name);
        body.put("password", password);
        return send("POST", USERS, JSON, body.toString(), null);
    }

    public ApiResponse registerRaw(String contentType, String rawBody) {
        return send("POST", USERS, contentType, rawBody, null);
    }

    /**
     * 測試前置資料用：註冊一位會員並回傳其權杖，順手確認前置條件真的成立，
     * 免得真正要驗的斷言因為前置資料沒建起來而失敗在錯誤的位置。
     */
    public String registerAndGetToken(String email, String name, String password) {
        ApiResponse response = register(email, name, password);
        if (response.status() != 200) {
            throw new IllegalStateException("前置註冊失敗：" + response);
        }
        return response.token();
    }

    // ---------- A2 會員登入 ----------

    public ApiResponse login(String email, String password) {
        ObjectNode body = OBJECT_MAPPER.createObjectNode();
        body.put("email", email);
        body.put("password", password);
        return send("POST", LOGIN, JSON, body.toString(), null);
    }

    public ApiResponse loginRaw(String rawBody) {
        return send("POST", LOGIN, JSON, rawBody, null);
    }

    // ---------- A3 會員修改名稱 ----------

    public ApiResponse rename(int userId, String token, String newName) {
        return renameWithAuthorization(userId, "Bearer " + token, newName);
    }

    public ApiResponse renameWithAuthorization(int userId, String authorization, String newName) {
        return send("PATCH", USERS + "/" + userId, JSON, renameBody(newName), authorization);
    }

    public ApiResponse renameWithoutAuthorization(int userId, String newName) {
        return send("PATCH", USERS + "/" + userId, JSON, renameBody(newName), null);
    }

    // ---------- A4 查詢會員 ----------

    public ApiResponse query(String token) {
        return send("GET", USERS, null, null, "Bearer " + token);
    }

    public ApiResponse query(String token, String keyword) {
        String path = USERS + "?keyword=" + URLEncoder.encode(keyword, StandardCharsets.UTF_8);
        return send("GET", path, null, null, "Bearer " + token);
    }

    public ApiResponse queryWithAuthorization(String authorization) {
        return send("GET", USERS, null, null, authorization);
    }

    public ApiResponse queryWithoutAuthorization() {
        return send("GET", USERS, null, null, null);
    }

    // ---------- 通用 ----------

    public ApiResponse send(String method, String path, String contentType, String body, String authorization) {
        HttpRequest.BodyPublisher publisher = body == null
                ? HttpRequest.BodyPublishers.noBody()
                : HttpRequest.BodyPublishers.ofString(body, StandardCharsets.UTF_8);

        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + path))
                .timeout(Duration.ofSeconds(10))
                .method(method, publisher);
        if (contentType != null) {
            builder.header("content-type", contentType);
        }
        if (authorization != null) {
            builder.header("Authorization", authorization);
        }

        try {
            return new ApiResponse(httpClient.send(builder.build(), HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            throw new IllegalStateException(method + " " + path + " 請求失敗", e);
        }
    }

    private String renameBody(String newName) {
        ObjectNode body = OBJECT_MAPPER.createObjectNode();
        body.put("newName", newName);
        return body.toString();
    }
}
