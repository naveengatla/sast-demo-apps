package demo.controller;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/** Missing authorization: one handler forgot its @PreAuthorize. */
@RestController
public class OpsController {
    private final JdbcTemplate jdbcTemplate;

    public OpsController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // ruleid: java-spring-missing-auth-handler
    @DeleteMapping("/ops/users/{id}")
    public void deleteUser(@PathVariable long id) {
        jdbcTemplate.update("DELETE FROM users WHERE id = ?", id);
    }

    // ok: java-spring-missing-auth-handler
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/ops/reindex")
    public String reindex() {
        return "reindexed";
    }

    // nosemgrep: java-spring-missing-auth-handler -- public endpoint
    @GetMapping("/health")
    public String health() {
        return "ok";
    }
}
