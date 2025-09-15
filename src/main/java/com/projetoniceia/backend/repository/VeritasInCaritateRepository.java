package com.projetoniceia.backend.repository;

import com.projetoniceia.backend.model.Enum.Status;
import com.projetoniceia.backend.model.Noticia;
import com.projetoniceia.backend.model.VeritasInCaritate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface VeritasInCaritateRepository extends JpaRepository<VeritasInCaritate, Long> {
    List<VeritasInCaritate> findByTituloContainingIgnoreCase(String titulo);
    @Query("SELECT n FROM VeritasInCaritate n ORDER BY n.data DESC")
    Page<VeritasInCaritate> findAllByOrderByDataDesc(Pageable pageable);
}
