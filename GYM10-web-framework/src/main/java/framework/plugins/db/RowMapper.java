package framework.plugins.db;

import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * 「一列資料怎麼變成領域物件」是應用程式的知識，框架只負責把游標推到該列上。
 * 允許拋出 {@link SQLException}，是為了讓實作端能直接用 ResultSet 的取值方法而不必自行 try/catch；
 * 例外一律由 {@link JdbcTemplate} 統一轉成 {@link DataAccessException}。
 */
@FunctionalInterface
public interface RowMapper<T> {

    T map(ResultSet resultSet) throws SQLException;
}
