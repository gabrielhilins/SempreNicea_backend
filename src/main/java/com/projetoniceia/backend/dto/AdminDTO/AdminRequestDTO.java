package com.projetoniceia.backend.dto.AdminDTO;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.projetoniceia.backend.dto.EventosDTO.EventosDTO;
import com.projetoniceia.backend.dto.NoticiaDTO.NoticiaDTO;
import com.projetoniceia.backend.dto.ProjetoDTO.ProjetoDTO;
import com.projetoniceia.backend.model.Enum.Role;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class AdminRequestDTO {

    private Long id;

    private String nome;

    private String sobrenome;

    private String email;

    private String senha;

    private Role role;

}
