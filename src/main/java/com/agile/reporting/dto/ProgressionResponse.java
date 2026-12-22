package com.agile.reporting.dto;

import com.agile.common.Statut;
import com.agile.sprint.StatutSprint;

import java.util.Map;

public record ProgressionResponse(
        Long sprintId,
        String nom,
        StatutSprint statut,
        int totalPoints,
        int pointsTermines,
        double pourcentage,
        int nombreUserStories,
        int userStoriesTerminees,
        Map<Statut, Long> tachesParStatut
) {}
