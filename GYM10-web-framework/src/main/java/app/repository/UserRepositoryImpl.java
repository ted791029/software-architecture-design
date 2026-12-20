package app.repository;

import app.model.User;
import framework.core.annotation.compose.Repository;
import framework.core.annotation.meta.Scope;
import framework.core.ioc.ProxyMode;
import framework.plugins.db.JdbcTemplate;
import framework.plugins.db.RowMapper;
import framework.plugins.db.SqlLike;
import framework.scope.HttpRequestScope;

import java.util.List;


@Repository
@Scope(value = HttpRequestScope.class, proxyMode = ProxyMode.INTERFACES)
public class UserRepositoryImpl implements UserRepository {
    private static final String COLUMNS = "id, email, name, password";
    private static final String INSERT =
            "INSERT INTO users (email, name, password) VALUES (?, ?, ?)";
    private static final String SELECT_BY_EMAIL =
            "SELECT " + COLUMNS + " FROM users WHERE email = ?";
    private static final String SELECT_BY_EMAIL_AND_PASSWORD =
            "SELECT " + COLUMNS + " FROM users WHERE email = ? AND password = ?";
    private static final String SELECT_BY_ID =
            "SELECT " + COLUMNS + " FROM users WHERE id = ?";
    private static final String SELECT_ALL =
            "SELECT " + COLUMNS + " FROM users ORDER BY id";
    private static final String SELECT_BY_NAME_LIKE =
            "SELECT " + COLUMNS + " FROM users WHERE name LIKE ? " + SqlLike.ESCAPE_CLAUSE + " ORDER BY id";
    private static final String UPDATE =
            "UPDATE users SET email = ?, name = ?, password = ? WHERE id = ?";

    
    private static final RowMapper<User> USER_MAPPER = resultSet -> new User(
            resultSet.getInt("id"),
            resultSet.getString("email"),
            resultSet.getString("name"),
            resultSet.getString("password"));

    private final JdbcTemplate jdbcTemplate;

    public UserRepositoryImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public User register(String email, String name, String password) {
        int id = jdbcTemplate.insertReturningKey(INSERT, email, name, password);
        return new User(id, email, name, password);
    }

    @Override
    public User findByEmail(String email) {
        return jdbcTemplate.queryOne(SELECT_BY_EMAIL, USER_MAPPER, email);
    }

    @Override
    public User findByEmailAndPassword(String email, String password) {
        return jdbcTemplate.queryOne(SELECT_BY_EMAIL_AND_PASSWORD, USER_MAPPER, email, password);
    }

    @Override
    public User findById(int id) {
        return jdbcTemplate.queryOne(SELECT_BY_ID, USER_MAPPER, id);
    }

    @Override
    public void update(User user) {
        jdbcTemplate.update(UPDATE, user.getEmail(), user.getName(), user.getPassword(), user.getId());
    }

    @Override
    public List<User> findAll() {
        return jdbcTemplate.queryAll(SELECT_ALL, USER_MAPPER);
    }

    @Override
    public List<User> findByNameContaining(String keyword) {
        return jdbcTemplate.queryAll(SELECT_BY_NAME_LIKE, USER_MAPPER, SqlLike.contains(keyword));
    }
}
