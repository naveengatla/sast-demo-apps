package demo.service;

import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
public class HttpHelper {
    private final RestTemplate restTemplate;

    public HttpHelper(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public String download(String url) {
        // codeql: sast-pack/java/ssrf-helper (url comes from FetchController /fetch)
        return restTemplate.getForObject(url, String.class);
    }
}
