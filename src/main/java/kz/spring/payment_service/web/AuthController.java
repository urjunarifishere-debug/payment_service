package kz.spring.payment_service.web;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final InMemoryUserDetailsManager userDetailsManager;
    private final PasswordEncoder passwordEncoder;

    public AuthController(InMemoryUserDetailsManager userDetailsManager, PasswordEncoder passwordEncoder) {
        this.userDetailsManager = userDetailsManager;
        this.passwordEncoder = passwordEncoder;
    }

    // DTO для запроса
    public record RegisterRequest(@NotBlank @Size(min = 3) String username, @NotBlank @Size(min = 5) String password) {}
    // DTO для ответа (без хеша пароля!)
    public record UserResponse(String username, String role) {}

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse register(@Valid @RequestBody RegisterRequest request) {
        if (userDetailsManager.userExists(request.username())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Username already exists");
        }

        // Жестко фиксируем роль USER
        User.UserBuilder builder = User.builder()
                .username(request.username())
                .password(passwordEncoder.encode(request.password()))
                .roles("USER");

        userDetailsManager.createUser(builder.build());

        return new UserResponse(request.username(), "USER");
    }
}