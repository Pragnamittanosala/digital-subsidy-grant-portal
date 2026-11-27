package com.subsidy.subsidy_management.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http) throws Exception {

        http
                // Disable CSRF because this project currently uses
                // frontend forms and REST APIs
                .csrf(csrf -> csrf.disable())

                // Allow existing beneficiary/officer APIs and pages
                .authorizeHttpRequests(auth -> auth
                        .anyRequest().permitAll()
                )

                // ================= GOOGLE OAUTH =================
                .oauth2Login(oauth -> oauth
                        .defaultSuccessUrl(
                                "http://localhost:8082/",
                                true
                        )
                );

        return http.build();
    }
}