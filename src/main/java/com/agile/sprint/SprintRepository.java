package com.agile.sprint;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface SprintRepository extends JpaRepository<Sprint, Long> {

    List<Sprint> findByProjetIdOrderByDateDebutAsc(Long projetId);

    // D8: only one ACTIVE sprint per project
    boolean existsByProjetIdAndStatut(Long projetId, StatutSprint statut);

    // D23: do the dates overlap another sprint of the project? (exclureId = -1 when creating)
    @Query("""
            SELECT COUNT(s) > 0 FROM Sprint s
            WHERE s.projet.id = :projetId
              AND s.id <> :exclureId
              AND s.dateDebut <= :fin
              AND s.dateFin >= :debut
            """)
    boolean existeChevauchement(@Param("projetId") Long projetId,
                                @Param("debut") LocalDate debut,
                                @Param("fin") LocalDate fin,
                                @Param("exclureId") Long exclureId);
}