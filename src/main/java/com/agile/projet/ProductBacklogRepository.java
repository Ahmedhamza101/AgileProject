package com.agile.projet;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ProductBacklogRepository extends JpaRepository<ProductBacklog, Long> {

    // Spring builds the query from the name: projet.id = ?
    Optional<ProductBacklog> findByProjetId(Long projetId);
}