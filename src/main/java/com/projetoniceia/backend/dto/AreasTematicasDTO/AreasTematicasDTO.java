package com.projetoniceia.backend.dto.AreasTematicasDTO;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class AreasTematicasDTO {

    private Long id;
    private String titulo;

    private String descricao;

    private String imagem;

    private LocalDate dataInicio;

    private LocalDate dataTermino;

    private String tempoTotal;
}
