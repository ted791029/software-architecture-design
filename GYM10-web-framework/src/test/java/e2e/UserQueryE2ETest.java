package e2e;

import com.fasterxml.jackson.databind.JsonNode;
import e2e.support.ApiResponse;
import e2e.support.E2ETestBase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static e2e.support.SpecAssertions.assertJsonResponse;
import static e2e.support.SpecAssertions.assertPlainTextResponse;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * spec A4 用名稱關鍵字查詢會員。
 */
@DisplayName("A4 查詢會員")
class UserQueryE2ETest extends E2ETestBase {
    private String token;

    @BeforeEach
    void registerThreeUsers() {
        token = api.registerAndGetToken("johnny@waterballsa.tw", "johnny", "MyNameIsJohnny123");
        api.register("amy@waterballsa.tw", "amyyy", "amypassword");
        api.register("johnny2@waterballsa.tw", "johnnyTwo", "MyNameIsJohnny123");
    }

    @Test
    @DisplayName("A4-R3 未提供關鍵字 → 200 application/json，回傳所有會員")
    void queryAllUsers() {
        ApiResponse response = api.query(token);

        assertJsonResponse(response, 200);
        // spec A4-R3 的回應範例以「第 0 位、第 1 位…」列出會員，未明訂排序依據；
        // 實作依會員編號遞增，此處連同順序一起鎖定。
        assertEquals(List.of("johnny", "amyyy", "johnnyTwo"), namesOf(response));
    }

    @Test
    @DisplayName("A4-R3 提供關鍵字 → 只回傳名稱包含此關鍵字的會員")
    void queryByKeyword() {
        ApiResponse response = api.query(token, "johnny");

        assertJsonResponse(response, 200);
        assertEquals(List.of("johnny", "johnnyTwo"), namesOf(response));
    }

    @Test
    @DisplayName("A4-R3 關鍵字無人符合 → 200 且回傳空陣列（而非 404）")
    void queryWithNoMatchReturnsEmptyArray() {
        ApiResponse response = api.query(token, "zzz");

        assertJsonResponse(response, 200);
        assertAll(
                () -> assertTrue(response.json().isArray(), "回應應為 JSON 陣列：" + response.body()),
                () -> assertTrue(response.json().isEmpty(), "應為空陣列：" + response.body()));
    }

    @Test
    @DisplayName("A4-R3 關鍵字比對名稱的任意位置，不限於開頭")
    void keywordMatchesSubstringAnywhere() {
        assertEquals(List.of("johnnyTwo"), namesOf(api.query(token, "Two")));
        assertEquals(List.of("johnny", "johnnyTwo"), namesOf(api.query(token, "ohnny")));
    }

    @Test
    @DisplayName("A4 關鍵字比對區分大小寫（spec 未規定，此處鎖定實作現況）")
    void keywordMatchingIsCaseSensitive() {
        // spec A4-R3 只說「名稱包含此關鍵字」，並未交代大小寫是否視為相同；
        // 實作透過 SQL LIKE 比對，行為是區分大小寫。若日後決定改為不分大小寫，這條會先亮紅燈。
        assertEquals(List.of(), namesOf(api.query(token, "JOHNNY")));
    }

    @Test
    @DisplayName("A4-R3 關鍵字中的 % 與 _ 視為字面字元，不是萬用字元")
    void keywordWildcardCharactersAreEscaped() {
        assertEquals(List.of(), namesOf(api.query(token, "%")),
                "若 % 被當成萬用字元，這裡會錯誤地回傳全部會員");
        assertEquals(List.of(), namesOf(api.query(token, "_")));

        api.register("odd@waterballsa.tw", "100%name", "password");
        assertEquals(List.of("100%name"), namesOf(api.query(token, "100%")));
    }

    @Test
    @DisplayName("A4-R3 查詢結果只包含編號、郵件與名稱，不含密碼與權杖")
    void queryResultExposesOnlyPublicFields() {
        ApiResponse response = api.query(token);

        JsonNode first = response.json().get(0);
        assertAll(
                () -> assertEquals(3, first.size(), "每筆只該有 id / email / name：" + first),
                () -> assertTrue(first.has("id")),
                () -> assertTrue(first.has("email")),
                () -> assertTrue(first.has("name")),
                () -> assertFalse(first.has("password")),
                () -> assertFalse(first.has("token")));
    }

    @Test
    @DisplayName("A4-R2 未攜帶權杖 → 401 text/plain \"Can't authenticate who you are.\"")
    void rejectQueryWithoutToken() {
        assertPlainTextResponse(api.queryWithoutAuthorization(), 401, "Can't authenticate who you are.");
    }

    @Test
    @DisplayName("A4-R2 權杖格式不正確 → 401")
    void rejectQueryWithBrokenToken() {
        assertPlainTextResponse(api.queryWithAuthorization("Bearer abc.def.ghi"), 401,
                "Can't authenticate who you are.");
    }

    @Test
    @DisplayName("A4-R1 請求未帶 content-type 時，回應仍為 application/json")
    void respondsWithJsonEvenWhenRequestHasNoContentType() {
        // ApiClient 的 query() 刻意不送 content-type：spec A4-R1 的請求並不要求提供它
        assertJsonResponse(api.query(token), 200);
    }

    @Test
    @DisplayName("A4 註冊當下取得的權杖即可查詢（依賴實作在註冊回應中額外附上 token）")
    void registrationTokenIsUsableWithoutLogin() {
        // spec A4 只要求「攜帶合法的會員權杖」，並未規定權杖從哪裡來；
        // 註冊回應附帶 token 是實作對 A1-R2 的加法，這條測試因此與那項加法綁在一起。
        String freshToken = api.registerAndGetToken("direct@waterballsa.tw", "direct", "directpass");

        assertJsonResponse(api.query(freshToken), 200);
    }

    private static List<String> namesOf(ApiResponse response) {
        List<String> names = new ArrayList<>();
        response.json().forEach(node -> names.add(node.get("name").asText()));
        return names;
    }
}
