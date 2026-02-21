package com.egov.adminservice.config;

import io.jsonwebtoken.security.Keys;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.web.SecurityFilterChain;

import javax.crypto.SecretKey;

@Configuration
public class SecurityConfig {
    @Value("${spring.security.oauth2.resourceserver.jwt.secret}") String secret;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http.csrf().disable()
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/admin/routes/**").authenticated()
                        .anyRequest().permitAll()
                )
                // Exception handling for invalid/expired JWT
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint((request, response, authException) -> {
                            response.setContentType("application/json");
                            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                            response.getOutputStream().println("{ \"error\": \"Invalid or expired token\" }");
                        })
                )
                // enable JWT validation for resource server
                .oauth2ResourceServer(oauth2 -> oauth2.jwt());

        return http.build();
    }

//    @Bean
//    public JwtDecoder jwtDecoder() {
//        // HMAC using shared secret
//        byte[] keyBytes = secret.getBytes();
//        SecretKeySpec secretKey = new SecretKeySpec(keyBytes, "HmacSHA256");
//        return NimbusJwtDecoder.withSecretKey(secretKey).build();
//    }

    @Bean
    public JwtDecoder jwtDecoder() {
       /* SecretKeySpec secretKey =
                new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");*/

        SecretKey secretKey= Keys.hmacShaKeyFor(secret.getBytes());

        return NimbusJwtDecoder.withSecretKey(secretKey)
                .macAlgorithm(org.springframework.security.oauth2.jose.jws.MacAlgorithm.HS256)
                .build();
    }
}