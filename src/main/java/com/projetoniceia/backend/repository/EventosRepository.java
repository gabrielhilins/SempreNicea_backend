package com.projetoniceia.backend.repository;

import com.projetoniceia.backend.model.Enum.Status;
import com.projetoniceia.backend.model.Eventos;
import com.projetoniceia.backend.model.Membro;
import com.projetoniceia.backend.model.Projeto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface EventosRepository extends JpaRepository<Eventos, Long> {

  // Método para buscar uma lista de eventos pelo título
  List<Eventos> findByTitulo(String titulo);

  List<Eventos> findByDescricao(String descricao);

  List<Eventos> findByDataEvento(LocalDate dataEvento);
  List<Eventos> findByLocalEventoContainingIgnoreCase(String localEvento);

  List<Eventos> findByPublicador(Membro publicador);
  @Query("SELECT e FROM Eventos e WHERE e.status = :status ORDER BY e.dataPublicado DESC")
  List<Eventos> findByStatusOrderByDataPublicadoDesc(@Param("status") Status status);
  List<Eventos> findByTituloContainingIgnoreCaseAndStatus(String palavraChave, Status status);
  List<Eventos> findByStatus(Status status);
}
