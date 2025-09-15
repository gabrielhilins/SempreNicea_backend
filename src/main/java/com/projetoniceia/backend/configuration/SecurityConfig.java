package com.projetoniceia.backend.configuration;

import com.projetoniceia.backend.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Autowired
    private AuthService authService;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http.cors(Customizer.withDefaults())
                .csrf(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(authz -> authz
                        // Endpoints públicos (Permit All)
                        .requestMatchers("/api/auth/login", "/api/auth/forgot-password", "/api/auth/reset-password").permitAll()
                        .requestMatchers("/api/files/uploads/**").permitAll()
                        .requestMatchers("/swagger.html", "/swagger-ui/**").permitAll()
                        .requestMatchers("/api/membros/solicitar", "/api/usuarios/add").permitAll()
                        .requestMatchers("/api/veritas", "/api/veritas/recentes", "/api/veritas/search", "/api/veritas/{id}").permitAll()
                        .requestMatchers("/api/bibliografia", "/api/bibliografia/recentes", "/api/bibliografia/search", "/api/bibliografia/{id}").permitAll()
                        .requestMatchers("/api/projeto/recentes", "/api/noticias/recentes", "/api/evento/recentes").permitAll()

                        // Endpoints para apenas ADMIN
                        .requestMatchers("/api/admin").hasRole("ADMIN")
                        .requestMatchers("/api/usuarios", "/api/usuarios/email/{email}",
                                "/api/usuarios/nome/{nome}/sobrenome/{sobrenome}",
                                "/api/usuarios/data-criado/{dataCriado}").hasRole("ADMIN")
                        .requestMatchers("/api/membros/solicitados", "/api/membros/rejeitar/{id}", "/api/membros/aprovar/{id}", "/api/membros/add").hasRole("ADMIN")
                        .requestMatchers("/api/evento/add", "/api/evento/update/{id}", "/api/evento/delete/{id}",
                                "/api/evento/aprovar/{id}", "/api/evento/rejeitar/{id}", "/api/evento/solicitados", "/api/evento/rejeitados").hasRole("ADMIN")
                        .requestMatchers("/api/projeto/add", "/api/projeto/delete/{id}", "/api/projeto/update/{id}",
                                "/api/projeto/aprovar/{id}", "/api/projeto/rejeitar/{id}", "/api/projeto/solicitados", "/api/projeto/rejeitados").hasRole("ADMIN")
                        .requestMatchers("/api/noticias/add", "/api/noticias/delete/{id}", "/api/noticias/update/{id}",
                                "/api/noticias/aprovar/{id}", "/api/noticias/rejeitar/{id}", "/api/noticias/solicitadas", "/api/noticias/rejeitadas").hasRole("ADMIN")
                        .requestMatchers("/api/areasTematicas/add", "/api/areasTematicas/update/{id}", "/api/areasTematicas/delete/{id}").hasRole("ADMIN")
                        .requestMatchers("/api/veritas/create", "/api/veritas/delete/{id}", "/api/veritas/update/{id}").hasRole("ADMIN")
                        .requestMatchers("/api/bibliografia/create", "/api/bibliografia/delete/{id}", "/api/bibliografia/update/{id}").hasRole("ADMIN")
                        .requestMatchers("/api/files/upload-area-tematica-imagem", "/api/files/upload-veritas-arquivo", "/api/files/upload-bibliografia-arquivo").hasRole("ADMIN")

                        // Endpoints para ADMIN e MEMBROS
                        .requestMatchers("/api/membros/{id}", "/api/membros",
                                "/api/membros/update/{id}", "/api/membros/{id}/projetos-publicados",
                                "/api/membros/{id}/eventos-publicados", "/api/membros/delete/{id}",
                                "/api/membros/nome/{nome}/sobrenome/{sobrenome}",
                                "/api/membros/projetos-favoritos/{membroId}/desfavoritar/{projetoId}",
                                "/api/membros/projetos-favoritos/{membroId}/favoritar/{projetoId}",
                                "/api/membros/projetos-favoritos/{membroId}/{projetoId}").hasAnyRole("ADMIN", "MEMBRO")
                        .requestMatchers("/api/evento/solicitar", "/api/projeto/solicitar", "/api/noticias/solicitar").hasAnyRole("ADMIN", "MEMBRO")
                        .requestMatchers("/api/files/upload-evento", "/api/files/upload-noticia", "/api/files/upload-projeto",
                                "/api/files/upload-evento-imagem", "/api/files/upload-evento-arquivo",
                                "/api/files/upload-noticia-imagem", "/api/files/upload-noticia-arquivo",
                                "/api/files/upload-projeto-imagem", "/api/files/upload-projeto-arquivo",
                                "/api/files/upload-membro-perfil", "/api/files/upload-membro-fundo").hasAnyRole("ADMIN", "MEMBRO")

                        // Endpoints para USUARIO e ADMIN
                        .requestMatchers("/api/usuarios/delete/{id}", "/api/usuarios/update/{id}", "/api/usuarios/{id}",
                                "/projetos-favoritos/{usuarioId}/desfavoritar/{projetoId}",
                                "/projetos-favoritos/{usuarioId}/favoritar/{projetoId}",
                                "/projetos-favoritos/{usuarioId}/{projetoId}").hasAnyRole("ADMIN", "USUARIO")
                        .requestMatchers("/api/files/upload-usuario-perfil", "/api/files/upload-usuario-fundo").hasAnyRole("ADMIN", "USUARIO")

                        // Endpoints para pessoas autenticadas (authenticated())
                        .requestMatchers("/api/auth/logout").authenticated()
                        .requestMatchers("/api/evento", "/api/evento/{id}", "/api/evento/publicador/{publicadorId}",
                                "/api/evento/descricao/{descricao}", "/api/evento/titulo/{titulo}",
                                "/api/evento/data/{dataEvento}", "/api/evento/aprovados/titulo/{palavraChave}").authenticated()
                        .requestMatchers("/api/projeto", "/api/projeto/{id}", "/api/projeto/titulo/{titulo}",
                                "/api/projeto/aprovados/titulo/{palavraChave}", "/api/projeto/descricao/{descricao}",
                                "/api/projeto/publicador/{publicadorId}", "/api/projeto/media-avaliacoes/{projetoId}",
                                "/api/projeto/data-postado/{dataPostado}").authenticated()
                        .requestMatchers("/api/noticias", "/api/noticias/{id}", "/api/noticias/titulo/{titulo}",
                                "/api/noticias/aprovadas/titulo/{palavraChave}", "/api/noticias/categoria/{categoria}",
                                "/api/noticias/data-publicacao/{dataPublicacao}").authenticated()
                        .requestMatchers("/api/areasTematicas", "/api/areasTematicas/{id}",
                                "/api/areasTematicas/datas/{dataInicio}/{dataTermino}",
                                "/api/areasTematicas/descricao/{descricao}", "/api/areasTematicas/titulo/{titulo}", "/api/areasTematicas/projetos").authenticated()

                        // Regra padrão
                        .anyRequest().authenticated()
                )
                .headers(headers -> headers
                        .addHeaderWriter((request, response) -> {
                            if (request.getRequestURI().startsWith("/api/files/uploads/")) {
                                response.setHeader("X-Frame-Options", "SAMEORIGIN");
                            } else {
                                response.setHeader("X-Frame-Options", "DENY");
                            }
                        })
                )
                .addFilterBefore(new JwtFilter(authService), UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public UrlBasedCorsConfigurationSource corsConfigurationSource() {
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        CorsConfiguration config = new CorsConfiguration();
        config.addAllowedOrigin("http://localhost:3000");
        config.addAllowedOrigin("http://localhost:5173");
        config.addAllowedOrigin("https://sempre-nicea-front-neon.vercel.app");
        config.addAllowedOrigin("https://nicea-admin.vercel.app");
        config.addAllowedMethod("*");
        config.addAllowedHeader("*");
        source.registerCorsConfiguration("/**", config);
        return source;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authenticationConfiguration) throws Exception {
        return authenticationConfiguration.getAuthenticationManager();
    }
}