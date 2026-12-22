package com.agile.reporting.dto;

import com.agile.sprint.StatutSprint;

import java.time.LocalDate;

public record SprintHistorique(
        Long id,
        String nom,
        StatutSprint statut,
        LocalDate dateDebut,
        LocalDate dateFin,
        int pointsEngages,
        int pointsTermines
) {}
