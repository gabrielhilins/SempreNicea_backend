package com.projetoniceia.backend.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import com.projetoniceia.backend.model.Enum.Status;
import com.projetoniceia.backend.model.Membro;
import com.projetoniceia.backend.model.Projeto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface ProjetoRepository extends JpaRepository<Projeto, Long>{
    List<Projeto> findByTitulo(String titulo);

    List<Projeto> findByPublicador(Membro publicador);

    List<Projeto> findByDescricao(String descricao);

    Optional<Projeto> findByDataPublicado(LocalDateTime dataPublicado);
    @Query("SELECT p FROM Projeto p WHERE p.status = :status ORDER BY p.dataPublicado DESC")
    List<Projeto> findTop5ByStatusOrderByDataPublicadoDesc(@Param("status") Status status);
    List<Projeto> findByTituloContainingIgnoreCaseAndStatus(String palavraChave, Status status);
    List<Projeto> findByStatus(Status status);

}
