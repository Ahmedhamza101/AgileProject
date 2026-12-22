package com.agile.epic;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EpicRepository extends JpaRepository<Epic, Long> {

    // Epics du backlog d'un projet, dans l'ordre de création
    List<Epic> findByBacklogProjetIdOrderByIdAsc(Long projetId);
}
