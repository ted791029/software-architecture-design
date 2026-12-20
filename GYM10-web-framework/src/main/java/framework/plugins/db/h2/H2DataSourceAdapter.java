package framework.plugins.db.h2;

import javax.sql.DataSource;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.SQLFeatureNotSupportedException;
import java.util.logging.Logger;

/**
 * 以 H2 實作 {@link DataSource}：把「用哪一套資料庫、連線字串長什麼樣」收斂在插件裡。
 * 應用程式端只認 javax.sql.DataSource 這個標準介面，日後換成別的資料庫（或換成自幹的
 * in-memory JDBC 驅動）時，只需在組合根換一行，repository 的 SQL 與 JDBC 程式碼不必動。
 *
 * 每次 getConnection() 都開一條新連線，交由呼叫端 close()；連線池不在本框架的守備範圍內。
 */
public class H2DataSourceAdapter implements DataSource {
    private final String url;
    private final String user;
    private final String password;

    public H2DataSourceAdapter(String url, String user, String password) {
        this.url = url;
        this.user = user;
        this.password = password;
    }

    @Override
    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    @Override
    public Connection getConnection(String username, String password) throws SQLException {
        return DriverManager.getConnection(url, username, password);
    }

    @Override
    public PrintWriter getLogWriter() {
        return DriverManager.getLogWriter();
    }

    @Override
    public void setLogWriter(PrintWriter out) {
        DriverManager.setLogWriter(out);
    }

    @Override
    public void setLoginTimeout(int seconds) {
        DriverManager.setLoginTimeout(seconds);
    }

    @Override
    public int getLoginTimeout() {
        return DriverManager.getLoginTimeout();
    }

    /**
     * 本實作未接上 java.util.logging，依 JDBC 規範以此例外表態，而非回傳 null 讓呼叫端誤判。
     */
    @Override
    public Logger getParentLogger() throws SQLFeatureNotSupportedException {
        throw new SQLFeatureNotSupportedException(
                getClass().getSimpleName() + " does not support getParentLogger()");
    }

    @Override
    public <T> T unwrap(Class<T> iface) throws SQLException {
        if (!iface.isInstance(this)) {
            throw new SQLException(getClass().getName() + " is not a wrapper for " + iface.getName());
        }
        return iface.cast(this);
    }

    @Override
    public boolean isWrapperFor(Class<?> iface) {
        return iface.isInstance(this);
    }
}
