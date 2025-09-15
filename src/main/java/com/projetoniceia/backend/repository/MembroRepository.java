package com.projetoniceia.backend.repository;

import com.projetoniceia.backend.model.Enum.Status;
import org.springframework.data.jpa.repository.JpaRepository;

import com.projetoniceia.backend.model.Membro;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface MembroRepository extends JpaRepository<Membro, Long> {

    Membro findByEmail(String email);
    Optional<Membro> findByNomeIgnoreCaseAndSobrenomeIgnoreCase(String nome, String sobrenome);
    @Query("SELECT m FROM Membro m WHERE " +
            "(:nome IS NULL OR LOWER(m.nome) LIKE LOWER(CONCAT('%', :nome, '%'))) AND " +
            "(:sobrenome IS NULL OR LOWER(m.sobrenome) LIKE LOWER(CONCAT('%', :sobrenome, '%')))")
    List<Membro> findByNomeAndSobrenome(@Param("nome") String nome, @Param("sobrenome") String sobrenome);
    List<Membro> findByStatus(Status status);
}
