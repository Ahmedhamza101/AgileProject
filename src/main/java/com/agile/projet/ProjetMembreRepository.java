package com.agile.projet;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProjetMembreRepository extends JpaRepository<ProjetMembre, Long> {

    // Projets d'un utilisateur avec son rôle ; le projet est chargé dans la même requête
    @EntityGraph(attributePaths = "projet")
    Page<ProjetMembre> findByUtilisateurId(Long utilisateurId, Pageable pageable);
}
