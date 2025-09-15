package com.projetoniceia.backend.repository;

import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.projetoniceia.backend.model.AreasTematicas;

@Repository
public interface AreasTematicasRepository extends JpaRepository<AreasTematicas, Long> {

  List<AreasTematicas> findByTitulo(String titulo);

  List<AreasTematicas> findByDescricao(String descricao);

  List<AreasTematicas> findByDataInicioAndAndDataTermino(LocalDate dataInicio, LocalDate dataTermino);
}