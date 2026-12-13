package kz.spring.payment_service.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;

@Configuration
public class UserDetailsServiceImpl {

    @Bean
    public InMemoryUserDetailsManager userDetailsService(PasswordEncoder passwordEncoder,
            @org.springframework.beans.factory.annotation.Value("${security.user1.password}") String p1,
            @org.springframework.beans.factory.annotation.Value("${security.user2.password}") String p2,
            @org.springframework.beans.factory.annotation.Value("${security.admin.password}") String pa) {
        UserDetails user1 = User.builder()
                .username("user1")
                .password(passwordEncoder.encode(p1))
                .roles("USER")
                .build();

        UserDetails user2 = User.builder()
                .username("user2")
                .password(passwordEncoder.encode(p2))
                .roles("USER")
                .build();

        UserDetails admin = User.builder()
                .username("admin")
                .password(passwordEncoder.encode(pa))
                .roles("ADMIN", "USER")
                .build();

        return new InMemoryUserDetailsManager(user1, user2, admin);
    }
}