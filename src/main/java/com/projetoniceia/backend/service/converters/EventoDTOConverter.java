package com.projetoniceia.backend.service.converters;

import com.projetoniceia.backend.dto.EventosDTO.EventosDTO;
import com.projetoniceia.backend.model.Eventos;
import com.projetoniceia.backend.model.Membro;
import com.projetoniceia.backend.repository.MembroRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
@AllArgsConstructor
public class EventoDTOConverter {

    private final MembroRepository membroRepository;

    // Converter de DTO para Model (Eventos)
    public Eventos converterDtoParaModel(EventosDTO eventosDTO) {
        Eventos eventos = new Eventos();
        eventos.setId(eventosDTO.getId());
        eventos.setTitulo(eventosDTO.getTitulo());
        eventos.setDescricao(eventosDTO.getDescricao());
        eventos.setArquivosMidia(eventosDTO.getArquivosMidia());
        eventos.setDataEvento(eventosDTO.getDataEvento());
        eventos.setLocalEvento(eventosDTO.getLocalEvento());
        eventos.setStatus(eventosDTO.getStatus());

        // Definir o publicador do evento com base no ID
        if (eventosDTO.getPublicadorId() != null) {
            Membro publicador = membroRepository.findById(eventosDTO.getPublicadorId())
                    .orElseThrow(() -> new RuntimeException("Publicador com ID " + eventosDTO.getPublicadorId() + " não encontrado."));
            eventos.setPublicador(publicador);
        }

        // Definir os contribuintes com base nos IDs
        if (eventosDTO.getContribuidoresId() != null && !eventosDTO.getContribuidoresId().isEmpty()) {
            List<Membro> contribuidores = eventosDTO.getContribuidoresId().stream()
                    .map(contribuidorId -> membroRepository.findById(contribuidorId)
                            .orElseThrow(() -> new RuntimeException("Contribuidor com ID " + contribuidorId + " não encontrado.")))
                    .collect(Collectors.toList());
            eventos.setContribuidores(contribuidores);
        } else {
            eventos.setContribuidores(List.of());
        }

        return eventos;
    }

    // Converter de Model para DTO (EventosDTO)
    public EventosDTO converterModelParaDto(Eventos eventos) {
        EventosDTO eventosDTO = new EventosDTO();
        eventosDTO.setId(eventos.getId());
        eventosDTO.setTitulo(eventos.getTitulo());
        eventosDTO.setDescricao(eventos.getDescricao());
        eventosDTO.setArquivosMidia(eventos.getArquivosMidia());
        eventosDTO.setDataEvento(eventos.getDataEvento());
        eventosDTO.setLocalEvento(eventos.getLocalEvento());
        eventosDTO.setStatus(eventos.getStatus());

        // Setar nome completo do publicador e seu ID
        if (eventos.getPublicador() != null) {
            eventosDTO.setPublicadorId(eventos.getPublicador().getId());
            eventosDTO.setPublicadorNomeESobrenome(eventos.getPublicador().getNomeCompleto());
        }

        // Setar nome completo dos contribuintes e seus IDs
        if (eventos.getContribuidores() != null && !eventos.getContribuidores().isEmpty()) {
            eventosDTO.setContribuidoresId(eventos.getContribuidores().stream()
                    .map(Membro::getId)
                    .collect(Collectors.toList()));
            eventosDTO.setContribuidoresNomeESobrenome(eventos.getContribuidores().stream()
                    .map(Membro::getNomeCompleto)
                    .collect(Collectors.toList()));
        } else {
            eventosDTO.setContribuidoresId(List.of());
            eventosDTO.setContribuidoresNomeESobrenome(List.of());
        }

        return eventosDTO;
    }
}