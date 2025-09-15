package com.projetoniceia.backend.controller;

import com.projetoniceia.backend.dto.EventosDTO.EventosDTO;
import com.projetoniceia.backend.dto.NoticiaDTO.NoticiaDTO;
import com.projetoniceia.backend.exception.Evento.EventoNaoEncontradoException;
import com.projetoniceia.backend.exception.Noticia.NoticiaNaoEncontradaException;
import com.projetoniceia.backend.model.Eventos;
import com.projetoniceia.backend.model.Membro;
import com.projetoniceia.backend.model.Enum.Status;
import com.projetoniceia.backend.service.EventosService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/evento")
@Tag(name = "Eventos", description = "Gerenciamento de eventos")
public class EventosController {

  @Autowired
  private EventosService eventosService;

  @PreAuthorize("hasRole('ADMIN')")
  @PostMapping("/add")
  @Operation(summary = "Adicionar evento (apenas ADMIN)", description = "Cria um evento diretamente com status APROVADO")
  public ResponseEntity<?> inserirEvento(@Valid @RequestBody EventosDTO evento) {
    try {
      EventosDTO eventoCriado = eventosService.criarEvento(evento);
      return ResponseEntity.status(201).body(eventoCriado);
    } catch (IllegalArgumentException e) {
      return ResponseEntity.badRequest().body("Erro ao adicionar evento: " + e.getMessage());
    } catch (Exception e) {
      return internalServerError("Erro inesperado ao adicionar evento.", e);
    }
  }

  @PreAuthorize("hasAnyRole('MEMBRO', 'ADMIN')")
  @PostMapping("/solicitar")
  @Operation(summary = "Solicitar evento", description = "Solicita a criação de um evento com status SOLICITADO")
  public ResponseEntity<?> solicitarEvento(@Valid @RequestBody EventosDTO evento) {
    try {
      EventosDTO eventoSolicitado = eventosService.solicitarEvento(evento);
      return ResponseEntity.status(201).body(eventoSolicitado);
    } catch (IllegalArgumentException e) {
      return ResponseEntity.badRequest().body("Erro ao solicitar evento: " + e.getMessage());
    } catch (Exception e) {
      return internalServerError("Erro inesperado ao solicitar evento.", e);
    }
  }

  @PreAuthorize("hasRole('ADMIN')")
  @PatchMapping("/aprovar/{id}")
  @Operation(summary = "Aprovar evento (apenas ADMIN)", description = "Aprova um evento solicitado, mudando o status para APROVADO")
  public ResponseEntity<?> aprovarEvento(@PathVariable Long id) {
    try {
      EventosDTO eventoAprovado = eventosService.aprovarEvento(id);
      return ResponseEntity.ok(eventoAprovado);
    } catch (EventoNaoEncontradoException | IllegalArgumentException e) {
      return ResponseEntity.status(404).body(e.getMessage());
    } catch (Exception e) {
      return internalServerError("Erro ao aprovar evento.", e);
    }
  }

  @PreAuthorize("hasRole('ADMIN')")
  @PatchMapping("/rejeitar/{id}")
  @Operation(summary = "Rejeitar evento (apenas ADMIN)", description = "Rejeita um evento solicitado, mudando o status para REJEITADO")
  public ResponseEntity<?> rejeitarEvento(@PathVariable Long id) {
    try {
      EventosDTO eventoRejeitado = eventosService.rejeitarEvento(id);
      return ResponseEntity.ok(eventoRejeitado);
    } catch (EventoNaoEncontradoException | IllegalArgumentException e) {
      return ResponseEntity.status(404).body(e.getMessage());
    } catch (Exception e) {
      return internalServerError("Erro ao rejeitar evento.", e);
    }
  }

  @PreAuthorize("hasRole('ADMIN')")
  @GetMapping("/solicitados")
  @Operation(summary = "Listar eventos solicitados (apenas ADMIN)", description = "Retorna todos os eventos com status SOLICITADO")
  public ResponseEntity<?> listarEventosSolicitados() {
    try {
      List<EventosDTO> eventos = eventosService.getEventosPorStatus(Status.SOLICITADO);
      return ResponseEntity.ok(eventos);
    } catch (EventoNaoEncontradoException e) {
      return ResponseEntity.status(404).body(e.getMessage());
    } catch (Exception e) {
      return internalServerError("Erro ao listar eventos solicitados.", e);
    }
  }

  @GetMapping("/aprovados")
  @Operation(summary = "Listar eventos aprovados", description = "Retorna todas as eventos com status APROVADO")
  public ResponseEntity<?> listarEventosAprovados() {
    try {
      List<EventosDTO> eventos = eventosService.getEventosPorStatus(Status.APROVADO);
      return ResponseEntity.ok(eventos);
    } catch (NoticiaNaoEncontradaException e) {
      return ResponseEntity.status(404).body(e.getMessage());
    } catch (Exception e) {
      e.printStackTrace();
      return ResponseEntity.status(500).body("Erro ao listar eventos aprovados.");
    }
  }
  @PreAuthorize("hasRole('ADMIN')")
  @GetMapping("/rejeitados")
  @Operation(summary = "Listar eventos rejeitados", description = "Retorna todas as eventos com status REJEITADO")
  public ResponseEntity<?> listarEventosRejeitados() {
    try {
      List<EventosDTO> eventos = eventosService.getEventosPorStatus(Status.REJEITADO);
      return ResponseEntity.ok(eventos);
    } catch (EventoNaoEncontradoException e) {
      return ResponseEntity.status(404).body(e.getMessage());
    } catch (Exception e) {
      e.printStackTrace();
      return ResponseEntity.status(500).body("Erro ao listar eventos rejeitadas.");
    }
  }

  @GetMapping
  @Operation(summary = "Listar todos eventos", description = "Retorna uma lista com todos os eventos")
  public ResponseEntity<?> getAllEventos() {
    try {
      List<EventosDTO> eventos = eventosService.getAllEventos();
      if (eventos.isEmpty()) {
        return ResponseEntity.status(404).body("Nenhum evento encontrado.");
      }
      return ResponseEntity.ok(eventos);
    } catch (Exception e) {
      return internalServerError("Erro ao buscar todos os eventos.", e);
    }
  }

  @GetMapping("/titulo/{titulo}")
  @Operation(summary = "Buscar evento por título", description = "Busca eventos pelo título completo")
  public ResponseEntity<?> getTitulo(@PathVariable String titulo) {
    try {
      List<EventosDTO> eventos = eventosService.getByTitulos(titulo);
      if (eventos.isEmpty()) {
        return ResponseEntity.status(404).body("Nenhum evento encontrado com o título: " + titulo);
      }
      return ResponseEntity.ok(eventos);
    } catch (Exception e) {
      return internalServerError("Erro ao buscar eventos por título.", e);
    }
  }
  @GetMapping("/{id}")
  @Operation(summary = "Buscar evento por id", description = "Busca eventos pelo id")
  public ResponseEntity<?> getById(@PathVariable long id) {
    try {
      EventosDTO eventos = eventosService.getById(id);
      if (eventos == null) {
        return ResponseEntity.status(404).body("Nenhum evento encontrado com o id: " + id);
      }
      return ResponseEntity.ok(eventos);
    } catch (Exception e) {
      return internalServerError("Erro ao buscar eventos por título.", e);
    }
  }

  @PreAuthorize("hasAnyRole('ADMIN', 'MEMBRO')")
  @GetMapping("/publicador/{publicadorId}")
  @Operation(summary = "Buscar evento por publicador", description = "Busca eventos pelo ID do publicador")
  public ResponseEntity<?> getPublicador(@PathVariable Long publicadorId) {
    try {
      Membro publicador = new Membro();
      publicador.setId(publicadorId);
      List<EventosDTO> eventos = eventosService.getByPublicador(publicador);
      if (eventos.isEmpty()) {
        return ResponseEntity.status(404).body("Nenhum evento encontrado para o publicador ID: " + publicadorId);
      }
      return ResponseEntity.ok(eventos);
    } catch (Exception e) {
      return internalServerError("Erro ao buscar eventos por publicador.", e);
    }
  }

  @GetMapping("/descricao/{descricao}")
  @Operation(summary = "Buscar evento por descrição", description = "Busca eventos pela descrição")
  public ResponseEntity<?> getDescricao(@PathVariable String descricao) {
    try {
      List<EventosDTO> eventos = eventosService.getByDescricao(descricao);
      if (eventos.isEmpty()) {
        return ResponseEntity.status(404).body("Nenhum evento encontrado com a descrição: " + descricao);
      }
      return ResponseEntity.ok(eventos);
    } catch (Exception e) {
      return internalServerError("Erro ao buscar eventos por descrição.", e);
    }
  }

  @PreAuthorize("hasRole('ADMIN')")
  @DeleteMapping("/delete/{id}")
  @Operation(summary = "Deletar evento", description = "Deleta um evento pelo ID")
  public ResponseEntity<?> deleteEvento(@PathVariable Long id) {
    try {
      eventosService.deleteByIdPorId(id);
      return ResponseEntity.noContent().build();
    } catch (EventoNaoEncontradoException e) {
      return ResponseEntity.status(404).body("Evento não encontrado para ID: " + id);
    } catch (Exception e) {
      return internalServerError("Erro ao deletar evento.", e);
    }
  }

  @PreAuthorize("hasRole('ADMIN')")
  @PatchMapping("/update/{id}")
  @Operation(summary = "Atualizar evento", description = "Atualiza os detalhes de um evento pelo ID")
  public ResponseEntity<?> updateEvento(@PathVariable Long id, @Valid @RequestBody EventosDTO eventoDetails) {
    try {
      EventosDTO updatedEvento = eventosService.atualizarEventoPorId(id, eventoDetails);
      return ResponseEntity.ok(updatedEvento);
    } catch (EventoNaoEncontradoException e) {
      return ResponseEntity.status(404).body("Evento não encontrado para ID: " + id);
    } catch (Exception e) {
      return internalServerError("Erro ao atualizar evento.", e);
    }
  }

  @GetMapping("/data/{dataEvento}")
  @Operation(summary = "Buscar evento por data", description = "Busca eventos pela data do evento")
  public ResponseEntity<?> buscarEventoPorData(@PathVariable LocalDate dataEvento) {
    try {
      List<EventosDTO> eventos = eventosService.buscarEventoPorDataEvento(dataEvento);
      if (eventos.isEmpty()) {
        return ResponseEntity.status(404).body("Nenhum evento encontrado para a data: " + dataEvento);
      }
      return ResponseEntity.ok(eventos);
    } catch (Exception e) {
      return internalServerError("Erro ao buscar eventos por data.", e);
    }
  }

  @GetMapping("/aprovados/titulo/{palavraChave}")
  @Operation(summary = "Buscar evento por palavra-chave no título", description = "Busca eventos contendo a palavra-chave no título")
  public ResponseEntity<?> buscarPorPalavraChaveNoTitulo(@PathVariable String palavraChave) {
    try {
      List<EventosDTO> eventos = eventosService.buscarPorPalavraChaveNoTitulo(palavraChave);
      if (eventos.isEmpty()) {
        return ResponseEntity.status(404).body("Nenhum evento encontrado contendo a palavra-chave: " + palavraChave);
      }
      return ResponseEntity.ok(eventos);
    } catch (Exception e) {
      return internalServerError("Erro ao buscar eventos por palavra-chave no título.", e);
    }
  }

  @GetMapping("/recentes")
  @Operation(summary = "Buscar eventos recentes", description = "Retorna até 5 eventos aprovados com data futura, ordenados por data de publicação (mais recente primeiro)")
  public ResponseEntity<?> buscarEventosRecentes() {
    try {
      List<EventosDTO> eventosRecentes = eventosService.getEventosRecentes();
      return ResponseEntity.ok(eventosRecentes);
    } catch (EventoNaoEncontradoException e) {
      return ResponseEntity.status(404).body(e.getMessage());
    } catch (Exception e) {
      return ResponseEntity.status(500).body("Erro ao buscar eventos recentes.");
    }
  }


  private ResponseEntity<String> internalServerError(String message, Exception e) {
    e.printStackTrace();
    return ResponseEntity.status(500).body(message + " Detalhes: " + e.getMessage());
  }
}