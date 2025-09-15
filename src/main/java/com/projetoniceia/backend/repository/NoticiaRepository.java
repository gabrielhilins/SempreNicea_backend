package com.projetoniceia.backend.repository;

import com.projetoniceia.backend.model.Enum.Status;
import com.projetoniceia.backend.model.Membro;
import com.projetoniceia.backend.model.Noticia;
import com.projetoniceia.backend.model.Projeto;
import org.springframework.cglib.core.Local;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface NoticiaRepository extends JpaRepository<Noticia, Long> {

    Noticia findByTitulo(String titulo);
    List<Noticia> findByCategoria(String categoria);
    List<Noticia> findByDataPublicacao(LocalDateTime dataPublicacao);

    @Query("SELECT n FROM Noticia n WHERE n.status = :status ORDER BY n.dataPublicacao DESC")
    List<Noticia> findByStatusOrderByDataPublicacaoDesc(@Param("status") Status status, Pageable pageable);
    List<Noticia> findByStatus(Status status);
    List<Noticia> findByTituloContainingIgnoreCaseAndStatus(String palavraChave, Status status);
}