package com.projetoniceia.backend.controller;

import com.projetoniceia.backend.dto.LoginDTO.*;
import com.projetoniceia.backend.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth/")
@Tag(name = "Autenticação", description = "Gerenciamento de autenticação e login/logout de usuários.")
public class LoginController {

    @Autowired
    private AuthService authService;

    /**
     * Endpoint de login para autenticar usuários.
     *
     * @param loginRequest objeto contendo as credenciais de login do usuário.
     * @return ResponseEntity contendo informações sobre o login ou erro de autenticação.
     */
    @PostMapping("login")
    @Operation(summary = "Realizar login", description = "Autentica um usuário com e-mail e senha, retornando um token JWT.")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest loginRequest) {
        try {
            // Tenta realizar o login com as credenciais fornecidas
            String token = authService.login(loginRequest.getEmail(), loginRequest.getSenha(), loginRequest.isRememberMe());

            // Se o token for gerado com sucesso, retorna as informações do login
            String role = authService.getRoleFromToken(token);
            Long id = authService.getIdFromToken(token);
            String nome = authService.getNomeFromToken(token);  // Adicionado para recuperar o nome do token
            String sobrenome = authService.getSobrenomeFromToken(token);  // Adicionado para recuperar o sobrenome do token

            LoginResponse successResponse = new LoginResponse(
                    "Login realizado com sucesso!",
                    loginRequest.getEmail(),
                    nome,
                    sobrenome,
                    role,
                    id,
                    token
            );
            return ResponseEntity.ok(successResponse);
        } catch (Exception e) {
            // Em caso de erro (por exemplo, credenciais inválidas), retorna uma resposta de erro
            LoginResponse errorResponse = new LoginResponse(
                    "E-mail ou senha inválidos",
                    null,
                    null,
                    null,
                    null,
                    null,
                    null
            );
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(errorResponse);
        }
    }

    /**
     * Endpoint de logout para limpar o contexto de segurança.
     *
     * @return Mensagem de sucesso para logout.
     */
    @PostMapping("logout")
    @Operation(summary = "Realizar logout", description = "Remove as informações do usuário autenticado do contexto de segurança.")
    public String logout() {
        // Limpa o contexto de segurança atual
        SecurityContextHolder.clearContext();
        return "Logout realizado com sucesso";
    }

    @PostMapping("forgot-password")
    public ResponseEntity<?> forgotPassword(@RequestBody ForgotPasswordRequest request) {
        try {
            authService.validateEmailForReset(request.getEmail());
            return ResponseEntity.ok().body(new MessageResponse("E-mail verificado com sucesso"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new MessageResponse("Erro ao verificar o e-mail"));
        }
    }

    @PostMapping("reset-password")
    public ResponseEntity<?> resetPassword(@RequestBody ResetPasswordRequest request) {
        try {
            authService.resetPassword(request.getEmail(), request.getNewPassword());
            return ResponseEntity.ok().body(new MessageResponse("Senha redefinida com sucesso!"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new MessageResponse("Erro ao redefinir a senha"));
        }
    }
}
