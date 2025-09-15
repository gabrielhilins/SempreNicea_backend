package com.projetoniceia.backend.configuration;

import com.projetoniceia.backend.service.AuthService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.SignatureException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class JwtFilter extends OncePerRequestFilter {

    private final AuthService authService;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        String authorizationHeader = request.getHeader("Authorization");

        if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
            String token = authorizationHeader.substring(7);

            try {
                // Obtém as Claims do token JWT
                Claims claims = Jwts.parser()
                        .setSigningKey(authService.getKey()) // Obtém a chave secreta do AuthService
                        .build()
                        .parseClaimsJws(token)
                        .getBody();

                String email = claims.getSubject(); // Recupera o email do token
                String role = claims.get("role", String.class); // Recupera o papel do usuário do token

                // Recupera o UserDetails correspondente
                UserDetails userDetails = authService.validateTokenForUser(token);

                // Se o UserDetails foi encontrado e o contexto de segurança está vazio
                if (userDetails != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                    UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                            userDetails, null, userDetails.getAuthorities());
                    authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    SecurityContextHolder.getContext().setAuthentication(authentication);
                }

            } catch (SignatureException e) {
                logger.warn("Token JWT inválido", e);
            } catch (io.jsonwebtoken.ExpiredJwtException e) {
                logger.warn("Token JWT expirado", e);
            }
        }

        filterChain.doFilter(request, response);
    }
}
