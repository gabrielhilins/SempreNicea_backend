package com.projetoniceia.backend.configuration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import io.jsonwebtoken.security.Keys;
import java.security.Key;

@Configuration
public class JwtConfig {

    @Value("${jwt.secret.key}")
    private String chaveSecreta;

    @Bean
    public Key jwtKey() {
        if (chaveSecreta == null || chaveSecreta.isEmpty()) {
            throw new IllegalArgumentException("Chave secreta não pode ser nula ou vazia");
        }
        return Keys.hmacShaKeyFor(chaveSecreta.getBytes());
    }
}

