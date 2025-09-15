package com.projetoniceia.backend.dto.EventosDTO;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.projetoniceia.backend.model.Enum.Status;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter

public class EventosDTO {
  private Long id; // Pra idetificar o evento
  private String titulo; // Título do evento
  private String descricao; // Descrição do evento
  private String arquivosMidia; // arquivos de mídia relacionados ao evento
  private LocalDate dataEvento; // Data do evento
  private String localEvento;
  private Long publicadorId;
  private String publicadorNomeESobrenome;
  private List<Long> contribuidoresId = new ArrayList<>();
  private List<String> contribuidoresNomeESobrenome = new ArrayList<>();
  private Status status;
}
