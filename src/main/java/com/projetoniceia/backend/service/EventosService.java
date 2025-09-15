package com.projetoniceia.backend.service;

import com.projetoniceia.backend.dto.EventosDTO.EventosDTO;
import com.projetoniceia.backend.exception.Evento.EventoNaoEncontradoException;
import com.projetoniceia.backend.model.Eventos;
import com.projetoniceia.backend.model.Membro;
import com.projetoniceia.backend.model.Enum.Status;
import com.projetoniceia.backend.repository.EventosRepository;
import com.projetoniceia.backend.service.converters.EventoDTOConverter;
import jakarta.mail.MessagingException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class EventosService {

  @Autowired
  private EventosRepository eventosRepository;

  @Autowired
  private EventoDTOConverter eventoDTOConverter;

  @Autowired
  private EmailService emailService;

  // Solicitar um novo evento
  public EventosDTO solicitarEvento(EventosDTO eventosDTO) {
    Eventos evento = eventoDTOConverter.converterDtoParaModel(eventosDTO);
    validarEvento(evento);
    evento.setStatus(Status.SOLICITADO);
    evento.setDataPublicado(null); // Data será definida na aprovação
    Eventos eventoSalvo = eventosRepository.save(evento);
    return eventoDTOConverter.converterModelParaDto(eventoSalvo);
  }

  // Criar evento diretamente (apenas admin)
  public EventosDTO criarEvento(EventosDTO eventosDTO) {
    Eventos evento = eventoDTOConverter.converterDtoParaModel(eventosDTO);
    validarEvento(evento);
    evento.setStatus(Status.APROVADO);
    evento.setDataPublicado(LocalDateTime.now());
    Eventos eventoSalvo = eventosRepository.save(evento);
    return eventoDTOConverter.converterModelParaDto(eventoSalvo);
  }

  // Aprovar evento
  public EventosDTO aprovarEvento(Long id) {
    Eventos evento = eventosRepository.findById(id)
            .orElseThrow(() -> new EventoNaoEncontradoException("Evento não encontrado com id: " + id));
    if (evento.getStatus() != Status.SOLICITADO) {
      throw new IllegalArgumentException("O evento não está no estado SOLICITADO.");
    }
    evento.setStatus(Status.APROVADO);
    evento.setDataPublicado(LocalDateTime.now());
    Eventos savedEvento = eventosRepository.save(evento);

    // Send email notification
    try {
      String mensagem = "<h3>Notificação do Sistema Sempre Niceia</h3><p>Seu evento '" + evento.getTitulo() + "' foi aprovado com sucesso!</p>";
      emailService.enviarEmail(
              evento.getPublicador().getEmail(),
              "Aprovação de Evento",
              mensagem
      );
    } catch (MessagingException e) {
      throw new RuntimeException("Falha ao enviar e-mail para publicador do evento ID: " + id, e);
    }
    return eventoDTOConverter.converterModelParaDto(savedEvento);
  }

  // Rejeitar evento
  public EventosDTO rejeitarEvento(Long id) {
    Eventos evento = eventosRepository.findById(id)
            .orElseThrow(() -> new EventoNaoEncontradoException("Evento não encontrado com id: " + id));
    if (evento.getStatus() != Status.SOLICITADO) {
      throw new IllegalArgumentException("O evento não está no estado SOLICITADO.");
    }
    evento.setStatus(Status.REJEITADO);
    Eventos savedEvento = eventosRepository.save(evento);

    // Send email notification
    try {
      String mensagem = "<h3>Notificação do Sistema Sempre Niceia</h3><p>Seu evento '" + evento.getTitulo() + "' foi rejeitado.</p>";
      emailService.enviarEmail(
              evento.getPublicador().getEmail(),
              "Rejeição de Evento",
              mensagem
      );
    } catch (MessagingException e) {
      throw new RuntimeException("Falha ao enviar e-mail para publicador do evento ID: " + id, e);
    }
    return eventoDTOConverter.converterModelParaDto(savedEvento);
  }

  // Listar eventos por status
  public List<EventosDTO> getEventosPorStatus(Status status) {
    List<Eventos> eventos = eventosRepository.findByStatus(status);
    if (eventos.isEmpty()) {
      throw new EventoNaoEncontradoException("Nenhum evento encontrado com status: " + status);
    }
    return eventos.stream()
            .map(eventoDTOConverter::converterModelParaDto)
            .collect(Collectors.toList());
  }

  // Métodos existentes ajustados
  public List<EventosDTO> getAllEventos() {
    List<Eventos> eventos = eventosRepository.findAll();
    return eventos.stream()
            .map(eventoDTOConverter::converterModelParaDto)
            .collect(Collectors.toList());
  }

  public EventosDTO getById(Long id) {
    Eventos evento = eventosRepository.findById(id)
            .orElseThrow(() -> new EventoNaoEncontradoException("Evento com ID: " + id + " não encontrado."));
    return eventoDTOConverter.converterModelParaDto(evento);
  }

  public List<EventosDTO> buscarPorPalavraChaveNoTitulo(String palavraChave) {
    List<Eventos> eventos = eventosRepository.findByTituloContainingIgnoreCaseAndStatus(palavraChave, Status.APROVADO);
    if (eventos.isEmpty()) {
      throw new EventoNaoEncontradoException("Nenhum evento aprovado encontrado com a palavra-chave: " + palavraChave);
    }
    return eventos.stream()
            .map(eventoDTOConverter::converterModelParaDto)
            .collect(Collectors.toList());
  }

  public List<EventosDTO> getByTitulos(String titulo) {
    List<Eventos> eventos = eventosRepository.findByTitulo(titulo);
    return eventos.stream()
            .map(eventoDTOConverter::converterModelParaDto)
            .collect(Collectors.toList());
  }

  public List<EventosDTO> getByPublicador(Membro publicador) {
    List<Eventos> eventos = eventosRepository.findByPublicador(publicador);
    return eventos.stream()
            .map(eventoDTOConverter::converterModelParaDto)
            .collect(Collectors.toList());
  }

  public List<EventosDTO> getByDescricao(String descricao) {
    List<Eventos> eventos = eventosRepository.findByDescricao(descricao);
    return eventos.stream()
            .map(eventoDTOConverter::converterModelParaDto)
            .collect(Collectors.toList());
  }

  public List<EventosDTO> buscarEventoPorDataEvento(LocalDate dataEvento) {
    List<Eventos> eventos = eventosRepository.findByDataEvento(dataEvento);
    return eventos.stream()
            .map(eventoDTOConverter::converterModelParaDto)
            .collect(Collectors.toList());
  }

  public void deleteByIdPorId(Long id) {
    if (!eventosRepository.existsById(id)) {
      throw new EventoNaoEncontradoException("Evento com ID: " + id + " não encontrado no sistema.");
    }
    eventosRepository.deleteById(id);
  }

  public EventosDTO atualizarEventoPorId(Long id, EventosDTO eventoDetailsDTO) {
    if (eventoDetailsDTO == null) {
      throw new IllegalArgumentException("Os detalhes do evento não podem ser nulos.");
    }
    Eventos eventoExistente = eventosRepository.findById(id)
            .orElseThrow(() -> new EventoNaoEncontradoException("Evento com ID: " + id + " não encontrado."));
    Eventos evento = eventoDTOConverter.converterDtoParaModel(eventoDetailsDTO);
    validarEvento(evento);
    evento.setId(eventoExistente.getId());
    if (eventoDetailsDTO.getPublicadorId() != null) {
      Membro publicador = new Membro();
      publicador.setId(eventoDetailsDTO.getPublicadorId());
      evento.setPublicador(publicador);
    }
    if (eventoDetailsDTO.getContribuidoresId() != null) {
      List<Membro> contribuidores = eventoDetailsDTO.getContribuidoresId().stream()
              .map(idContribuidor -> {
                Membro membro = new Membro();
                membro.setId(idContribuidor);
                return membro;
              }).collect(Collectors.toList());
      evento.setContribuidores(contribuidores);
    }
    if (eventoDetailsDTO.getTitulo() != null) {
      evento.setTitulo(eventoDetailsDTO.getTitulo());
    }
    if (eventoDetailsDTO.getDescricao() != null) {
      evento.setDescricao(eventoDetailsDTO.getDescricao());
    }
    if (eventoDetailsDTO.getArquivosMidia() != null) {
      evento.setArquivosMidia(eventoDetailsDTO.getArquivosMidia());
    }
    if (eventoDetailsDTO.getDataEvento() != null) {
      evento.setDataEvento(eventoDetailsDTO.getDataEvento());
    }
    Eventos eventoAtualizado = eventosRepository.save(evento);
    return eventoDTOConverter.converterModelParaDto(eventoAtualizado);
  }

  public List<EventosDTO> getEventosRecentes() {
    List<Eventos> eventos = eventosRepository.findByStatusOrderByDataPublicadoDesc(Status.APROVADO);
    if (eventos.isEmpty()) {
      throw new EventoNaoEncontradoException("Nenhum evento aprovado com data futura encontrado.");
    }
    return eventos.stream()
            .map(eventoDTOConverter::converterModelParaDto)
            .collect(Collectors.toList());
  }

  private void validarEvento(Eventos evento) {
    if (evento.getTitulo() == null || evento.getTitulo().isEmpty() || evento.getTitulo().length() > 255) {
      throw new IllegalArgumentException("O título do evento não pode ser nulo, vazio ou exceder 255 caracteres.");
    }
    if (evento.getDescricao() == null || evento.getDescricao().isEmpty() || evento.getDescricao().length() > 1000) {
      throw new IllegalArgumentException("A descrição do evento não pode ser nula, vazia ou exceder 1000 caracteres.");
    }
    if (evento.getDataEvento() == null) {
      throw new IllegalArgumentException("A data do evento não pode ser nula.");
    }
  }
}