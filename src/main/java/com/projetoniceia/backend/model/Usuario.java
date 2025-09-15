package com.projetoniceia.backend.model;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.projetoniceia.backend.model.Enum.Role;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "usuario")
@DiscriminatorValue("USUARIO")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@ToString
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nome;

    @Column(nullable = false)
    private String sobrenome;


    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String senha;

    @Column(length = 1000)
    private String bio;

    @Column(length = 20)
    private String contato;

    @Column
    private String localizacao;

    @Column
    private String fotoPerfil;

    @Column
    private LocalDateTime dataCriado;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "usuario_favoritos", joinColumns = @JoinColumn(name = "usuario_id"), inverseJoinColumns = @JoinColumn(name = "projeto_id"))
    @JsonManagedReference("usuario-projeto-favoritos")
    private List<Projeto> projetosFavoritos = new ArrayList<>();

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    @PrePersist
    public void prePersist() {
        if (dataCriado == null) {
            dataCriado = LocalDateTime.now();
        }
    }



}
