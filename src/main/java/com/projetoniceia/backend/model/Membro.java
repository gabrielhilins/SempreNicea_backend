package com.projetoniceia.backend.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.projetoniceia.backend.model.Enum.Role;
import com.projetoniceia.backend.model.Enum.Status;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Entity
@Table(name = "membro")
@DiscriminatorValue("MEMBRO")
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@ToString
public class Membro {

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
    private String fotoFundo;

    @OneToMany(mappedBy = "membro", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference("membro-formacao")
    private List<FormacaoAcademica> formacoesAcademicas = new ArrayList<>();

    @Column
    private LocalDateTime dataCriado;

    @OneToMany(mappedBy = "publicador")
    @JsonManagedReference("membro-projeto")
    private List<Projeto> projetos;

    @ManyToMany(mappedBy = "contribuidores")
    @JsonBackReference("membro-projeto-contribuidores")
    private List<Projeto> projetosContribuidos;

    @OneToMany(mappedBy = "publicador")
    @JsonManagedReference("membro-evento")
    private List<Eventos> eventosPostados;

    @OneToMany(mappedBy = "publicadorNoticia")
    @JsonManagedReference("membro-noticia")
    private List<Noticia> noticiasPostadas;

    @ManyToMany(mappedBy = "contribuidores")
    @JsonBackReference("membro-evento-contribuidores")
    private List<Eventos> eventosContribuidos;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "membro_favoritos", joinColumns = @JoinColumn(name = "membro_id"), inverseJoinColumns = @JoinColumn(name = "projeto_id"))
    @JsonManagedReference("membro-projeto-favoritos")
    private List<Projeto> projetosFavoritos = new ArrayList<>();

    @Enumerated(EnumType.STRING)
    @Column
    private Role role;

    @Enumerated(EnumType.STRING)
    @Column
    private Status status;


    @PrePersist
    public void prePersist() {
        if (dataCriado == null) {
            dataCriado= LocalDateTime.now();
        }
    }

    // metodo para construir o nome completo do membro
    public String getNomeCompleto() {
        String nome = this.nome != null ? this.nome.trim() : "";
        String sobrenome = this.sobrenome != null ? this.sobrenome.trim() : "";
        return Stream.of(nome, sobrenome)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.joining(" "));
    }


}
