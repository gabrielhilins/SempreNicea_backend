package com.projetoniceia.backend.controller;

import com.projetoniceia.backend.dto.ProjetoDTO.ProjetoDTO;
import com.projetoniceia.backend.dto.UsuarioDTO.UsuarioRequestDTO;
import com.projetoniceia.backend.dto.UsuarioDTO.UsuarioResponseDTO;
import com.projetoniceia.backend.exception.Usuario.UsuarioInvalidoException;
import com.projetoniceia.backend.exception.Usuario.UsuarioNaoEncontradoException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import com.projetoniceia.backend.service.UsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping(value = "/api/usuarios")
@Tag(name = "Usuários", description = "Operações relacionadas aos usuários do sistema")
public class UsuarioController {

    @Autowired
    private UsuarioService usuarioService;

    @PreAuthorize("hasAnyRole('ADMIN', 'USUARIO')")
    // Buscar por Id
    @GetMapping("/{id}")
    @Operation(summary = "Buscar usuário por id", description = "Retorna o usuário determinado pelo id fornecido.")
    public ResponseEntity<?> getUsuarioById(@PathVariable Long id) {
        try {
            UsuarioResponseDTO usuario = usuarioService.getUsuarioById(id);
            return ResponseEntity.ok(usuario);
        } catch (UsuarioNaoEncontradoException e) {
            return ResponseEntity.notFound().build();
        }
    }

    // Buscar por data de criação
    @GetMapping("/data-criado/{dataCriado}")
    @Operation(summary = "Buscar usuário por data de criação", description = "Retorna o usuário específico pela data de criação fornecida.")
    public ResponseEntity<?> getUsuarioByDataCriado(@PathVariable String dataCriado) {
        try {
            // Converte a string recebida em LocalDateTime
            LocalDateTime dataCriadoConvertida = LocalDateTime.parse(dataCriado);
            UsuarioResponseDTO usuario = usuarioService.getUsuarioByDataCriado(dataCriadoConvertida);
            return ResponseEntity.ok(usuario);
        } catch (UsuarioNaoEncontradoException e) {
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Formato inválido para a data. Use o padrão: 'yyyy-MM-ddTHH:mm:ss'");
        }
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'MEMBRO')")
    @GetMapping("/search")
    @Operation(summary = "Buscar usuário por nome e/ou sobrenome", description = "Retorna o usuário específico pelo nome e/ou sobrenome fornecidos como parâmetros de consulta.")
    public ResponseEntity<?> getUsuarioByNomeAndSobrenome(
            @RequestParam(value = "nome", required = false) String nome,
            @RequestParam(value = "sobrenome", required = false) String sobrenome) {
        try {
            UsuarioResponseDTO usuario = usuarioService.getUsuarioByNomeAndSobrenome(nome, sobrenome);
            return ResponseEntity.ok(usuario);
        } catch (UsuarioNaoEncontradoException e) {
            return ResponseEntity.notFound().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // Buscar por email
    @GetMapping("/email/{email}")
    @Operation(summary = "Buscar usuário por email", description = "Retorna o usuário específico pelo email fornecido.")
    public ResponseEntity<?> getUsuarioByEmail(@PathVariable String email) {
        try {
            UsuarioResponseDTO usuario = usuarioService.getUsuarioByEmail(email);
            return ResponseEntity.ok(usuario);
        } catch (UsuarioNaoEncontradoException e) {
            return ResponseEntity.notFound().build();
        }
    }

    // Listar todos os usuários
    @GetMapping
    @Operation(summary = "Listar todos os usuários", description = "Retorna todos os usuários cadastrados no sistema.")
    public ResponseEntity<List<UsuarioResponseDTO>> getAllUsuarios() {
        List<UsuarioResponseDTO> usuarios = usuarioService.getAllUsuarios();
        return ResponseEntity.ok(usuarios);
    }

    // Criar usuário
    @PostMapping("/add")
    @Operation(summary = "Criar usuário", description = "Cria um novo usuário com os dados fornecidos.")
    public ResponseEntity<UsuarioResponseDTO> createUsuario(@RequestBody UsuarioRequestDTO novoUsuarioDTO) {
        UsuarioResponseDTO usuarioCriado = usuarioService.createUsuario(novoUsuarioDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(usuarioCriado);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'USUARIO')")
    // Atualizar usuário
    @PatchMapping("/update/{id}")
    @Operation(summary = "Atualizar usuário", description = "Atualiza as informações de um usuário específico determinado pelo id.")
    public ResponseEntity<?> updateUsuario(@PathVariable Long id, @RequestBody UsuarioRequestDTO usuarioRequestDTO) {
        try {
            UsuarioResponseDTO usuarioAtualizadoDTO = usuarioService.updateUsuario(id, usuarioRequestDTO);
            return ResponseEntity.ok(usuarioAtualizadoDTO);
        } catch (UsuarioNaoEncontradoException e) {
            return ResponseEntity.notFound().build();
        } catch (UsuarioInvalidoException e) {
            return ResponseEntity.badRequest().body(null);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Erro interno ao atualizar o usuário.");
        }
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'USUARIO')")
    // Deletar usuário
    @DeleteMapping("/delete/{id}")
    @Operation(summary = "Deletar usuário", description = "Exclui um usuário específico determinado pelo id fornecido.")
    public ResponseEntity<?> deleteUsuario(@PathVariable Long id) {
        try {
            usuarioService.deleteUsuario(id);
            return ResponseEntity.noContent().build();
        } catch (UsuarioNaoEncontradoException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'USUARIO')")
    @PostMapping("/projetos-favoritos/{usuarioId}/favoritar/{projetoId}")
    public ResponseEntity<String> favoritarProjeto(
            @PathVariable Long usuarioId,
            @PathVariable Long projetoId
    ) {
        usuarioService.favoritarProjeto(usuarioId, projetoId);
        return ResponseEntity.ok("Projeto favoritado pelo usuário com sucesso!");
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'USUARIO')")
    @DeleteMapping("/projetos-favoritos/{usuarioId}/desfavoritar/{projetoId}")
    public ResponseEntity<String> desfavoritarProjeto(
            @PathVariable Long usuarioId,
            @PathVariable Long projetoId
    ) {
        usuarioService.desfavoritarProjeto(usuarioId, projetoId);
        return ResponseEntity.ok("Projeto removido dos favoritos do usuário!");
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'USUARIO')")
    @GetMapping("/projetos-favoritos/{usuarioId}")
    public ResponseEntity<List<ProjetoDTO>> listarProjetosFavoritos(
            @PathVariable Long usuarioId
    ) {
        List<ProjetoDTO> projetos = usuarioService.listarProjetosFavoritos(usuarioId);
        return ResponseEntity.ok(projetos);
    }

}
