package framework.plugins.db;

import java.sql.SQLException;

/**
 * 把受檢的 {@link SQLException} 轉成非受檢例外。
 * Repository 的介面是領域語彙，不該為了 JDBC 的實作細節在簽章上掛 throws SQLException；
 * 真出事時屬於系統故障，交給責任鏈尾端的 InternalServerErrorHandler 回 500 即可。
 */
public class DataAccessException extends RuntimeException {

    public DataAccessException(String message) {
        super(message);
    }

    public DataAccessException(String message, SQLException cause) {
        super(message, cause);
    }
}
