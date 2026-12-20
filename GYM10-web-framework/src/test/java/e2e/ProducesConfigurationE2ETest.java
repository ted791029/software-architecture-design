package e2e;

import e2e.support.ApiResponse;
import e2e.support.E2ETestBase;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static e2e.support.SpecAssertions.assertJsonResponse;
import static e2e.support.SpecAssertions.assertPlainTextResponse;
import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * spec [C]／[B2]：回應的 content-type 取自「此 Handler Method 的配置」。
 *
 * spec 未指定配置的語法（B2 只說「開發者可能會透過某種方式⋯⋯配置」），此處以 produces 屬性實現，
 * 宣告位置由內而外為 method → class → 框架預設值，空字串代表未宣告。
 *
 * 這一組刻意與 A 章節的四支 API 分開：A 章節的期望值全是 application/json，
 * 與框架預設值相同，因此驗不出「配置真的在驅動格式」還是「剛好都回 JSON」。
 * 探針控制器（app.producesprobe）配置成 XML，才能讓三個層級彼此區分。
 */
@DisplayName("C/B2 回應格式由 Handler Method 的配置決定")
class ProducesConfigurationE2ETest extends E2ETestBase {
    private static final String XML = "application/xml";
    private static final String JSON = "application/json";

    @Test
    @DisplayName("三層皆未宣告時，採用框架預設值 application/json")
    void frameworkDefaultAppliesWhenNothingIsDeclared() {
        assertJsonResponse(get("/api/probe/default/inherited"), 200);
    }

    @Test
    @DisplayName("method 層級宣告 XML，回應即為 XML")
    void methodLevelDeclarationDrivesTheResponseFormat() {
        ApiResponse response = get("/api/probe/default/xml");

        assertContentType(XML, response);
        assertEquals("<ProbeView><value>xml</value></ProbeView>", response.body(),
                "回應主體應以 XML 序列化");
    }

    @Test
    @DisplayName("B2 class 層級宣告，套用到底下每一個未宣告的 Handler Method")
    void classLevelDeclarationAppliesToItsHandlers() {
        assertContentType(XML, get("/api/probe/xml/inherited"));
    }

    @Test
    @DisplayName("method 層級的宣告覆寫 class 層級")
    void methodLevelOverridesClassLevel() {
        assertContentType(JSON, get("/api/probe/xml/overridden"));
    }

    /**
     * 本次修正的核心：回應格式不再受請求撥動。
     * 修正前 HandlerMethod 以請求的 content-type 作為回應的 content-type，
     * 於是同一支 API 會因為客戶端送什麼而回不同格式，違反 A 章節釘死的 API Document。
     */
    @ParameterizedTest(name = "請求帶 content-type: {0}")
    @ValueSource(strings = {"application/json", "application/xml", "text/plain"})
    @DisplayName("請求的 content-type 不影響回應格式")
    void responseFormatIsUnaffectedByRequestContentType(String requestContentType) {
        ApiResponse response = api.send("GET", "/api/probe/default/inherited", requestContentType, null, null);

        assertJsonResponse(response, 200);
    }

    @ParameterizedTest(name = "請求帶 content-type: {0}")
    @ValueSource(strings = {"application/json", "text/plain"})
    @DisplayName("宣告為 XML 的 Handler Method，不論請求格式一律回 XML")
    void xmlHandlerStaysXmlWhateverTheRequestSays(String requestContentType) {
        ApiResponse response = api.send("GET", "/api/probe/default/xml", requestContentType, null, null);

        assertContentType(XML, response);
    }

    @Test
    @DisplayName("C 配置的 content-type 未安裝對應插件 → 500")
    void unsupportedConfiguredMediaTypeIsRejected() {
        // spec [C]：「如果此 Handler Method 指定的 content-type 未被支援，
        //            則此時會拋出例外，中斷請求（⋯⋯500 HTTP Status Code）」
        assertPlainTextResponse(get("/api/probe/default/unsupported"), 500,
                "Unsupported content-type: application/pdf");
    }

    private ApiResponse get(String path) {
        return api.send("GET", path, null, null, null);
    }

    private static void assertContentType(String expected, ApiResponse response) {
        assertEquals(200, response.status(), "HTTP status code (" + response + ")");
        assertEquals(expected, response.header("content-type"), "content-type (" + response + ")");
        assertEquals("UTF-8", response.header("content-encoding"), "content-encoding (" + response + ")");
    }
}
