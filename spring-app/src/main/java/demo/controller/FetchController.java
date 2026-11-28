package demo.controller;

import demo.service.HttpHelper;
import java.net.URI;
import java.util.Set;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;

/** SSRF: same-file (Semgrep) and through HttpHelper in another file (CodeQL). */
@RestController
public class FetchController {
    private static final Set<String> ALLOWED_HOSTS = Set.of("api.github.com");
    private final RestTemplate restTemplate;
    private final HttpHelper httpHelper;

    public FetchController(RestTemplate restTemplate, HttpHelper httpHelper) {
        this.restTemplate = restTemplate;
        this.httpHelper = httpHelper;
    }

    @GetMapping("/fetch-direct")
    public String fetchDirect(@RequestParam String url) {
        // ruleid: java-spring-ssrf-taint
        return restTemplate.getForObject(url, String.class);
    }

    @GetMapping("/fetch")
    public String fetch(@RequestParam String url) {
        return httpHelper.download(url);
    }

    @GetMapping("/fetch-safe")
    public String fetchSafe(@RequestParam String url) {
        if (!ALLOWED_HOSTS.contains(URI.create(url).getHost())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "host not allowed");
        }
        // ok: java-spring-ssrf-taint
        return httpHelper.download(url);
    }
}
