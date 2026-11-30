package com.koyof.KoyoTask;

import com.koyof.KoyoTask.infrastructure.adapter.out.persistence.SpringDataUserRepository;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.Arrays;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class KoyoTaskApplicationTests {
    private static final String PASSWORD = "OpenF1234!";

    @Autowired
    private MockMvc mvc;

    @Autowired
    private SpringDataUserRepository users;

    @Test
    void anonymousSessionBootstrapReturnsCsrfCookie() throws Exception {
        MvcResult result = mvc.perform(get("/api/session").servletPath("/api"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.user").doesNotExist())
                .andExpect(jsonPath("$.hasProjectInitializer").value(false))
                .andReturn();

        assertThat(cookie(result, "OPENF-XSRF-TOKEN").getValue()).isNotBlank();
    }

    @Test
    void mutationsRequireCsrf() throws Exception {
        mvc.perform(post("/api/session/register").servletPath("/api")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registrationJson("csrf@example.com")))
                .andExpect(status().isForbidden())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(403));
    }

    @Test
    void registrationRequiresPasswordBetweenSixAndTwentyCharacters() throws Exception {
        Cookie csrf = bootstrapCsrf();
        for (String password : new String[]{"12345", "123456789012345678901"}) {
            mvc.perform(post("/api/session/register").servletPath("/api")
                            .cookie(csrf)
                            .header("X-XSRF-TOKEN", csrf.getValue())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(registrationJson("password-policy@example.com", password)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.errors.password").exists());
        }
    }

    @Test
    void registrationStoresOnlyPasswordHashAndCreatesRestorableSession() throws Exception {
        ClientSession client = register("session@example.com");

        var stored = users.findByEmail("session@example.com").orElseThrow();
        assertThat(stored.getPasswordHash()).startsWith("{bcrypt}").isNotEqualTo(PASSWORD);

        mvc.perform(get("/api/session").servletPath("/api").cookie(client.session()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.user.email").value("session@example.com"))
                .andExpect(jsonPath("$.user.name").value("Ada"))
                .andExpect(jsonPath("$.user.lastName").value("Lovelace"))
                .andExpect(jsonPath("$.hasProjectInitializer").value(false));
    }

    @Test
    void sessionReportsWhenTheFirstProjectHasBeenInitialized() throws Exception {
        ClientSession client = register("initializer@example.com");

        mvc.perform(post("/api/v1/projects").servletPath("/api")
                        .cookie(client.session(), client.csrf())
                        .header("X-XSRF-TOKEN", client.csrf().getValue())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"Empresa","description":"Proyecto inicial"}
                                """))
                .andExpect(status().isCreated());

        mvc.perform(get("/api/session").servletPath("/api").cookie(client.session()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.hasProjectInitializer").value(true));
    }

    @Test
    void invalidCredentialsReturnGenericUnauthorizedProblem() throws Exception {
        register("login@example.com");
        Cookie csrf = bootstrapCsrf();

        mvc.perform(post("/api/session/login").servletPath("/api")
                        .cookie(csrf)
                        .header("X-XSRF-TOKEN", csrf.getValue())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"login@example.com","password":"this password is wrong"}
                                """))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value("Las credenciales no son válidas"))
                .andExpect(content().string(org.hamcrest.Matchers.not(
                        org.hamcrest.Matchers.containsString("login@example.com"))));
    }

    @Test
    void protectedResourcesRequireAuthenticationAndOwnership() throws Exception {
        mvc.perform(get("/api/v1/projects").servletPath("/api"))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));

        ClientSession owner = register("owner@example.com");
        MvcResult created = mvc.perform(post("/api/v1/projects").servletPath("/api")
                        .cookie(owner.session(), owner.csrf())
                        .header("X-XSRF-TOKEN", owner.csrf().getValue())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"Empresa","description":"Proyecto privado"}
                                """))
                .andExpect(status().isCreated())
                .andReturn();
        long projectId = Long.parseLong(com.jayway.jsonpath.JsonPath.read(
                created.getResponse().getContentAsString(), "$.id").toString());

        ClientSession outsider = register("outsider@example.com");
        mvc.perform(get("/api/v1/projects/{projectId}", projectId).servletPath("/api")
                        .cookie(outsider.session()))
                .andExpect(status().isForbidden());
    }

    @Test
    void logoutInvalidatesTheServerSideSession() throws Exception {
        ClientSession client = register("logout@example.com");

        mvc.perform(post("/api/session/logout").servletPath("/api")
                        .cookie(client.session(), client.csrf())
                        .header("X-XSRF-TOKEN", client.csrf().getValue()))
                .andExpect(status().isNoContent());

        mvc.perform(get("/api/session").servletPath("/api").cookie(client.session()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.user").doesNotExist());
    }

    private ClientSession register(String email) throws Exception {
        Cookie csrf = bootstrapCsrf();
        MvcResult result = mvc.perform(post("/api/session/register").servletPath("/api")
                        .cookie(csrf)
                        .header("X-XSRF-TOKEN", csrf.getValue())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registrationJson(email)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.user.email").value(email))
                .andExpect(jsonPath("$.hasProjectInitializer").value(false))
                .andReturn();
        return new ClientSession(cookie(result, "KOYOSESSION"), cookie(result, "OPENF-XSRF-TOKEN"));
    }

    private Cookie bootstrapCsrf() throws Exception {
        return cookie(mvc.perform(get("/api/session").servletPath("/api"))
                        .andExpect(status().isOk()).andReturn(),
                "OPENF-XSRF-TOKEN");
    }

    private Cookie cookie(MvcResult result, String name) {
        return Arrays.stream(result.getResponse().getCookies())
                .filter(candidate -> name.equals(candidate.getName()))
                .filter(candidate -> candidate.getValue() != null && !candidate.getValue().isBlank())
                .reduce((first, last) -> last)
                .orElseThrow(() -> new AssertionError("No se recibió la cookie " + name));
    }

    private String registrationJson(String email) {
        return registrationJson(email, PASSWORD);
    }

    private String registrationJson(String email, String password) {
        return """
                {"name":"Ada","last_name":"Lovelace","email":"%s","password":"%s"}
                """.formatted(email, password);
    }

    private record ClientSession(Cookie session, Cookie csrf) {
    }
}
