package com.projetoniceia.backend.dto.ProjetoDTO;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.projetoniceia.backend.model.Enum.Status;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class ProjetoDTO {
    private Long id;
    private String titulo;
    private String descricao;
    private String imagem;
    private String arquivo;
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss'Z'")
    private LocalDateTime dataPublicado;
    private Long publicadorId;
    private String publicadorNomeESobrenome;
    private List<Long> contribuidoresId = new ArrayList<>();
    private List<String> contribuidoresNomeESobrenome = new ArrayList<>();
    private Long areaTematicaId;
    private String areaTematicaTitulo;
    private List<Long> favoritadoPorUsuariosId = new ArrayList<>();
    private List<Long> favoritadoPorMembrosId = new ArrayList<>();
    private Status status;

}
