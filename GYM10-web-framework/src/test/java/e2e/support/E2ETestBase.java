package e2e.support;

import app.App;
import framework.plugins.db.JdbcTemplate;
import framework.plugins.db.h2.H2DataSourceAdapter;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.TestInstance;

import javax.sql.DataSource;
import java.util.UUID;

/**
 * 端對端測試的共同場景：把 {@link App} 這一份「正式啟動流程」原封不動地跑起來，
 * 再以真實 HTTP 請求打它。框架的路由、參數解析、序列化、異常處理與 IoC 生命週期
 * 全部都在受測範圍內，沒有任何一層被替換成測試替身。
 *
 * 隔離策略：
 *  - 通訊埠用 0，由作業系統挑空閒埠，於是不會撞到開發中正在跑的 8080。
 *  - 每個測試類別配一個名稱唯一的記憶體資料庫，類別之間互不可見。
 *  - 每個測試方法之前清空 users 並把自動編號歸零，spec A1「編號從 1 開始的流水號」
 *    才有辦法在任何執行順序下被驗證。
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public abstract class E2ETestBase {
    private static final String JDBC_USER = "sa";
    private static final String JDBC_PASSWORD = "";

    protected ApiClient api;

    private App app;
    private JdbcTemplate jdbcTemplate;

    @BeforeAll
    void startApplication() {
        DataSource dataSource = new H2DataSourceAdapter(uniqueJdbcUrl(), JDBC_USER, JDBC_PASSWORD);
        jdbcTemplate = new JdbcTemplate(dataSource);
        app = new App(0, dataSource);
        app.start();
        api = new ApiClient("http://localhost:" + app.getPort());
    }

    @AfterAll
    void stopApplication() {
        if (app != null) {
            app.stop();
        }
    }

    @BeforeEach
    void clearUsers() {
        jdbcTemplate.execute("DELETE FROM users");
        jdbcTemplate.execute("ALTER TABLE users ALTER COLUMN id RESTART WITH 1");
    }

    /** 長度剛好 length 的名稱，用來測 spec 的字數邊界。 */
    protected static String nameOfLength(int length) {
        return "n".repeat(length);
    }

    private static String uniqueJdbcUrl() {
        return "jdbc:h2:mem:e2e_" + UUID.randomUUID().toString().replace("-", "") + ";DB_CLOSE_DELAY=-1";
    }
}
