package com.example.demo.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable()) // REST API च्या POST, PUT, DELETE रिक्वेस्ट चालण्यासाठी हे आवश्यक आहे
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(
                    "/api/**", 
                    "/admin/login", 
                    "/admin/dashboard", 
                    "/admin/logout", 
                    "/css/**", 
                    "/js/**", 
                    "/images/**", 
                    "/teacher-photos/**", 
                    "/student-photos/**"
                ).permitAll()
                .anyRequest().permitAll()
            )
            .formLogin(form -> form.disable())
            .httpBasic(basic -> basic.disable());

        return http.build();
    }
}