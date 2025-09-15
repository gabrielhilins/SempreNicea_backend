package com.projetoniceia.backend.model;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.projetoniceia.backend.model.Enum.SituacaoFormacao;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Entity
@Table(name = "FormacaoAcademica")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class FormacaoAcademica {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String areaEstudo;
    @Column(nullable = false)
    private String instituicao;
    @Enumerated(EnumType.STRING)
    @Column
    private SituacaoFormacao situacao;
    @Column
    private String diploma;
    @Column(length = 1000)
    private String descricao;
    @Column(nullable = false)
    private LocalDate dataInicio;
    private LocalDate dataFim;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "membro_id", nullable = false)
    @JsonBackReference
    private Membro membro;
}
