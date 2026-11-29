package demo.controller;

import demo.service.UserService;
import java.util.List;
import java.util.Map;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

/** SQL injection: same-file (Semgrep) and across controller → service → repository (CodeQL). */
@RestController
@RequestMapping("/users")
public class UserController {
    private final JdbcTemplate jdbcTemplate;
    private final UserService userService;

    public UserController(JdbcTemplate jdbcTemplate, UserService userService) {
        this.jdbcTemplate = jdbcTemplate;
        this.userService = userService;
    }

    @GetMapping("/by-email")
    public List<Map<String, Object>> byEmail(@RequestParam String email) {
        // ruleid: java-spring-sqli-taint
        return jdbcTemplate.queryForList("SELECT * FROM users WHERE email = '" + email + "'");
    }

    @GetMapping("/by-email-safe")
    public List<Map<String, Object>> byEmailSafe(@RequestParam String email) {
        // ok: java-spring-sqli-taint
        return jdbcTemplate.queryForList("SELECT * FROM users WHERE email = ?", email);
    }

    @GetMapping("/search")
    public List<Map<String, Object>> search(@RequestParam String name) {
        return userService.find(name);
    }

    @GetMapping
    public List<Map<String, Object>> list(@RequestParam(defaultValue = "id") String sort) {
        return userService.listSorted(sort);
    }

    @GetMapping("/search-safe")
    public List<Map<String, Object>> searchSafe(@RequestParam String name) {
        return userService.findSafe(name);
    }
}
