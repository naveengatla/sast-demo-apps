package demo.repository;

import java.util.List;
import java.util.Map;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class UserRepository {
    private final JdbcTemplate jdbcTemplate;

    public UserRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<Map<String, Object>> findByName(String name) {
        // codeql: sast-pack/java/sqli-cross-layer (input comes from UserController via UserService)
        return rawQuery("SELECT * FROM users WHERE name = '" + name + "'");
    }

    public List<Map<String, Object>> listSorted(String sort) {
        return rawQuery("SELECT id, name, email FROM users ORDER BY " + sort);
    }

    public List<Map<String, Object>> findByNameSafe(String name) {
        return jdbcTemplate.queryForList("SELECT * FROM users WHERE name = ?", name);
    }

    /** Project helper that runs a raw SQL string. Never build `sql` from user input. */
    public List<Map<String, Object>> rawQuery(String sql) {
        return jdbcTemplate.queryForList(sql);
    }
}
