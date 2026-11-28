package demo.controller;

import java.util.Map;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/** Class-level @PreAuthorize protects every handler. */
@RestController
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {
    private final JdbcTemplate jdbcTemplate;

    public AdminController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // ok: java-spring-missing-auth-handler
    @GetMapping("/stats")
    public Map<String, Object> stats() {
        return jdbcTemplate.queryForMap("SELECT COUNT(*) AS users FROM users");
    }
}
