package com.projetoniceia.backend.service;

import com.projetoniceia.backend.exception.Login.CredenciaisInvalidasException;
import com.projetoniceia.backend.model.Admin;
import com.projetoniceia.backend.model.Enum.Role;
import com.projetoniceia.backend.model.Enum.Status;
import com.projetoniceia.backend.model.Membro;
import com.projetoniceia.backend.model.Usuario;
import com.projetoniceia.backend.repository.AdminRepository;
import com.projetoniceia.backend.repository.MembroRepository;
import com.projetoniceia.backend.repository.UsuarioRepository;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.JwtParser;
import io.jsonwebtoken.Jwts;
import lombok.Getter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.security.Key;
import java.util.Date;
import java.util.UUID;

@Service
@Getter
public class AuthService {

    @Autowired
    private MembroRepository membroRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private AdminRepository adminRepository;

    @Autowired
    private Key key;

    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    private static final long tempoDeExpiracao = 86400000; // 24 horas

    // Gera o token JWT com base nas informações fornecidas
    private String generateToken(String email, String nome, String sobrenome, String role, Long id, boolean rememberMe) {
        // Tempo de expiração padrão (24 horas)
        long expirationTime = tempoDeExpiracao;

        // Se o usuário escolher "Lembrar de mim", o token expira em 30 dias
        if (rememberMe) {
            expirationTime = 2592000000L; // 30 dias em milissegundos
        }

        String uniqueId = UUID.randomUUID().toString();

        return Jwts.builder()
                .setSubject(email)
                .claim("role", role)
                .claim("id", id)
                .claim("nome", nome)
                .claim("sobrenome", sobrenome)
                .claim("token_id", uniqueId)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + expirationTime))
                .signWith(key)
                .compact();
    }

    // Valida o token e retorna o email do usuário
    public String validateToken(String token) {
        JwtParser parser = Jwts.parser()
                .setSigningKey(key)
                .build();

        Jws<Claims> jws = parser.parseClaimsJws(token);
        Claims claims = jws.getBody();
        return claims.getSubject();
    }

    // Retorna o papel do usuário a partir do token
    public String getRoleFromToken(String token) {
        JwtParser parser = Jwts.parser()
                .setSigningKey(key)
                .build();

        Jws<Claims> jws = parser.parseClaimsJws(token);
        Claims claims = jws.getBody();
        return claims.get("role", String.class);
    }

    // Retorna o ID do usuário a partir do token
    public Long getIdFromToken(String token) {
        JwtParser parser = Jwts.parser()
                .setSigningKey(key)
                .build();

        Claims claims = parser.parseClaimsJws(token).getBody();
        return claims.get("id", Long.class);
    }

    // Retorna o nome do usuário a partir do token
    public String getNomeFromToken(String token) {
        JwtParser parser = Jwts.parser()
                .setSigningKey(key)
                .build();

        Jws<Claims> jws = parser.parseClaimsJws(token);
        Claims claims = jws.getBody();
        return claims.get("nome", String.class);
    }

    // Retorna o sobrenome do usuário a partir do token
    public String getSobrenomeFromToken(String token) {
        JwtParser parser = Jwts.parser()
                .setSigningKey(key)
                .build();

        Jws<Claims> jws = parser.parseClaimsJws(token);
        Claims claims = jws.getBody();
        return claims.get("sobrenome", String.class);
    }

    // Verifica se o token corresponde a um papel específico
    public boolean hasRole(String token, String role) {
        String tokenRole = getRoleFromToken(token);
        return role.equals(tokenRole);
    }

    // Realiza login e retorna um token com o papel correto
    public String login(String email, String senha, boolean rememberMe) {
        // Verifica se é um MEMBRO
        Membro membro = membroRepository.findByEmail(email);
        if (membro != null) {
            if (membro.getStatus() == Status.SOLICITADO) {
                throw new IllegalArgumentException("Sua solicitação de cadastro como Membro ainda está em análise");
            }
            if (passwordEncoder.matches(senha, membro.getSenha())) {
                return generateToken(membro.getEmail(), membro.getNome(), membro.getSobrenome(), Role.MEMBRO.name(), membro.getId(), rememberMe);
            }
        }

        // Se não for MEMBRO, tenta como USUARIO
        Usuario usuario = usuarioRepository.findByEmail(email);
        if (usuario != null && Role.USUARIO.equals(usuario.getRole()) && passwordEncoder.matches(senha, usuario.getSenha())) {
            return generateToken(usuario.getEmail(), usuario.getNome(), usuario.getSobrenome(), Role.USUARIO.name(), usuario.getId(), rememberMe);
        }

        // Se não for MEMBRO nem USUARIO, tenta como ADMIN
        Admin admin = adminRepository.findByEmail(email);
        if (admin != null && Role.ADMIN.equals(admin.getRole()) && passwordEncoder.matches(senha, admin.getSenha())) {
            return generateToken(admin.getEmail(), admin.getNome(), admin.getSobrenome(), Role.ADMIN.name(), admin.getId(), rememberMe);
        }

        throw new CredenciaisInvalidasException("Credenciais inválidas");
    }

    // Valida o token e retorna UserDetails
    public UserDetails validateTokenForUser(String token) {
        String email = validateToken(token);
        if (email == null) {
            return null; // Token inválido
        }

        String role = getRoleFromToken(token);
        Long id = getIdFromToken(token);

        if ("MEMBRO".equals(role)) {
            Membro membro = membroRepository.findByEmail(email);
            if (membro != null && membro.getStatus() != Status.SOLICITADO) {
                return buildUserDetails(membro.getEmail(), membro.getSenha(), id, role);
            }
        } else if ("USUARIO".equals(role)) {
            Usuario usuario = usuarioRepository.findByEmail(email);
            if (usuario != null) {
                return buildUserDetails(usuario.getEmail(), usuario.getSenha(), id, role);
            }
        } else if ("ADMIN".equals(role)) {
            Admin admin = adminRepository.findByEmail(email);
            if (admin != null) {
                return buildUserDetails(admin.getEmail(), admin.getSenha(), id, role);
            }
        }

        return null;
    }

    // Constrói UserDetails para autenticação
    private UserDetails buildUserDetails(String email, String senha, Long id, String role) {
        return org.springframework.security.core.userdetails.User
                .withUsername(email)
                .password(senha)
                .roles(role)
                .accountExpired(false)
                .accountLocked(false)
                .credentialsExpired(false)
                .disabled(false)
                .build();
    }

    // Valida o email para redefinição de senha
    public void validateEmailForReset(String email) {
        // Verifica se é um MEMBRO
        Membro membro = membroRepository.findByEmail(email);
        if (membro != null) {
            if (membro.getStatus() == Status.SOLICITADO) {
                throw new IllegalArgumentException("Sua solicitação de cadastro como Membro ainda está em análise");
            }
            return; // Email válido
        }

        // Verifica se é um USUARIO
        Usuario usuario = usuarioRepository.findByEmail(email);
        if (usuario != null) {
            return; // Email válido
        }

        // Verifica se é um ADMIN
        Admin admin = adminRepository.findByEmail(email);
        if (admin != null) {
            return; // Email válido
        }

        throw new IllegalArgumentException("E-mail não encontrado");
    }

    // Redefine a senha para o usuário correspondente
    public void resetPassword(String email, String newPassword) {
        // Verifica se é um MEMBRO
        Membro membro = membroRepository.findByEmail(email);
        if (membro != null) {
            if (membro.getStatus() == Status.SOLICITADO) {
                throw new IllegalArgumentException("Sua solicitação de cadastro como Membro ainda está em análise");
            }
            membro.setSenha(passwordEncoder.encode(newPassword));
            membroRepository.save(membro);
            return;
        }

        // Verifica se é um USUARIO
        Usuario usuario = usuarioRepository.findByEmail(email);
        if (usuario != null) {
            usuario.setSenha(passwordEncoder.encode(newPassword));
            usuarioRepository.save(usuario);
            return;
        }

        // Verifica se é um ADMIN
        Admin admin = adminRepository.findByEmail(email);
        if (admin != null) {
            admin.setSenha(passwordEncoder.encode(newPassword));
            adminRepository.save(admin);
            return;
        }

        throw new IllegalArgumentException("E-mail não encontrado");
    }
}