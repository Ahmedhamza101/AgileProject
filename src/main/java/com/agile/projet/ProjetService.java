package com.agile.projet;

import com.agile.auth.Role;
import com.agile.auth.SecurityUtils;
import com.agile.auth.Utilisateur;
import com.agile.auth.UtilisateurRepository;
import com.agile.common.ApiException;
import com.agile.projet.dto.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
@Transactional
@RequiredArgsConstructor
public class ProjetService {

    private final ProjetRepository projetRepository;
    private final ProjetMembreRepository membreRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final ProjetAccessService access;
    private final SecurityUtils securityUtils;
    private final ProjetMapper mapper;

    // Tout utilisateur connecté peut créer un projet ; il en devient le Product Owner
    public ProjetResponse creer(ProjetRequest req) {
        verifierDates(req);
        Projet projet = new Projet();
        remplir(projet, req);

        ProductBacklog backlog = new ProductBacklog();
        backlog.setNom("Backlog " + projet.getNom());
        backlog.setProjet(projet);
        projet.setBacklog(backlog);

        projet.ajouterMembre(securityUtils.utilisateurCourant(), Role.PRODUCT_OWNER);
        return mapper.toResponse(projetRepository.save(projet), Role.PRODUCT_OWNER);
    }

    @Transactional(readOnly = true)
    public Page<ProjetSummary> lister(Pageable pageable) {
        return membreRepository.findByUtilisateurId(securityUtils.utilisateurCourant().getId(), pageable)
                .map(mapper::toSummary);
    }

    @Transactional(readOnly = true)
    public ProjetResponse consulter(Long id) {
        return reponse(access.verifierMembre(id));
    }

    public ProjetResponse modifier(Long id, ProjetRequest req) {
        Projet projet = access.verifierRole(id, Role.PRODUCT_OWNER);
        verifierDates(req);
        remplir(projet, req);
        return reponse(projet);
    }

    // Supprime aussi le backlog, les epics, les user stories, les sprints et les tâches (cascade)
    public void supprimer(Long id) {
        projetRepository.delete(access.verifierRole(id, Role.PRODUCT_OWNER));
    }

    // ----- membres -----

    @Transactional(readOnly = true)
    public List<MembreResponse> listerMembres(Long id) {
        return access.verifierMembre(id).getMembres().stream().map(mapper::toMembre).toList();
    }

    public ProjetResponse ajouterMembre(Long id, MembreRequest req) {
        Projet projet = access.verifierRole(id, Role.PRODUCT_OWNER);
        String email = req.email().trim().toLowerCase(Locale.ROOT);
        Utilisateur u = utilisateurRepository.findByEmail(email)
                .orElseThrow(() -> ApiException.notFound("Aucun utilisateur avec l'email " + email));
        projet.ajouterMembre(u, req.role()); // un second Product Owner → 409
        return reponse(projet);
    }

    public ProjetResponse changerRole(Long id, Long utilisateurId, RoleRequest req) {
        Projet projet = access.verifierRole(id, Role.PRODUCT_OWNER);
        Utilisateur u = membre(projet, utilisateurId);
        projet.ajouterMembre(u, req.role()); // le Product Owner ne peut pas changer de rôle → 409
        return reponse(projet);
    }

    public void retirerMembre(Long id, Long utilisateurId) {
        Projet projet = access.verifierRole(id, Role.PRODUCT_OWNER);
        projet.retirerMembre(membre(projet, utilisateurId)); // le Product Owner ne peut pas être retiré → 409
    }

    // ----- helpers -----

    private Utilisateur membre(Projet projet, Long utilisateurId) {
        return projet.getMembres().stream()
                .map(ProjetMembre::getUtilisateur)
                .filter(u -> u.getId().equals(utilisateurId))
                .findFirst()
                .orElseThrow(() -> ApiException.notFound("Cet utilisateur n'est pas membre du projet"));
    }

    private ProjetResponse reponse(Projet projet) {
        Role monRole = projet.roleDe(securityUtils.utilisateurCourant()).orElse(null);
        return mapper.toResponse(projet, monRole);
    }

    private void remplir(Projet projet, ProjetRequest req) {
        projet.setNom(req.nom().trim());
        projet.setDescription(req.description());
        projet.setDateDebut(req.dateDebut());
        projet.setDateFin(req.dateFin());
    }

    private void verifierDates(ProjetRequest req) {
        if (req.dateFin() != null && req.dateFin().isBefore(req.dateDebut())) {
            throw ApiException.badRequest("La date de fin doit être après la date de début");
        }
    }
}
