package com.projetoniceia.backend.controller;

import com.projetoniceia.backend.dto.EventosDTO.EventosDTO;
import com.projetoniceia.backend.dto.ProjetoDTO.ProjetoDTO;
import com.projetoniceia.backend.exception.Evento.EventoNaoEncontradoException;
import com.projetoniceia.backend.exception.Noticia.NoticiaNaoEncontradaException;
import com.projetoniceia.backend.exception.Projeto.InvalidProjetoException;
import com.projetoniceia.backend.exception.Projeto.ProjetoNaoEncontradoException;
import com.projetoniceia.backend.model.Projeto;
import com.projetoniceia.backend.model.Enum.Status;
import com.projetoniceia.backend.service.ProjetoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping(value = "/api/projeto")
@Tag(name = "Projetos", description = "Operações relacionadas aos projetos")
public class ProjetoController {

    @Autowired
    private ProjetoService projetoService;

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/add")
    @Operation(summary = "Inserir projeto (apenas ADMIN)", description = "Cria um projeto diretamente com status APROVADO")
    public ResponseEntity<?> inserirProjeto(@RequestBody ProjetoDTO projetoDto) {
        try {
            ProjetoDTO projetoCriado = projetoService.insertProjeto(projetoDto);
            return ResponseEntity.status(HttpStatus.CREATED).body(projetoCriado);
        } catch (InvalidProjetoException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PreAuthorize("hasAnyRole('MEMBRO', 'ADMIN')")
    @PostMapping("/solicitar")
    @Operation(summary = "Solicitar projeto", description = "Solicita a criação de um projeto com status SOLICITADO")
    public ResponseEntity<?> solicitarProjeto(@RequestBody ProjetoDTO projetoDto) {
        try {
            ProjetoDTO projetoSolicitado = projetoService.solicitarProjeto(projetoDto);
            return ResponseEntity.status(HttpStatus.CREATED).body(projetoSolicitado);
        } catch (InvalidProjetoException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/aprovar/{id}")
    @Operation(summary = "Aprovar projeto (apenas ADMIN)", description = "Aprova um projeto solicitado, mudando o status para APROVADO")
    public ResponseEntity<?> aprovarProjeto(@PathVariable Long id) {
        try {
            ProjetoDTO projetoAprovado = projetoService.aprovarProjeto(id);
            return ResponseEntity.ok(projetoAprovado);
        } catch (ProjetoNaoEncontradoException | IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/rejeitar/{id}")
    @Operation(summary = "Rejeitar projeto (apenas ADMIN)", description = "Rejeita um projeto solicitado, mudando o status para REJEITADO")
    public ResponseEntity<?> rejeitarProjeto(@PathVariable Long id) {
        try {
            ProjetoDTO projetoRejeitado = projetoService.rejeitarProjeto(id);
            return ResponseEntity.ok(projetoRejeitado);
        } catch (ProjetoNaoEncontradoException | IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/solicitados")
    @Operation(summary = "Listar projetos solicitados (apenas ADMIN)", description = "Retorna todos os projetos com status SOLICITADO")
    public ResponseEntity<?> listarProjetosSolicitados() {
        try {
            List<ProjetoDTO> projetos = projetoService.getProjetosPorStatus(Status.SOLICITADO);
            return ResponseEntity.ok(projetos);
        } catch (ProjetoNaoEncontradoException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    @GetMapping("/aprovados")
    @Operation(summary = "Listar projetos aprovados", description = "Retorna todas as projetos com status APROVADO")
    public ResponseEntity<?> listarProjetosAprovados() {
        try {
            List<ProjetoDTO> projetos = projetoService.getProjetosPorStatus(Status.APROVADO);
            return ResponseEntity.ok(projetos);
        } catch (ProjetoNaoEncontradoException e) {
            return ResponseEntity.status(404).body(e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body("Erro ao listar projetos aprovados.");
        }
    }
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/rejeitados")
    @Operation(summary = "Listar projetos rejeitados", description = "Retorna todas as projetos com status REJEITADO")
    public ResponseEntity<?> listarEventosRejeitados() {
        try {
            List<ProjetoDTO> projetos = projetoService.getProjetosPorStatus(Status.REJEITADO);
            return ResponseEntity.ok(projetos);
        } catch (EventoNaoEncontradoException e) {
            return ResponseEntity.status(404).body(e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body("Erro ao listar projetos rejeitadas.");
        }
    }

    @GetMapping
    @Operation(summary = "Listar todos os projetos", description = "Retorna todos os projetos")
    public ResponseEntity<List<ProjetoDTO>> getAllProjetos() {
        try {
            List<ProjetoDTO> projetos = projetoService.getAllProjeto();
            return ResponseEntity.ok(projetos);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar projeto por ID", description = "Retorna um projeto pelo ID")
    public ResponseEntity<ProjetoDTO> buscarProjetoPorId(@PathVariable Long id) {
        try {
            ProjetoDTO projeto = projetoService.buscarPorId(id);
            return ResponseEntity.ok(projeto);
        } catch (ProjetoNaoEncontradoException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
        }
    }

    @GetMapping("/titulo/{titulo}")
    @Operation(summary = "Buscar projetos por título", description = "Retorna projetos pelo título")
    public ResponseEntity<List<ProjetoDTO>> getTitulo(@PathVariable String titulo) {
        try {
            List<ProjetoDTO> projetos = projetoService.getByTitulos(titulo);
            return ResponseEntity.ok(projetos);
        } catch (ProjetoNaoEncontradoException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
        }
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'MEMBRO')")
    @GetMapping("/publicador/{publicadorId}")
    @Operation(summary = "Buscar projetos por publicador", description = "Retorna projetos pelo ID do publicador")
    public ResponseEntity<List<ProjetoDTO>> getPublicador(@PathVariable Long publicadorId) {
        try {
            List<ProjetoDTO> projetos = projetoService.getByPublicador(publicadorId);
            return ResponseEntity.ok(projetos);
        } catch (ProjetoNaoEncontradoException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
        }
    }

    @GetMapping("/data-postado/{dataPostado}")
    @Operation(summary = "Buscar projeto por data de publicação", description = "Retorna um projeto pela data de publicação")
    public ResponseEntity<?> getProjetoByDataPostado(@PathVariable String dataPostado) {
        try {
            LocalDateTime dataPostadoConvertida = LocalDateTime.parse(dataPostado);
            ProjetoDTO projeto = projetoService.getProjetoByDataPostado(dataPostadoConvertida);
            return ResponseEntity.ok(projeto);
        } catch (ProjetoNaoEncontradoException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Formato inválido para a data. Use o padrão: 'yyyy-MM-ddTHH:mm:ss'");
        }
    }

    @GetMapping("/descricao/{descricao}")
    @Operation(summary = "Buscar projetos por descrição", description = "Retorna projetos pela descrição")
    public ResponseEntity<List<ProjetoDTO>> getDescricao(@PathVariable String descricao) {
        try {
            List<ProjetoDTO> projetos = projetoService.getByDescricao(descricao);
            return ResponseEntity.ok(projetos);
        } catch (ProjetoNaoEncontradoException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
        }
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/delete/{id}")
    @Operation(summary = "Deletar projeto", description = "Deleta um projeto pelo ID")
    public ResponseEntity<?> deleteProjeto(@PathVariable Long id) {
        try {
            projetoService.deleteById(id);
            return ResponseEntity.noContent().build();
        } catch (ProjetoNaoEncontradoException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/update/{id}")
    @Operation(summary = "Atualizar projeto", description = "Atualiza um projeto pelo ID")
    public ResponseEntity<?> updateProjeto(@PathVariable Long id, @RequestBody ProjetoDTO projetoDetails) {
        try {
            ProjetoDTO updateProjeto = projetoService.updateProjetoById(id, projetoDetails);
            return ResponseEntity.ok(updateProjeto);
        } catch (ProjetoNaoEncontradoException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        } catch (InvalidProjetoException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/aprovados/titulo/{palavraChave}")
    @Operation(summary = "Buscar projetos por palavra-chave no título", description = "Retorna projetos contendo a palavra-chave no título")
    public ResponseEntity<List<ProjetoDTO>> buscarPorPalavraChaveNoTitulo(@PathVariable String palavraChave) {
        try {
            List<ProjetoDTO> projetos = projetoService.buscarPorPalavraChaveNoTitulo(palavraChave);
            return ResponseEntity.ok(projetos);
        } catch (ProjetoNaoEncontradoException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
        }
    }

    @GetMapping("/recentes")
    @Operation(summary = "Buscar projetos recentes", description = "Retorna até 5 projetos aprovados, ordenados por data de publicação (mais recente primeiro)")
    public ResponseEntity<?> buscarProjetosRecentes() {
        try {
            List<ProjetoDTO> projetosRecentes = projetoService.buscarProjetosRecentes();
            return ResponseEntity.ok(projetosRecentes);
        } catch (ProjetoNaoEncontradoException e) {
            return ResponseEntity.status(404).body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Erro ao buscar projetos recentes.");
        }
    }
}