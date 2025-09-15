package com.projetoniceia.backend.model;

import java.time.LocalDate;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "AreasTematicas")
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class AreasTematicas{

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 80)
    private String titulo;

    @Column(length = 1000)
    private String descricao;

    private String imagem;

    private LocalDate dataInicio;

    private LocalDate dataTermino;

    private String tempoTotal;

    @OneToMany(mappedBy = "areaTematica")
    @JsonManagedReference("areatematica-projeto")
    private List<Projeto> projetos;

}