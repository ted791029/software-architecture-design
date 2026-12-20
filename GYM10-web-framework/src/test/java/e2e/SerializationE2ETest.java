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
 * spec [C] 序列化／解序列化機制與 [E] 的 application/xml 插件。
 *
 * 這一組測試是「不修改框架核心也能支援新的 Media type」這項擴充性需求的端對端證據：
 * UserController 對 XML 一無所知，是插件在組合根被掛上之後，同一個 Handler Method
 * 才看得懂 XML 格式的 Request Body。
 *
 * 注意 spec [C] 對「請求」與「回應」的格式來源訂了兩套不同的規則：
 *   - 解序列化：依 Request Headers 的 content-type 決定用哪一種解序列化方式。
 *   - 序列化：依「此 Handler Method 的配置」決定回應的 content-type，與請求的格式無關。
 * 因此以下測試只針對解序列化斷言格式；回應格式的部分見 responseContentTypeShouldFollowHandlerConfiguration。
 */
@DisplayName("C 序列化與解序列化")
class SerializationE2ETest extends E2ETestBase {
    private static final String REGISTER_XML = """
            <RegisterRequest>
                <email>xml@waterballsa.tw</email>
                <name>xmluser</name>
                <password>xmlpassword</password>
            </RegisterRequest>""";

    @ParameterizedTest(name = "content-type: {0}")
    @ValueSource(strings = {"application/xml", "text/xml"})
    @DisplayName("C XML 主體可被解序列化成請求物件，註冊成功")
    void deserializeXmlRequestBody(String contentType) {
        ApiResponse response = api.registerRaw(contentType, REGISTER_XML);

        assertEquals(200, response.status(), "XML 請求應被正確解序列化並註冊成功：" + response);
        // 不在此斷言回應的 content-type：spec 把回應格式交給 Handler Method 的配置，
        // 與請求用什麼格式送進來是兩件事。回應格式的驗收條件見下方單獨一條測試。
        assertEquals("xmluser", api.login("xml@waterballsa.tw", "xmlpassword").json().get("name").asText(),
                "以 XML 註冊的資料應與 JSON 註冊的結果等價");
    }

    @Test
    @DisplayName("C XML 註冊同樣走完整驗證：格式不正確時仍回 400 text/plain")
    void xmlRequestGoesThroughTheSameValidation() {
        String invalidXml = """
                <RegisterRequest>
                    <email>not-an-email</email>
                    <name>ab</name>
                    <password>123</password>
                </RegisterRequest>""";

        assertPlainTextResponse(api.registerRaw("application/xml", invalidXml), 400,
                "Registration's format incorrect.");
    }

    /*
     * spec [C]：「參考此 Handler Method 的配置，其中一項配置是『此 Handler Method』在回應時
     * 欲指定的 content-type」。UserController 於 class 層級配置為 application/json，
     * 因此即使請求以 XML 送進來，回應仍須是 JSON——A1-R2 的 API Document 才守得住。
     * 三個宣告層級之間的優先序另見 ProducesConfigurationE2ETest。
     */
    @Test
    @DisplayName("C/A1-R2 回應的 content-type 由 Handler Method 配置決定，不隨請求格式改變")
    void responseContentTypeShouldFollowHandlerConfiguration() {
        ApiResponse response = api.registerRaw("application/xml", REGISTER_XML);

        assertJsonResponse(response, 200);
    }

    @Test
    @DisplayName("C 未指定 content-type 時，回應為 application/json")
    void defaultsToJsonWhenContentTypeIsAbsent() {
        String token = api.registerAndGetToken("johnny@waterballsa.tw", "johnny", "MyNameIsJohnny123");

        assertJsonResponse(api.query(token), 200);
    }

    @Test
    @DisplayName("C 帶 charset 參數的 content-type 仍能正確對應到 JSON 插件")
    void contentTypeWithCharsetParameterIsNormalized() {
        ApiResponse response = api.registerRaw("application/json; charset=UTF-8",
                "{\"email\":\"johnny@waterballsa.tw\",\"name\":\"johnny\",\"password\":\"MyNameIsJohnny123\"}");

        assertJsonResponse(response, 200);
        assertEquals("johnny", response.json().get("name").asText());
    }

    @Test
    @DisplayName("C 非 ASCII 名稱在 UTF-8 下能完整往返")
    void nonAsciiNameSurvivesRoundTrip() {
        ApiResponse registered = api.register("ted@waterballsa.tw", "泰德的名字", "MyNameIsTed123");

        assertJsonResponse(registered, 200);
        assertEquals("泰德的名字", registered.json().get("name").asText());
        assertEquals("泰德的名字", api.query(registered.token()).json().get(0).get("name").asText());
    }

    @Test
    @DisplayName("C 尚未安裝插件的 Media type → 500，訊息指出不支援的 content-type")
    void unsupportedMediaTypeIsRejected() {
        // spec [C]：「如果遇到尚未支援的 content-type 格式，則此時會拋出例外，中斷請求。
        //            （請見章節 [D]，此時應該拋出 500 HTTP Status Code 表示例外）」
        assertPlainTextResponse(api.registerRaw("application/pdf", "whatever"), 500,
                "Unsupported content-type: application/pdf");
    }
}
