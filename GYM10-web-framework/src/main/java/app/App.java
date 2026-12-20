package app;

import app.repository.UserSchema;
import framework.WebApplicationFacade;
import framework.plugins.db.JdbcTemplate;
import framework.plugins.db.h2.H2DataSourceAdapter;
import framework.plugins.server.httpServer.HttpServerAdapter;

import javax.sql.DataSource;


public class App {
    private static final int DEFAULT_PORT = 8080;
    private static final String DEFAULT_JDBC_URL = "jdbc:h2:mem:dojo10;DB_CLOSE_DELAY=-1";
    private static final String JDBC_USER = "sa";
    private static final String JDBC_PASSWORD = "";

    private final int port;
    private final DataSource dataSource;

    private WebApplicationFacade webApplication;
    private HttpServerAdapter httpServerAdapter;

    public App() {
        this(DEFAULT_PORT, defaultDataSource());
    }

    
    public App(int port, DataSource dataSource) {
        this.port = port;
        this.dataSource = dataSource;
    }

    public static void main(String[] args) {
        new App().start();
    }

    public static DataSource defaultDataSource() {
        return new H2DataSourceAdapter(DEFAULT_JDBC_URL, JDBC_USER, JDBC_PASSWORD);
    }

    public void start() {
        httpServerAdapter = new HttpServerAdapter(port);
        webApplication = new WebApplicationFacade(httpServerAdapter);

        JdbcTemplate jdbcTemplate = webApplication.registerDataSource(dataSource);
        UserSchema.create(jdbcTemplate);

        webApplication.scan("app");
        webApplication.start();
    }

    public void stop() {
        if (webApplication != null) {
            webApplication.stop();
        }
    }

    public int getPort() {
        if (httpServerAdapter == null) {
            throw new IllegalStateException("Application has not been started yet");
        }
        return httpServerAdapter.getPort();
    }
}
