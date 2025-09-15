package com.projetoniceia.backend.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.projetoniceia.backend.model.Enum.Status;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "noticia")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor

public class Noticia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String titulo;

    @Column(nullable = false, length = 500)
    private String conteudo;

    @Column(nullable = false)
    private String imagemUrl;

    @Column
    private String categoria;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "publicador_id", nullable = false)
    @JsonManagedReference("membro-noticia")
    private Membro publicadorNoticia;

    @Column(name = "data_publicacao")
    private LocalDateTime dataPublicacao;

    @Enumerated(EnumType.STRING)
    private Status status;

}