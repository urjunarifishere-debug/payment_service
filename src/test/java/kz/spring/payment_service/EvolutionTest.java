package kz.spring.payment_service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;

@SpringBootTest
@AutoConfigureMockMvc
class EvolutionTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    org.springframework.security.provisioning.InMemoryUserDetailsManager users;

    @Autowired
    org.springframework.security.crypto.password.PasswordEncoder encoder;

    @Test
    void hashesPassword() throws Exception {
        mvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"hashcheck\",\"password\":\"SampleTest123!\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.role").value("USER"))
                .andExpect(jsonPath("$.passwordHash").doesNotExist());
        String hash = users.loadUserByUsername("hashcheck").getPassword();
        org.assertj.core.api.Assertions.assertThat(hash).startsWith("{bcrypt}").isNotEqualTo("SampleTest123!");
        org.assertj.core.api.Assertions.assertThat(encoder.matches("SampleTest123!", hash)).isTrue();
    }

    @Test
    void v1Contract() throws Exception {
        mvc.perform(get("/api/v1/payments/1").with(httpBasic("user1", "password1")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.clientName").value("Айгерим Кельдиярова"))
                .andExpect(jsonPath("$.firstName").doesNotExist())
                .andExpect(header().exists("Deprecation"))
                .andExpect(header().exists("Sunset"))
                .andExpect(header().exists("Link"));
    }

    @Test
    void v2Contract() throws Exception {
        mvc.perform(get("/api/v2/payments/1").with(httpBasic("user1", "password1")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("Айгерим"))
                .andExpect(jsonPath("$.lastName").value("Кельдиярова"))
                .andExpect(jsonPath("$.paymentDate").exists())
                .andExpect(jsonPath("$.clientName").doesNotExist());
    }

    @Test
    void anonymous() throws Exception {
        mvc.perform(get("/api/v2/payments/1"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value("Unauthorized"));
    }

    @Test
    void foreign() throws Exception {
        for (String v : new String[]{"v1", "v2"})
            mvc.perform(get("/api/" + v + "/payments/1").with(httpBasic("user2", "password2")))
                    .andExpect(status().isForbidden())
                    .andExpect(jsonPath("$.error").value("Forbidden"));
    }

    @Test
    void listAndAdmin() throws Exception {
        mvc.perform(get("/api/v2/payments?size=2").with(httpBasic("user1", "password1")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[1].id").value(3));
        mvc.perform(delete("/api/v2/payments/1").with(httpBasic("user1", "password1")))
                .andExpect(status().isForbidden());
    }

    @Test
    void invalid() throws Exception {
        mvc.perform(post("/api/v2/payments")
                        .with(httpBasic("user1", "password1"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"firstName\":\"\",\"lastName\":\"A\",\"amount\":-1}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void create() throws Exception {
        mvc.perform(post("/api/v2/payments")
                        .with(httpBasic("user1", "password1"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"firstName\":\"A\",\"lastName\":\"B\",\"amount\":100}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.firstName").value("A"))
                .andExpect(jsonPath("$.owner").doesNotExist());
    }

    @Test
    void adminReads() throws Exception {
        mvc.perform(get("/api/v2/payments/2").with(httpBasic("admin", "adminpass")))
                .andExpect(status().isOk());
        mvc.perform(get("/actuator/env").with(httpBasic("admin", "adminpass")))
                .andExpect(status().isForbidden());
    }

    @Test
    void basicAuthWorksOnBothVersions() throws Exception {
        for (String version : new String[]{"v1", "v2"}) {
            mvc.perform(get("/api/" + version + "/payments/1")
                            .with(httpBasic("user1", "password1")))
                    .andExpect(status().isOk());
            mvc.perform(get("/api/" + version + "/payments/1")
                            .with(httpBasic("user1", "wrong-demo-password")))
                    .andExpect(status().isUnauthorized());
        }
    }

    @Test
    void health() throws Exception {
        mvc.perform(get("/actuator/health"))
                .andExpect(status().isOk());
    }
}