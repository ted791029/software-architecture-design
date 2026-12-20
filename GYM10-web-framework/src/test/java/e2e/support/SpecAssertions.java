package e2e.support;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * spec 對回應格式有幾條反覆出現的約定：成功回 application/json、錯誤回 text/plain，
 * 兩者都要帶 content-encoding: UTF-8，而 204 則「不得」存在這兩個標頭。
 * 這些約定集中在此，測試方法才能只表達它自己那一條規則。
 */
public final class SpecAssertions {
    private static final String CONTENT_TYPE = "content-type";
    private static final String CONTENT_ENCODING = "content-encoding";

    private SpecAssertions() {
    }

    /** spec A1-R2 / A2-R2 / A4-R3：成功回應為 JSON。 */
    public static void assertJsonResponse(ApiResponse response, int expectedStatus) {
        assertAll("JSON 回應格式 (" + response + ")",
                () -> assertEquals(expectedStatus, response.status(), "HTTP status code"),
                () -> assertEquals("application/json", response.header(CONTENT_TYPE), CONTENT_TYPE),
                () -> assertEquals("UTF-8", response.header(CONTENT_ENCODING), CONTENT_ENCODING));
    }

    /** spec A1-R3/R4、A2-R3/R4、A3-R2/R3/R5、A4-R2、[D]：錯誤回應為純文字，且主體為指定訊息。 */
    public static void assertPlainTextResponse(ApiResponse response, int expectedStatus, String expectedBody) {
        assertAll("純文字回應 (" + response + ")",
                () -> assertEquals(expectedStatus, response.status(), "HTTP status code"),
                () -> assertEquals("text/plain", response.header(CONTENT_TYPE), CONTENT_TYPE),
                () -> assertEquals("UTF-8", response.header(CONTENT_ENCODING), CONTENT_ENCODING),
                () -> assertEquals(expectedBody, response.body(), "response body"));
    }

    /** spec A3-R4：204 且不存在 content-type / content-encoding，也沒有主體。 */
    public static void assertNoContentResponse(ApiResponse response) {
        assertAll("204 回應 (" + response + ")",
                () -> assertEquals(204, response.status(), "HTTP status code"),
                () -> assertFalse(response.hasHeader(CONTENT_TYPE), "204 不應帶 content-type"),
                () -> assertFalse(response.hasHeader(CONTENT_ENCODING), "204 不應帶 content-encoding"),
                () -> assertTrue(response.body().isEmpty(), "204 不應有回應主體，實際為：" + response.body()));
    }
}
