package com.agile.auth;

import com.agile.common.ApiException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

// Méthode commune : à utiliser dans les services pour savoir qui fait la requête
@Component
@RequiredArgsConstructor
public class SecurityUtils {

    private final UtilisateurRepository utilisateurRepository;

    public Utilisateur utilisateurCourant() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            throw ApiException.unauthorized("Authentification requise");
        }
        // Le "subject" du JWT est l'id de l'utilisateur (voir JwtService)
        Long id;
        try {
            id = Long.valueOf(auth.getName());
        } catch (NumberFormatException e) {
            throw ApiException.unauthorized("Authentification requise");
        }
        return utilisateurRepository.findById(id)
                .orElseThrow(() -> ApiException.unauthorized("Utilisateur introuvable"));
    }
}
