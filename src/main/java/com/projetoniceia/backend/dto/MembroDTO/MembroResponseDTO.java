package com.projetoniceia.backend.dto.MembroDTO;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.projetoniceia.backend.dto.EventosDTO.EventosDTO;
import com.projetoniceia.backend.dto.FormacaoAcademicaDTO.FormacaoAcademicaDTO;
import com.projetoniceia.backend.dto.NoticiaDTO.NoticiaDTO;
import com.projetoniceia.backend.dto.ProjetoDTO.ProjetoDTO;
import com.projetoniceia.backend.model.Enum.Role;
import com.projetoniceia.backend.model.Enum.Status;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class MembroResponseDTO {

    private Long id;
    private String nome;
    private String sobrenome;
    private String email;
    private String bio;
    private String contato;
    private String localizacao;
    private String fotoPerfil;
    private String fotoFundo;
    private List<FormacaoAcademicaDTO> formacoesAcademicas;
    private List<Long> projetosPostadosId;
    private List<Long> eventosPostadosId;
    private List<Long> noticiasPostadasId;
    private Role role;
    private List<Long> projetosFavoritosId = new ArrayList<>();
    private Status status;
}
