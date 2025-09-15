package com.projetoniceia.backend.controller;

import com.projetoniceia.backend.dto.NoticiaDTO.NoticiaDTO;
import com.projetoniceia.backend.dto.ProjetoDTO.ProjetoDTO;
import com.projetoniceia.backend.exception.Noticia.NoticiaJaExistenteException;
import com.projetoniceia.backend.exception.Noticia.NoticiaNaoEncontradaException;
import com.projetoniceia.backend.exception.Projeto.ProjetoNaoEncontradoException;
import com.projetoniceia.backend.model.Noticia;
import com.projetoniceia.backend.model.Enum.Status;
import com.projetoniceia.backend.service.NoticiaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/noticias")
@Tag(name = "Notícias", description = "Operações relacionadas às notícias")
public class NoticiaController {

    @Autowired
    private NoticiaService noticiaService;

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/add")
    @Operation(summary = "Criar notícia (apenas ADMIN)", description = "Cria uma notícia diretamente com status APROVADO")
    public ResponseEntity<?> criarNoticia(@Valid @RequestBody NoticiaDTO noticiaDTO) {
        try {
            NoticiaDTO novaNoticia = noticiaService.criarNoticia(noticiaDTO);
            return ResponseEntity.status(201).body(novaNoticia);
        } catch (NoticiaJaExistenteException e) {
            return ResponseEntity.status(409).body("Notícia já existe: " + e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body("Erro interno ao criar notícia.");
        }
    }

    @PreAuthorize("hasAnyRole('MEMBRO', 'ADMIN')")
    @PostMapping("/solicitar")
    @Operation(summary = "Solicitar notícia", description = "Solicita a criação de uma notícia com status SOLICITADO")
    public ResponseEntity<?> solicitarNoticia(@Valid @RequestBody NoticiaDTO noticiaDTO) {
        try {
            NoticiaDTO noticiaSolicitada = noticiaService.solicitarNoticia(noticiaDTO);
            return ResponseEntity.status(201).body(noticiaSolicitada);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body("Erro interno ao solicitar notícia.");
        }
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/aprovar/{id}")
    @Operation(summary = "Aprovar notícia (apenas ADMIN)", description = "Aprova uma notícia solicitada, mudando o status para APROVADO")
    public ResponseEntity<?> aprovarNoticia(@PathVariable Long id) {
        try {
            NoticiaDTO noticiaAprovada = noticiaService.aprovarNoticia(id);
            return ResponseEntity.ok(noticiaAprovada);
        } catch (NoticiaNaoEncontradaException | IllegalArgumentException e) {
            return ResponseEntity.status(404).body(e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body("Erro ao aprovar notícia.");
        }
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/rejeitar/{id}")
    @Operation(summary = "Rejeitar notícia (apenas ADMIN)", description = "Rejeita uma notícia solicitada, mudando o status para REJEITADO")
    public ResponseEntity<?> rejeitarNoticia(@PathVariable Long id) {
        try {
            NoticiaDTO noticiaRejeitada = noticiaService.rejeitarNoticia(id);
            return ResponseEntity.ok(noticiaRejeitada);
        } catch (NoticiaNaoEncontradaException | IllegalArgumentException e) {
            return ResponseEntity.status(404).body(e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body("Erro ao rejeitar notícia.");
        }
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/solicitadas")
    @Operation(summary = "Listar notícias solicitadas (apenas ADMIN)", description = "Retorna todas as notícias com status SOLICITADO")
    public ResponseEntity<?> listarNoticiasSolicitadas() {
        try {
            List<NoticiaDTO> noticias = noticiaService.getNoticiasPorStatus(Status.SOLICITADO);
            return ResponseEntity.ok(noticias);
        } catch (NoticiaNaoEncontradaException e) {
            return ResponseEntity.status(404).body(e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body("Erro ao listar notícias solicitadas.");
        }
    }

    @GetMapping("/aprovadas")
    @Operation(summary = "Listar notícias aprovadas", description = "Retorna todas as notícias com status APROVADO")
    public ResponseEntity<?> listarNoticiasAprovadas() {
        try {
            List<NoticiaDTO> noticias = noticiaService.getNoticiasPorStatus(Status.APROVADO);
            return ResponseEntity.ok(noticias);
        } catch (NoticiaNaoEncontradaException e) {
            return ResponseEntity.status(404).body(e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body("Erro ao listar notícias aprovadas.");
        }
    }
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/rejeitadas")
    @Operation(summary = "Listar notícias aprovadas", description = "Retorna todas as notícias com status APROVADO")
    public ResponseEntity<?> listarNoticiasRejeitadas() {
        try {
            List<NoticiaDTO> noticias = noticiaService.getNoticiasPorStatus(Status.REJEITADO);
            return ResponseEntity.ok(noticias);
        } catch (NoticiaNaoEncontradaException e) {
            return ResponseEntity.status(404).body(e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body("Erro ao listar notícias rejeitadas.");
        }
    }

    @GetMapping
    @Operation(summary = "Listar todas as notícias", description = "Retorna uma lista de todas as notícias cadastradas")
    public ResponseEntity<?> listarTodasAsNoticias() {
        try {
            List<NoticiaDTO> noticias = noticiaService.listarTodasAsNoticias();
            return ResponseEntity.ok(noticias);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body("Erro ao listar as notícias.");
        }
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar notícia por ID", description = "Retorna uma notícia específica com base no ID fornecido")
    public ResponseEntity<?> buscarPorId(@PathVariable Long id) {
        try {
            NoticiaDTO noticiaDTO = noticiaService.buscarPorId(id);
            return ResponseEntity.ok(noticiaDTO);
        } catch (NoticiaNaoEncontradaException e) {
            return ResponseEntity.status(404).body("Notícia não encontrada: " + e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body("Erro ao buscar notícia por ID.");
        }
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/update/{id}")
    @Operation(summary = "Atualizar notícia", description = "Atualiza os dados de uma notícia existente com o ID fornecido")
    public ResponseEntity<?> atualizarNoticia(@PathVariable Long id, @Valid @RequestBody NoticiaDTO noticiaDTO) {
        try {
            NoticiaDTO noticiaAtualizada = noticiaService.atualizarNoticia(id, noticiaDTO);
            return ResponseEntity.ok(noticiaAtualizada);
        } catch (NoticiaNaoEncontradaException e) {
            return ResponseEntity.status(404).body("Notícia não encontrada: " + e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body("Erro ao atualizar notícia.");
        }
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/delete/{id}")
    @Operation(summary = "Deletar notícia", description = "Deleta uma notícia com base no ID fornecido")
    public ResponseEntity<?> deletarNoticia(@PathVariable Long id) {
        try {
            noticiaService.deletarNoticia(id);
            return ResponseEntity.ok("Notícia deletada com sucesso.");
        } catch (NoticiaNaoEncontradaException e) {
            return ResponseEntity.status(404).body("Notícia não encontrada: " + e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body("Erro ao deletar notícia.");
        }
    }

    @GetMapping("/titulo/{titulo}")
    @Operation(summary = "Buscar notícia por título", description = "Retorna uma notícia com base no título fornecido")
    public ResponseEntity<?> buscarPorTitulo(@PathVariable String titulo) {
        try {
            NoticiaDTO noticiaDTO = noticiaService.buscarPorTitulo(titulo);
            return ResponseEntity.ok(noticiaDTO);
        } catch (NoticiaNaoEncontradaException e) {
            return ResponseEntity.status(404).body("Notícia não encontrada: " + e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body("Erro ao buscar notícia por título.");
        }
    }

    @GetMapping("/aprovadas/titulo/{palavraChave}")
    @Operation(summary = "Buscar noticias por palavra-chave no título", description = "Retorna noticias contendo a palavra-chave no título")
    public ResponseEntity<List<NoticiaDTO>> buscarPorPalavraChaveNoTitulo(@PathVariable String palavraChave) {
        try {
            List<NoticiaDTO> noticias = noticiaService.buscarPorPalavraChaveNoTitulo(palavraChave);
            return ResponseEntity.ok(noticias);
        } catch (ProjetoNaoEncontradoException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
        }
    }

    @GetMapping("/categoria/{categoria}")
    @Operation(summary = "Buscar notícia por categoria", description = "Retorna todas as notícias que pertencem à categoria especificada")
    public ResponseEntity<?> buscarPorCategoria(@PathVariable String categoria) {
        try {
            List<NoticiaDTO> noticias = noticiaService.buscarPorCategoria(categoria);
            return ResponseEntity.ok(noticias);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body("Erro ao buscar notícias por categoria.");
        }
    }

    @GetMapping("/data-publicacao/{dataPublicacao}")
    @Operation(summary = "Buscar notícia por data de publicação", description = "Retorna todas as notícias publicadas na data fornecida")
    public ResponseEntity<?> buscarPorDataPublicacao(@PathVariable String dataPublicacao) {
        try {
            LocalDateTime dataConvertida = LocalDateTime.parse(dataPublicacao);
            List<NoticiaDTO> noticias = noticiaService.buscarPorDataPublicacao(dataConvertida);
            return ResponseEntity.ok(noticias);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().body("Formato inválido para a data. Use o padrão: 'yyyy-MM-ddTHH:mm:ss'");
        }
    }

    @GetMapping("/recentes")
    @Operation(summary = "Buscar notícias recentes", description = "Retorna as notícias aprovadas, ordenadas por data de publicação (mais recente primeiro)")
    public ResponseEntity<?> buscarNoticiasRecentes(@RequestParam int limite) {
        try {
            List<NoticiaDTO> noticiasRecentes = noticiaService.buscarNoticiasRecentes(limite);
            return ResponseEntity.ok(noticiasRecentes);
        } catch (NoticiaNaoEncontradaException e) {
            return ResponseEntity.status(404).body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Erro ao buscar notícias recentes.");
        }
    }
}