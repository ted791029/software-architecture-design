package e2e;

import e2e.support.ApiResponse;
import e2e.support.E2ETestBase;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static e2e.support.SpecAssertions.assertJsonResponse;
import static e2e.support.SpecAssertions.assertNoContentResponse;
import static e2e.support.SpecAssertions.assertPlainTextResponse;
import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * spec A0 情境摘要：把四項使用案例串成一條完整旅程。
 *
 * 單一案例各自綠燈，不代表它們串起來還是對的——狀態會不會跨請求遺失、
 * 註冊當下發的權杖與登入後發的權杖是否等價、改名後的資料是否真的落地，
 * 都只有在這種連續流程裡才驗得出來。
 */
@DisplayName("A0 會員系統完整旅程")
class UserJourneyE2ETest extends E2ETestBase {

    @Test
    @DisplayName("註冊 → 以註冊權杖查詢 → 登入 → 改名 → 再查詢，資料逐步累積且一致")
    void completeMemberJourney() {
        // A1：johnny 註冊，取得編號 1 與可直接使用的權杖
        ApiResponse johnnyRegistered = api.register("johnny@waterballsa.tw", "johnny", "MyNameIsJohnny123");
        assertJsonResponse(johnnyRegistered, 200);
        assertEquals(1, johnnyRegistered.id());

        // A4：註冊當下的權杖即可查詢，不必先登入
        assertEquals(List.of("johnny"), namesOf(api.query(johnnyRegistered.token())));

        // A1：amy 註冊，編號接續為 2
        ApiResponse amyRegistered = api.register("amy@waterballsa.tw", "amyyy", "amypassword");
        assertEquals(2, amyRegistered.id());

        // A2：johnny 登入，取得的權杖與註冊時的權杖同樣有效
        ApiResponse loggedIn = api.login("johnny@waterballsa.tw", "MyNameIsJohnny123");
        assertJsonResponse(loggedIn, 200);
        String loginToken = loggedIn.token();
        assertJsonResponse(api.query(loginToken), 200);

        // A3：johnny 改自己的名稱成功，但改不了 amy 的
        assertNoContentResponse(api.rename(1, loginToken, "johnnyNew"));
        assertPlainTextResponse(api.rename(2, loginToken, "amyHacked"), 403, "Forbidden");

        // A4：改名結果確實落地，關鍵字查詢也跟著反映
        assertEquals(List.of("johnnyNew", "amyyy"), namesOf(api.query(loginToken)));
        assertEquals(List.of("johnnyNew"), namesOf(api.query(loginToken, "johnny")));
        assertEquals(List.of("amyyy"), namesOf(api.query(loginToken, "amy")));
        assertEquals(List.of(), namesOf(api.query(loginToken, "zzz")));

        // A2：改名不影響登入憑證
        assertJsonResponse(api.login("johnny@waterballsa.tw", "MyNameIsJohnny123"), 200);
        assertEquals("johnnyNew",
                api.login("johnny@waterballsa.tw", "MyNameIsJohnny123").json().get("name").asText());
    }

    @Test
    @DisplayName("兩位會員各自改名互不干擾，且改名後仍只能改自己")
    void twoMembersRenameIndependently() {
        String johnnyToken = api.registerAndGetToken("johnny@waterballsa.tw", "johnny", "MyNameIsJohnny123");
        String amyToken = api.registerAndGetToken("amy@waterballsa.tw", "amyyy", "amypassword");

        assertNoContentResponse(api.rename(1, johnnyToken, "johnnyNew"));
        assertNoContentResponse(api.rename(2, amyToken, "amyNew"));

        assertEquals(List.of("johnnyNew", "amyNew"), namesOf(api.query(johnnyToken)));
        assertPlainTextResponse(api.rename(1, amyToken, "stolen"), 403, "Forbidden");
        assertEquals(List.of("johnnyNew", "amyNew"), namesOf(api.query(amyToken)));
    }

    private static List<String> namesOf(ApiResponse response) {
        List<String> names = new ArrayList<>();
        response.json().forEach(node -> names.add(node.get("name").asText()));
        return names;
    }
}
