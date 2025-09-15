package com.projetoniceia.backend.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.projetoniceia.backend.model.Enum.Status;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "Projeto")
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class Projeto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 400)
    private String titulo;

    @Column(length = 1200)
    private String descricao;
    
    private String imagem;
    
    private String arquivo;

    private Double mediaAvaliacoes;

    private LocalDateTime dataPublicado;

    @ManyToOne(fetch = FetchType.LAZY)  // Mudando para ManyToOne
    @JoinColumn(name = "publicador_id")  // Relacionando com a chave estrangeira
    @JsonBackReference("membro-projeto")
    private Membro publicador;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "projeto_contribuidores",
        joinColumns = @JoinColumn(name = "projeto_id"),
        inverseJoinColumns = @JoinColumn(name = "membro_id")
    )
    @JsonManagedReference("membro-projeto-contribuidores")
    private List<Membro> contribuidores;
    
    @ManyToOne
    @JoinColumn(name = "area_tematica_id")
    @JsonBackReference("areatematica-projeto")
    private AreasTematicas areaTematica;

    @ManyToMany(mappedBy = "projetosFavoritos", fetch = FetchType.LAZY)
    @JsonBackReference("usuario-projeto-favoritos")
    private List<Usuario> favoritadoPorUsuarios = new ArrayList<>();

    @ManyToMany(mappedBy = "projetosFavoritos", fetch = FetchType.LAZY)
    @JsonBackReference("membro-projeto-favoritos")
    private List<Membro> favoritadoPorMembros = new ArrayList<>();

    @Enumerated(EnumType.STRING)
    private Status status;

}
