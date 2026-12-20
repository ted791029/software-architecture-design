package framework.plugins.db;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * 把 JDBC 的樣板收斂在框架裡：借還連線、開 PreparedStatement、依序綁參數、走訪 ResultSet、
 * 關閉資源，並把受檢的 {@link SQLException} 轉成 {@link DataAccessException}。
 *
 * 這些步驟每個 repository 都一模一樣，留在應用程式端只會被複製很多份；
 * 收進來之後，repository 只剩下自己真正的知識——SQL，以及一列資料怎麼變成領域物件
 * （{@link RowMapper}）。
 *
 * 參數一律走 PreparedStatement 的 ? 佔位符，不做字串拼接，SQL injection 因此沒有著力點。
 */
public class JdbcTemplate {
    private final DataSource dataSource;

    public JdbcTemplate(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    /**
     * 不帶參數、也不在意影響筆數的敘述，典型用途是 DDL。
     */
    public void execute(String sql) {
        try (Connection connection = dataSource.getConnection();
             Statement statement = connection.createStatement()) {
            statement.execute(sql);
        } catch (SQLException e) {
            throw new DataAccessException("執行 SQL 失敗：" + sql, e);
        }
    }

    /**
     * 查無資料時回傳 null，而非拋例外：「找不到」對呼叫端是正常結果，不是故障。
     * 結果多於一列時只取第一列，由 SQL 自己以條件或 ORDER BY 決定取哪一列。
     */
    public <T> T queryOne(String sql, RowMapper<T> rowMapper, Object... parameters) {
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            bind(statement, parameters);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? rowMapper.map(resultSet) : null;
            }
        } catch (SQLException e) {
            throw new DataAccessException("查詢失敗：" + sql, e);
        }
    }

    public <T> List<T> queryAll(String sql, RowMapper<T> rowMapper, Object... parameters) {
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            bind(statement, parameters);
            try (ResultSet resultSet = statement.executeQuery()) {
                List<T> results = new ArrayList<>();
                while (resultSet.next()) {
                    results.add(rowMapper.map(resultSet));
                }
                return results;
            }
        } catch (SQLException e) {
            throw new DataAccessException("查詢失敗：" + sql, e);
        }
    }

    /**
     * @return 受影響的筆數；是否把 0 筆視為錯誤，由呼叫端依領域語意決定
     */
    public int update(String sql, Object... parameters) {
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            bind(statement, parameters);
            return statement.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("異動失敗：" + sql, e);
        }
    }

    /**
     * 主鍵改由資料庫產生時，得把它撈回來交給呼叫端，之後才有辦法再找回同一筆。
     * 取不到代表這張表根本沒有自動產生的主鍵，屬於 SQL 與資料表對不上，直接讓它爆。
     */
    public int insertReturningKey(String sql, Object... parameters) {
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bind(statement, parameters);
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (!keys.next()) {
                    throw new DataAccessException("新增後取不到自動產生的主鍵：" + sql);
                }
                return keys.getInt(1);
            }
        } catch (SQLException e) {
            throw new DataAccessException("新增失敗：" + sql, e);
        }
    }

    /**
     * JDBC 的參數索引從 1 開始，這個 off-by-one 只在這裡出現一次。
     */
    private void bind(PreparedStatement statement, Object... parameters) throws SQLException {
        for (int i = 0; i < parameters.length; i++) {
            statement.setObject(i + 1, parameters[i]);
        }
    }
}
