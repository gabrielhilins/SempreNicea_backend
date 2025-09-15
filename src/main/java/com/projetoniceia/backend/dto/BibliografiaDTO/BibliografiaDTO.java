package com.projetoniceia.backend.dto.BibliografiaDTO;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class BibliografiaDTO {
    private Long id;
    private String titulo;
    private LocalDate data;
    private String arquivo;
}
