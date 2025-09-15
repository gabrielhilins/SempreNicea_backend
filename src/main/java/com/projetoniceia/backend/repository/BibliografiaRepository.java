package com.projetoniceia.backend.repository;

import com.projetoniceia.backend.model.Bibliografia;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
@Repository
public interface BibliografiaRepository extends JpaRepository<Bibliografia, Long> {
    List<Bibliografia> findByTituloContainingIgnoreCase(String titulo);
    @Query("SELECT n FROM Bibliografia n ORDER BY n.data DESC")
    Page<Bibliografia> findAllByOrderByDataDesc(Pageable pageable);
}
