package com.projetoniceia.backend.repository;

import com.projetoniceia.backend.model.Membro;
import com.projetoniceia.backend.model.Usuario;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    Usuario findByEmail(String email);
    @Query("SELECT u FROM Usuario u WHERE " +
            "(:nome IS NULL OR LOWER(u.nome) LIKE LOWER(CONCAT('%', :nome, '%'))) AND " +
            "(:sobrenome IS NULL OR LOWER(u.sobrenome) LIKE LOWER(CONCAT('%', :sobrenome, '%')))")
    List<Usuario> findByNomeAndSobrenome(@Param("nome") String nome, @Param("sobrenome") String sobrenome);

    Optional<Usuario> findByDataCriado(LocalDateTime dataCriado);
}
