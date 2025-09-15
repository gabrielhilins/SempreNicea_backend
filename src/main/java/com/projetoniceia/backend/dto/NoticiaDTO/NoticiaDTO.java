package com.projetoniceia.backend.dto.NoticiaDTO;

import java.time.LocalDate;
import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.projetoniceia.backend.model.Enum.Status;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class NoticiaDTO {
    private Long id;
    private String titulo;
    private String conteudo;
    private String categoria;
    private Long publicadorId;
    private String publicadorNomeESobrenome;
    private String imagemUrl;
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss'Z'")
    private LocalDateTime dataPublicacao;
    private Status status;
}