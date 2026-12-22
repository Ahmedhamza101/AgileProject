package com.agile.sprint.dto;

import com.agile.sprint.StatutSprint;
import com.agile.userstory.dto.StorySummary;

import java.time.LocalDate;
import java.util.List;

public record SprintResponse(
        Long id, String nom, String objectif,
        LocalDate dateDebut, LocalDate dateFin,
        StatutSprint statut, Long projetId,
        List<StorySummary> userStories
) {}
