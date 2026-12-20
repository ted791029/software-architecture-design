package e2e;

import e2e.support.ApiResponse;
import e2e.support.E2ETestBase;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static e2e.support.SpecAssertions.assertJsonResponse;
import static e2e.support.SpecAssertions.assertPlainTextResponse;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

/**
 * spec [D] 異常處理機制。
 *
 * 這裡只驗框架內建的三種情境：404、405，以及無人認領時退回 500 並以例外訊息作為主體。
 * spec [E] 要求「開發者能在不修改框架內部程式碼的前提下擴充新的例外與狀態碼的轉換規則」，
 * 那部分的證據散落在 A1~A4 的測試裡——那些 400 / 401 / 403 回應全部來自 app 層自行宣告的
 * @ExceptionHandler（BadRequestHandler、UnauthorizedHandler、ForbiddenHandler），
 * 框架核心對它們一無所知。
 */
@DisplayName("D 異常處理")
class ErrorHandlingE2ETest extends E2ETestBase {

    @ParameterizedTest(name = "GET {0}")
    @ValueSource(strings = {"/api/notfound", "/", "/api", "/api/users/1/extra", "/API/USERS"})
    @DisplayName("D 找不到對應的 Handler Method → 404 text/plain，主體指出找不到的路徑")
    void unknownPathReturnsNotFound(String path) {
        // 其中 /API/USERS 這一筆同時記錄了「路徑比對區分大小寫」這項行為：
        // spec 未明訂，但這是 HTTP 路徑的通行慣例。
        ApiResponse response = api.send("GET", path, null, null, null);

        assertPlainTextResponse(response, 404, "Cannot find the path \"" + path + "\"");
    }

    @ParameterizedTest(name = "{0} {1}")
    @CsvSource({
            "DELETE, /api/users",
            "PUT,    /api/users",
            "PATCH,  /api/users",
            "DELETE, /api/users/1",
            "PUT,    /api/users/1",
            "GET,    /api/users/login",
    })
    @DisplayName("D 路徑存在但 HTTP Method 不匹配 → 405 text/plain")
    void mismatchedMethodReturnsMethodNotAllowed(String method, String path) {
        ApiResponse response = api.send(method, path, null, null, null);

        // spec [D] 的敘述寫作 on "<path>"、底下的範例寫作 on the path "<path>"，兩者不一致；
        // 此處以範例的措辭為準，框架的實作也採用同一種措辭。
        assertPlainTextResponse(response, 405,
                "The method \"" + method + "\" is not allowed on the path \"" + path + "\"");
    }

    @Test
    @DisplayName("D Handler 執行過程拋出未被認領的例外 → 500，主體為例外訊息")
    void unhandledExceptionFallsBackToInternalServerError() {
        ApiResponse response = api.registerRaw("application/pdf", "whatever");

        assertPlainTextResponse(response, 500, "Unsupported content-type: application/pdf");
    }

    @Test
    @DisplayName("D 主體不是合法 JSON → 500 text/plain，主體為例外訊息")
    void malformedJsonBodyIsHandled() {
        ApiResponse response = api.registerRaw("application/json", "{not json at all");

        assertAll("500 回應 (" + response + ")",
                () -> assertEquals(500, response.status()),
                () -> assertEquals("text/plain", response.header("content-type")),
                () -> assertEquals("UTF-8", response.header("content-encoding")),
                () -> assertFalse(response.body().isBlank(), "500 應以例外訊息作為主體"));
    }

    @Test
    @DisplayName("D 路徑變數無法轉換成數字 → 以錯誤回應收場，而非讓連線斷掉")
    void nonNumericPathVariableIsHandled() {
        String token = api.registerAndGetToken("johnny@waterballsa.tw", "johnny", "MyNameIsJohnny123");

        ApiResponse response = api.send("PATCH", "/api/users/abc", "application/json",
                "{\"newName\":\"johnnyNew\"}", "Bearer " + token);

        assertAll("錯誤回應 (" + response + ")",
                () -> assertEquals(500, response.status()),
                () -> assertEquals("text/plain", response.header("content-type")),
                () -> assertFalse(response.body().isBlank()));
    }

    @Test
    @DisplayName("D 發生一連串異常之後，伺服器仍持續正常服務後續請求")
    void serverKeepsServingAfterFailures() {
        api.registerRaw("application/pdf", "whatever");
        api.registerRaw("application/json", "{not json at all");
        api.send("GET", "/api/notfound", null, null, null);
        api.send("DELETE", "/api/users", null, null, null);
        api.register("bad", "x", "y");

        assertJsonResponse(api.register("johnny@waterballsa.tw", "johnny", "MyNameIsJohnny123"), 200);
    }
}
