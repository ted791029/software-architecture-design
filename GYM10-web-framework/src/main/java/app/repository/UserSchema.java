package app.repository;

import framework.plugins.db.JdbcTemplate;


public final class UserSchema {
    private static final String CREATE_TABLE = """
            CREATE TABLE IF NOT EXISTS users (
                id       INT          AUTO_INCREMENT PRIMARY KEY,
                email    VARCHAR(255) NOT NULL UNIQUE,
                name     VARCHAR(255) NOT NULL,
                password VARCHAR(255) NOT NULL
            )
            """;

    private UserSchema() {
    }

    public static void create(JdbcTemplate jdbcTemplate) {
        jdbcTemplate.execute(CREATE_TABLE);
    }
}
