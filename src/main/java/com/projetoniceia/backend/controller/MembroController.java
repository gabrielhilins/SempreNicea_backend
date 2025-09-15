package com.projetoniceia.backend.controller;

import java.util.List;

import com.projetoniceia.backend.dto.ProjetoDTO.ProjetoDTO;
import com.projetoniceia.backend.exception.Membro.MembroInvalidoException;
import com.projetoniceia.backend.model.Enum.Status;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.projetoniceia.backend.dto.MembroDTO.MembroRequestDTO;
import com.projetoniceia.backend.dto.MembroDTO.MembroResponseDTO;
import com.projetoniceia.backend.exception.Membro.MembroNaoEncontradoException;
import com.projetoniceia.backend.model.Eventos;
import com.projetoniceia.backend.model.Membro;
import com.projetoniceia.backend.model.Projeto;
import com.projetoniceia.backend.repository.MembroRepository;
import com.projetoniceia.backend.service.MembroService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/membros")
@Tag(name = "Membros", description = "Gerenciamento de membros, incluindo criação, atualização, remoção e busca de informações.")
public class MembroController {

    @Autowired
    private MembroService membroService;

    @Autowired
    private MembroRepository membroRepository;

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/add")
    @Operation(summary = "Criar membro (apenas ADMIN)", description = "Cria um membro diretamente com status APROVADO")
    public ResponseEntity<?> criarMembro(@RequestBody MembroRequestDTO membroRequestDTO) {
        try {
            MembroResponseDTO membroCriado = membroService.criarMembro(membroRequestDTO);
            return ResponseEntity.status(HttpStatus.CREATED).body(membroCriado);
        } catch (MembroInvalidoException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PreAuthorize("hasAnyRole('MEMBRO', 'ADMIN')")
    @PostMapping("/solicitar")
    @Operation(summary = "Solicitar membro", description = "Solicita a criação de um membro com status SOLICITADO")
    public ResponseEntity<?> solicitarMembro(@RequestBody MembroRequestDTO membroRequestDTO) {
        try {
            MembroResponseDTO membroSolicitado = membroService.solicitarMembro(membroRequestDTO);
            return ResponseEntity.status(HttpStatus.CREATED).body(membroSolicitado);
        } catch (MembroInvalidoException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/aprovar/{id}")
    @Operation(summary = "Aprovar membro (apenas ADMIN)", description = "Aprova um membro solicitado, mudando o status para APROVADO")
    public ResponseEntity<?> aprovarMembro(@PathVariable Long id) {
        try {
            MembroResponseDTO membroAprovado = membroService.aprovarMembro(id);
            return ResponseEntity.ok(membroAprovado);
        } catch (MembroNaoEncontradoException | MembroInvalidoException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/rejeitar/{id}")
    @Operation(summary = "Rejeitar membro (apenas ADMIN)", description = "Rejeita um membro solicitado, mudando o status para REJEITADO")
    public ResponseEntity<?> rejeitarMembro(@PathVariable Long id) {
        try {
            MembroResponseDTO membroRejeitado = membroService.rejeitarMembro(id);
            return ResponseEntity.ok(membroRejeitado);
        } catch (MembroNaoEncontradoException | MembroInvalidoException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/solicitados")
    @Operation(summary = "Listar membros solicitados (apenas ADMIN)", description = "Retorna todos os membros com status SOLICITADO")
    public ResponseEntity<?> listarMembrosSolicitados() {
        try {
            List<MembroResponseDTO> membros = membroService.getMembrosPorStatus(Status.SOLICITADO);
            return ResponseEntity.ok(membros);
        } catch (MembroNaoEncontradoException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    @GetMapping("/aprovados")
    @Operation(summary = "Listar membros aprovados", description = "Retorna todas as membros com status APROVADO")
    public ResponseEntity<?> listarMembrosAprovados() {
        try {
            List<MembroResponseDTO> membros = membroService.getMembrosPorStatus(Status.APROVADO);
            return ResponseEntity.ok(membros);
        } catch (MembroNaoEncontradoException e) {
            return ResponseEntity.status(404).body(e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body("Erro ao listar membros aprovados.");
        }
    }
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/rejeitados")
    @Operation(summary = "Listar eventos rejeitados", description = "Retorna todas as eventos com status REJEITADO")
    public ResponseEntity<?> listarMembrosRejeitados() {
        try {
            List<MembroResponseDTO> membros = membroService.getMembrosPorStatus(Status.REJEITADO);
            return ResponseEntity.ok(membros);
        } catch (MembroNaoEncontradoException e) {
            return ResponseEntity.status(404).body(e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body("Erro ao listar membros rejeitadas.");
        }
    }

    /**
     * Endpoint para deletar um membro.
     *
     * @param id ID do membro a ser deletado.
     * @return Resposta indicando o sucesso ou erro da operação.
     */
    @PreAuthorize("hasAnyRole('ADMIN', 'MEMBRO')")
    @DeleteMapping("/delete/{id}")
    @Operation(summary = "Deletar membro", description = "Remove um membro do sistema usando seu ID.")
    public ResponseEntity<Void> deletarMembro(@PathVariable Long id) {
        try {
            membroService.deletarMembro(id);
            return ResponseEntity.noContent().build();
        } catch (MembroNaoEncontradoException e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Endpoint para listar todos os membros.
     *
     * @return Lista de todos os membros.
     */
    @PreAuthorize("hasAnyRole('ADMIN', 'MEMBRO')")
    @GetMapping
    @Operation(summary = "Listar membros", description = "Retorna uma lista de todos os membros cadastrados.")
    public ResponseEntity<List<MembroResponseDTO>> listarMembros() {
        List<MembroResponseDTO> membros = membroService.listarTodosMembros();
        return ResponseEntity.ok(membros);
    }

    /**
     * Endpoint para buscar um membro pelo ID.
     *
     * @param id ID do membro.
     * @return O membro encontrado.
     */
    @PreAuthorize("hasAnyRole('ADMIN', 'MEMBRO')")
    @GetMapping("/{id}")
    @Operation(summary = "Buscar membro por ID", description = "Busca um membro específico pelo seu ID.")
    public ResponseEntity<MembroResponseDTO> buscarMembroPorId(@PathVariable Long id) {
        try {
            MembroResponseDTO membro = membroService.buscarMembroPorId(id);
            return ResponseEntity.ok(membro);
        } catch (MembroNaoEncontradoException e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Endpoint para atualizar um membro.
     *
     * @param id ID do membro a ser atualizado.
     * @param membroRequestDTO Dados atualizados do membro.
     * @return O membro atualizado.
     */
    @PreAuthorize("hasAnyRole('ADMIN', 'MEMBRO')")
    @PatchMapping("/update/{id}")  // Corrigido o erro de sintaxe.
    @Operation(summary = "Atualizar membro", description = "Atualiza os dados de um membro existente com base no ID.")
    public ResponseEntity<MembroResponseDTO> atualizarMembro(@PathVariable Long id, @RequestBody MembroRequestDTO membroRequestDTO) {
        try {
            MembroResponseDTO membroAtualizado = membroService.atualizarMembro(id, membroRequestDTO);
            return ResponseEntity.ok(membroAtualizado);
        } catch (MembroNaoEncontradoException e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Endpoint para buscar projetos publicados por um membro.
     *
     * @param id ID do membro.
     * @return Lista de projetos publicados pelo membro.
     */
    @PreAuthorize("hasAnyRole('ADMIN', 'MEMBRO')")
    @GetMapping("/{id}/projetos-publicados")
    @Operation(summary = "Buscar projetos publicados por membro", description = "Busca os projetos publicados por um determinado membro.")
    public ResponseEntity<List<Projeto>> buscarProjetosPostados(@PathVariable Long id) {
        Membro membro = membroRepository.findById(id)
                .orElseThrow(() -> new MembroNaoEncontradoException("Membro não encontrado"));

        List<Projeto> projetos = membroService.buscarProjetosPublicados(id);

        return projetos.isEmpty() ? ResponseEntity.notFound().build() : ResponseEntity.ok(projetos);
    }

    /**
     * Endpoint para buscar eventos publicados por um membro.
     *
     * @param id ID do membro.
     * @return Lista de eventos publicados pelo membro.
     */
    @PreAuthorize("hasAnyRole('ADMIN', 'MEMBRO')")
    @GetMapping("/{id}/eventos-publicados")
    @Operation(summary = "Buscar eventos publicados por membro", description = "Busca os eventos publicados por um determinado membro.")
    public ResponseEntity<List<Eventos>> buscarEventosPostados(@PathVariable Long id) {
        Membro membro = membroRepository.findById(id)
                .orElseThrow(() -> new MembroNaoEncontradoException("Membro não encontrado"));

        List<Eventos> eventos = membroService.buscarEventosPublicados(id);

        return eventos.isEmpty() ? ResponseEntity.notFound().build() : ResponseEntity.ok(eventos);
    }

    /**
     * Endpoint para buscar um membro pelo nome e sobrenome.
     *
     * @param nome Nome do membro.
     * @param sobrenome Sobrenome do membro.
     * @return O membro encontrado.
     */
    @PreAuthorize("hasAnyRole('ADMIN', 'MEMBRO')")
    @GetMapping("/search")
    @Operation(summary = "Buscar membros por nome e/ou sobrenome", description = "Busca membros pelo nome e/ou sobrenome, com parâmetros opcionais.")
    public ResponseEntity<List<MembroResponseDTO>> buscarMembrosPorNomeESobrenome(
            @RequestParam(value = "nome", required = false) String nome,
            @RequestParam(value = "sobrenome", required = false) String sobrenome) {
        try {
            List<MembroResponseDTO> membros = membroService.buscarMembrosPorNomeESobrenome(nome, sobrenome);
            return ResponseEntity.ok(membros);
        } catch (MembroNaoEncontradoException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'MEMBRO')")
    @PostMapping("/projetos-favoritos/{membroId}/favoritar/{projetoId}")
    public ResponseEntity<String> favoritarProjeto(
            @PathVariable Long membroId,
            @PathVariable Long projetoId
    ) {
        membroService.favoritarProjeto(membroId, projetoId);
        return ResponseEntity.ok("Projeto favoritado pelo membro com sucesso!");
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'MEMBRO')")
    @DeleteMapping("/projetos-favoritos/{membroId}/desfavoritar/{projetoId}")
    public ResponseEntity<String> desfavoritarProjeto(
            @PathVariable Long membroId,
            @PathVariable Long projetoId
    ) {
        membroService.desfavoritarProjeto(membroId, projetoId);
        return ResponseEntity.ok("Projeto removido dos favoritos do membro!");
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'MEMBRO')")
    @GetMapping("/projetos-favoritos/{membroId}")
    public ResponseEntity<List<ProjetoDTO>> listarProjetosFavoritos(
            @PathVariable Long membroId
    ) {
        List<ProjetoDTO> projetos = membroService.listarProjetosFavoritos(membroId);
        return ResponseEntity.ok(projetos);
    }
}
