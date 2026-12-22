package com.agile.reporting.dto;

import com.agile.auth.Role;
import com.agile.common.Statut;

import java.util.Map;

// Contenu selon le rôle : un seul des trois derniers champs est rempli
public record ProjetDashboard(
        Long projetId,
        String nom,
        Role role,
        Map<Statut, Long> mesTachesParStatut,      // Développeur
        ProgressionResponse sprintActif,           // Scrum Master (null s'il n'y a pas de sprint actif)
        Map<Statut, Long> userStoriesParStatut     // Product Owner
) {}
