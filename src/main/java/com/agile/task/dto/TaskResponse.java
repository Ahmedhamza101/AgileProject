package com.agile.task.dto;

import com.agile.common.Statut;

public record TaskResponse(
        Long id,
        String titre,
        String description,
        Integer estimationHeures,
        Statut statut,
        Long userStoryId,
        String userStoryTitre,
        Long assigneId,
        String assigneNom
) {}