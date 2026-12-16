package com.agile.userstory.dto;

import com.agile.common.Statut;

public record StorySummary(
        Long id,
        String titre,
        Statut statut,
        Integer storyPoints,
        Double scorePriorite,
        String epicTitre,
        Long sprintId
) {}