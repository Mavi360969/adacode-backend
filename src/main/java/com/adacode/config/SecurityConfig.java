package com.adacode.config;

import java.util.Arrays;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Value("${adacode.frontend-origins:http://localhost:3000}")
    private String frontendOrigins;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .cors(Customizer.withDefaults())
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/vagas/**", "/api/workshops/**", "/api/usuarias").permitAll()
                .requestMatchers(HttpMethod.POST, "/api/usuarias/cadastro", "/api/usuarias/login").permitAll()
                .requestMatchers("/api/usuarias/me", "/api/usuarias/logout").authenticated()
                .requestMatchers(HttpMethod.POST, "/api/vagas").hasRole("ADMIN")
                .requestMatchers(HttpMethod.PUT, "/api/vagas/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/api/vagas/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.POST, "/api/workshops").hasRole("ADMIN")
                .requestMatchers(HttpMethod.PUT, "/api/workshops/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/api/workshops/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.PUT, "/api/usuarias/**").authenticated()
                .requestMatchers("/api/conexoes/**", "/api/mensagens/**").authenticated()
                .requestMatchers("/api/candidaturas/**").permitAll()
                .requestMatchers(HttpMethod.PUT, "/api/configuracoes/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.GET, "/api/configuracoes/**").permitAll()
                .anyRequest().permitAll()
            );
        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(
            Arrays.stream(frontendOrigins.split(","))
                .map(String::trim)
                .filter(origin -> !origin.isEmpty())
                .toList()
        );
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(Arrays.asList("Authorization", "Content-Type"));
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/api/**", configuration);
        return source;
    }
}
