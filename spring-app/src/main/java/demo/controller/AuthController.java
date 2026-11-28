package demo.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

/** Secrets in logs. */
@RestController
public class AuthController {
    private static final Logger log = LoggerFactory.getLogger(AuthController.class);

    @PostMapping("/login")
    public String login(@RequestParam String username, @RequestParam String password) {
        // ruleid: java-spring-secrets-in-logs-sensitive-name
        log.info("login attempt {} / {}", username, password);
        // ok: java-spring-secrets-in-logs-sensitive-name
        log.info("login attempt for {}", username);
        return "use HTTP Basic";
    }
}
