package com.projetoniceia.backend.dto.UsuarioDTO;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.projetoniceia.backend.model.Enum.Role;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@NoArgsConstructor
@Getter
@Setter
@AllArgsConstructor
public class UsuarioResponseDTO {

    @JsonProperty("id")
    private Long id;

    @JsonProperty("nome")
    private String nome;

    @JsonProperty("sobrenome")
    private String sobrenome;

    @JsonProperty("email")
    private String email;

    @JsonProperty("bio")
    private String bio;

    @JsonProperty("contato")
    private String contato;

    @JsonProperty("localizacao")
    private String localizacao;

    @JsonProperty("fotoPerfil")
    private String fotoPerfil;

    @JsonProperty("role")
    private Role role;

    private List<Long> projetosFavoritosId = new ArrayList<>();
}
