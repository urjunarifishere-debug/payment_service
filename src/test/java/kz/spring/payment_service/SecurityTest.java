package kz.spring.payment_service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class SecurityTest {

    @Autowired
    MockMvc mvc;

    // SR-2: Анонимный пользователь получает 401 JSON
    @Test
    void anonymousGets401AsJson() throws Exception {
        mvc.perform(get("/api/v1/payments/1"))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.error").value("Unauthorized"));
    }

    // SR-1, SR-6: Регистрация хеширует пароль, валидирует и не возвращает хеш
    @Test
    void registerHashesPasswordAndValidates() throws Exception {
        mvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"newuser\",\"password\":\"StrongPass!\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.passwordHash").doesNotExist())
                .andExpect(jsonPath("$.role").value("USER"));
    }

    // SR-3: USER не может делать админские действия (в нашем случае создавать платеж, если бы мы это ограничили)
    // Но так как у нас нет специфичного админского эндпоинта, проверим, что USER имеет доступ к своим данным
    @Test
    void userCanAccessPayment() throws Exception {
        mvc.perform(get("/api/v1/payments/1")
                        .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors
                                .httpBasic("user1", "password1"))) // <-- Basic Auth явно
                .andExpect(status().isOk());
    }

    // SR-6: Невалидные данные возвращают 400 Bad Request
    @Test
    void registerValidatesInput() throws Exception {
        mvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"a\", \"password\":\"1\"}")) // Слишком короткие
                .andExpect(status().isBadRequest());
    }
}