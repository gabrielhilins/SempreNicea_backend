package com.projetoniceia.backend.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.*;

@Entity
@Table(name = "Bibliografia")
@Getter
@Setter
@ToString
public class Bibliografia extends Documento{
}
