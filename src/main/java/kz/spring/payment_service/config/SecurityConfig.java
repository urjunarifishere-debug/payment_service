package kz.spring.payment_service.config;

import kz.spring.payment_service.security.JsonAccessDeniedHandler;
import kz.spring.payment_service.security.JsonAuthEntryPoint;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http,
                                                   JsonAuthEntryPoint entryPoint,
                                                   JsonAccessDeniedHandler deniedHandler) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        // Разрешаем регистрацию и документацию Swagger
                        .requestMatchers("/actuator/health", "/actuator/info").permitAll()
                        .requestMatchers("/actuator/**").denyAll()
                        .requestMatchers(org.springframework.http.HttpMethod.DELETE, "/api/v2/payments/**").hasRole("ADMIN")
                        .requestMatchers("/api/auth/register", "/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").permitAll()
                        // Защищаем наши платежи (любой авторизованный пользователь)
                        .requestMatchers("/api/v1/payments/**", "/api/v2/payments/**", "/payments/**").authenticated()
                        // Остальное закрыто
                        .anyRequest().authenticated()
                )
                .exceptionHandling(e -> e
                        .authenticationEntryPoint(entryPoint)
                        .accessDeniedHandler(deniedHandler)
                )
                .httpBasic(b -> b.authenticationEntryPoint(entryPoint)); // Используем Basic Auth для простоты (SR-8 JWT не делаем)

        return http.build();
    }
}