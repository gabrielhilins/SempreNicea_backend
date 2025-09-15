package com.projetoniceia.backend.dto.FormacaoAcademicaDTO;

import com.projetoniceia.backend.model.Enum.SituacaoFormacao;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class FormacaoAcademicaDTO {
    private Long id;
    private String areaEstudo;
    private String instituicao;
    private String diploma;
    private SituacaoFormacao situacao;
    private String descricao;
    private LocalDate dataInicio;
    private LocalDate dataFim;
}
