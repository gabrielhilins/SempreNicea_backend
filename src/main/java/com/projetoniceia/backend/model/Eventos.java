package com.projetoniceia.backend.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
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
@Table(name = "Eventos")
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class Eventos {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  private String titulo;

  @Column(length = 1000)
  private String descricao;

  private String arquivosMidia;

  private LocalDate dataEvento;
  private String localEvento;

  private LocalDateTime dataPublicado;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "publicador_id", nullable = false)
  @JsonBackReference("membro-evento")
  private Membro publicador;

  @ManyToMany
  @JoinTable(name = "evento_contribuidores", joinColumns = @JoinColumn(name = "evento_id"), inverseJoinColumns = @JoinColumn(name = "membro_id"))
  @JsonManagedReference("membro-evento-contribuidores")
  private List<Membro> contribuidores;

  @Enumerated(EnumType.STRING)
  private Status status;

}