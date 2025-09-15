package com.projetoniceia.backend.dto.LoginDTO;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class LoginResponse {
    private String message;
    private String email;

    private String nome;
    private String sobrenome;
    private String role;
    private Long id;
    private String token;

}
