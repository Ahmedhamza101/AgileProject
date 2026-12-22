package com.agile.projet;

import com.agile.projet.dto.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface ProjetService {

    ProjetResponse creer(ProjetRequest req);

    Page<ProjetSummary> lister(Pageable pageable);

    ProjetResponse consulter(Long id);

    ProjetResponse modifier(Long id, ProjetRequest req);

    void supprimer(Long id);

    List<MembreResponse> listerMembres(Long id);

    ProjetResponse ajouterMembre(Long id, MembreRequest req);

    ProjetResponse changerRole(Long id, Long utilisateurId, RoleRequest req);

    void retirerMembre(Long id, Long utilisateurId);
}
