package com.agile.projet;

import com.agile.auth.Role;
import com.agile.projet.dto.MembreResponse;
import com.agile.projet.dto.ProjetResponse;
import com.agile.projet.dto.ProjetSummary;
import org.mapstruct.Mapper;
import com.agile.projet.dto.ProjetRequest;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper
public interface ProjetMapper {

    @Mapping(source = "p.id", target = "id")
    @Mapping(source = "p.backlog.id", target = "backlogId")
    @Mapping(source = "p.membres", target = "membres")
    ProjetResponse toResponse(Projet p, Role monRole);

    @Mapping(source = "projet.id", target = "id")
    @Mapping(source = "projet.nom", target = "nom")
    @Mapping(source = "projet.dateDebut", target = "dateDebut")
    @Mapping(source = "projet.dateFin", target = "dateFin")
    @Mapping(source = "role", target = "monRole")
    ProjetSummary toSummary(ProjetMembre m);

    // Mise à jour d'une entité existante (création et modification) ; les relations ne sont jamais touchées
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "backlog", ignore = true)
    @Mapping(target = "sprints", ignore = true)
    @Mapping(target = "membres", ignore = true)
    void mettreAJour(ProjetRequest req, @MappingTarget Projet projet);

    @Mapping(source = "utilisateur.id", target = "utilisateurId")
    @Mapping(source = "utilisateur.nomComplet", target = "nomComplet")
    @Mapping(source = "utilisateur.email", target = "email")
    MembreResponse toMembre(ProjetMembre m);
}
