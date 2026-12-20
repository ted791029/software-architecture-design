package e2e;

import e2e.support.ApiResponse;
import e2e.support.E2ETestBase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.stream.Stream;

import static e2e.support.SpecAssertions.assertJsonResponse;
import static e2e.support.SpecAssertions.assertNoContentResponse;
import static e2e.support.SpecAssertions.assertPlainTextResponse;
import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * spec A3 會員修改名稱。
 */
@DisplayName("A3 會員修改名稱")
class UserRenameE2ETest extends E2ETestBase {
    private static final String JOHNNY_EMAIL = "johnny@waterballsa.tw";
    private static final String JOHNNY_PASSWORD = "MyNameIsJohnny123";
    /** 用來表達「這個案例根本不帶 Authorization 標頭」，避免與「標頭存在但值為空」混為一談。 */
    private static final String NO_HEADER = null;

    private String johnnyToken;

    @BeforeEach
    void registerTwoUsers() {
        johnnyToken = api.registerAndGetToken(JOHNNY_EMAIL, "johnny", JOHNNY_PASSWORD);
        api.register("amy@waterballsa.tw", "amyyy", "amypassword");
    }

    @Test
    @DisplayName("A3-R4 修改成功 → 204，且不帶 content-type / content-encoding 與主體")
    void renameSuccessfully() {
        assertNoContentResponse(api.rename(1, johnnyToken, "johnnyNew"));
    }

    @Test
    @DisplayName("A3-R4 修改成功後，查詢會看到新名稱")
    void renamedNameIsVisibleInQuery() {
        api.rename(1, johnnyToken, "johnnyNew");

        ApiResponse response = api.query(johnnyToken, "johnnyNew");

        assertJsonResponse(response, 200);
        assertEquals(1, response.json().size(), "應只有一筆符合：" + response.body());
        assertEquals("johnnyNew", response.json().get(0).get("name").asText());
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("invalidAuthorizations")
    @DisplayName("A3-R2 身份權杖無法解析 → 401 text/plain \"Can't authenticate who you are.\"")
    void rejectUnauthenticatedRequest(String description, String authorization) {
        ApiResponse response = authorization == NO_HEADER
                ? api.renameWithoutAuthorization(1, "johnnyNew")
                : api.renameWithAuthorization(1, authorization, "johnnyNew");

        assertPlainTextResponse(response, 401, "Can't authenticate who you are.");
    }

    static Stream<Arguments> invalidAuthorizations() {
        return Stream.of(
                Arguments.of("完全沒有 Authorization 標頭", NO_HEADER),
                Arguments.of("標頭存在但值為空字串", ""),
                Arguments.of("只有 Bearer 沒有權杖", "Bearer"),
                Arguments.of("Bearer 之後只有空白", "Bearer "),
                Arguments.of("權杖不是合法的 JWT 結構", "Bearer abc.def.ghi"),
                Arguments.of("權杖不含任何分隔符", "Bearer notatokenatall"),
                Arguments.of("不是 Bearer 這個驗證方案", "Basic am9obm55OjEyMw=="),
                Arguments.of("缺少 Bearer 前綴", "johnny-token"));
    }

    @Test
    @DisplayName("A3-R2 權杖被篡改（簽章不符）→ 401")
    void rejectTamperedToken() {
        String tampered = johnnyToken.substring(0, johnnyToken.length() - 2) + "xy";

        assertPlainTextResponse(api.rename(1, tampered, "johnnyNew"), 401,
                "Can't authenticate who you are.");
    }

    @Test
    @DisplayName("A3-R3 修改其他會員的名稱 → 403 text/plain \"Forbidden\"")
    void rejectRenamingOtherUser() {
        assertPlainTextResponse(api.rename(2, johnnyToken, "amyHacked"), 403, "Forbidden");
    }

    @Test
    @DisplayName("A3 修改不存在的會員 → 403（spec 未涵蓋此情境，此處鎖定實作現況）")
    void rejectRenamingNonExistingUser() {
        // spec A3 只描述「修改對象為其他用戶」時回 403，沒有交代對象根本不存在時該如何回應。
        // 實作的判斷是「權杖的會員編號與路徑上的編號不同即 403」，於是不存在的編號也落在 403。
        assertPlainTextResponse(api.rename(999, johnnyToken, "ghostName"), 403, "Forbidden");
    }

    @Test
    @DisplayName("A3 權限檢查先於名稱格式檢查：改別人且名稱過短時回 403")
    void authorizationIsCheckedBeforeNameFormat() {
        assertPlainTextResponse(api.rename(2, johnnyToken, "ab"), 403, "Forbidden");
    }

    @Test
    @DisplayName("A3-R3 被拒絕的修改不應真的改到任何人的名稱")
    void rejectedRenameLeavesDataUntouched() {
        api.rename(2, johnnyToken, "amyHacked");

        ApiResponse response = api.query(johnnyToken);

        assertEquals("johnny", response.json().get(0).get("name").asText());
        assertEquals("amyyy", response.json().get(1).get("name").asText());
    }

    @ParameterizedTest(name = "新名稱長度 = {0}")
    @ValueSource(ints = {0, 1, 4, 33, 50})
    @DisplayName("A3-R5 名稱長度不正確 → 400 text/plain \"Name's format invalid.\"")
    void rejectInvalidNameLength(int length) {
        assertPlainTextResponse(api.rename(1, johnnyToken, nameOfLength(length)), 400,
                "Name's format invalid.");
    }

    @ParameterizedTest(name = "新名稱長度 = {0}")
    @ValueSource(ints = {5, 6, 32})
    @DisplayName("A3-R5 名稱長度在 5~32 之間 → 204")
    void acceptValidNameLength(int length) {
        assertNoContentResponse(api.rename(1, johnnyToken, nameOfLength(length)));
    }

    @Test
    @DisplayName("A3-R1 缺少 newName 欄位 → 400 text/plain \"Name's format invalid.\"")
    void rejectMissingNewName() {
        ApiResponse response = api.send("PATCH", "/api/users/1", "application/json", "{}",
                "Bearer " + johnnyToken);

        assertPlainTextResponse(response, 400, "Name's format invalid.");
    }
}
