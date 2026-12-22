package com.agile.projet;

import com.agile.auth.Role;
import com.agile.auth.SecurityUtils;
import com.agile.auth.Utilisateur;
import com.agile.common.ApiException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;

// Méthodes communes de contrôle d'accès : à appeler au début de chaque méthode de service
@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class ProjetAccessService {

    private final ProjetRepository projetRepository;
    private final SecurityUtils securityUtils;

    // Lecture : tout membre du projet, quel que soit son rôle (sinon 403)
    public Projet verifierMembre(Long projetId) {
        return verifierRole(projetId);
    }

    // Écriture : l'utilisateur connecté doit avoir l'un de ces rôles dans le projet (sinon 403).
    // Sans rôle donné, il suffit d'être membre.
    public Projet verifierRole(Long projetId, Role... roles) {
        Projet projet = projetRepository.findById(projetId)
                .orElseThrow(() -> ApiException.notFound("Projet introuvable : " + projetId));
        Utilisateur moi = securityUtils.utilisateurCourant();
        Role monRole = projet.roleDe(moi)
                .orElseThrow(() -> ApiException.forbidden("Vous n'êtes pas membre de ce projet"));
        if (roles.length > 0 && !Arrays.asList(roles).contains(monRole)) {
            throw ApiException.forbidden("Votre rôle dans ce projet ne permet pas cette action");
        }
        return projet;
    }
}
