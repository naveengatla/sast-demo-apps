package demo;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

@SpringBootTest
class SmokeTest {
    @Autowired
    private WebApplicationContext context;
    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
    }

    @Test
    void healthIsPublic() throws Exception {
        mvc.perform(get("/health")).andExpect(status().isOk());
    }

    @Test
    void adminStatsRequiresCredentials() throws Exception {
        mvc.perform(get("/admin/stats")).andExpect(status().isUnauthorized());
    }

    @Test
    void adminStatsWithCredentials() throws Exception {
        mvc.perform(get("/admin/stats").with(httpBasic("demo", "demo-FAKE"))).andExpect(status().isOk());
    }

    @Test
    void nameLookupTreatsInputAsAParameter() throws Exception {
        mvc.perform(get("/users/search").param("name", "' OR '1'='1"))
                .andExpect(status().isOk())
                .andExpect(result -> {
                    String body = result.getResponse().getContentAsString();
                    if (!body.equals("[]")) {
                        throw new AssertionError("Expected no rows for non-existent literal name, got: " + body);
                    }
                });
    }
}
