package com.example.cloudvault.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration 
public class SecurityConfig {
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                // Allows unrestricted access to API and error endpoints.
                .requestMatchers("/api/**", "/error").permitAll()
                // Allows unrestricted access to all other requests.
                .anyRequest().permitAll()
            )
            .csrf(csrf -> csrf
                // Disables CSRF protection for API endpoints.
                .ignoringRequestMatchers("/api/**")
            );

        return http.build();
    }
}