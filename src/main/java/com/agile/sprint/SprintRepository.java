package com.agile.sprint;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SprintRepository extends JpaRepository<Sprint, Long> {

    // Derived query: WHERE projet.id = ? ORDER BY dateDebut ASC
    List<Sprint> findByProjetIdOrderByDateDebutAsc(Long projetId);
}