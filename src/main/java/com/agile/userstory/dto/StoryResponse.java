package com.agile.userstory.dto;

import com.agile.common.Statut;
import com.agile.task.dto.TaskResponse;
import com.agile.userstory.MoSCoW;

import java.time.LocalDateTime;
import java.util.List;

public record StoryResponse(
        Long id,
        String titre,
        String description,
        List<String> criteresAcceptation,
        Statut statut,
        Integer storyPoints,
        Integer valeurMetier,
        Integer urgence,
        Integer reductionRisque,
        MoSCoW moscow,
        Double scorePriorite,
        LocalDateTime termineeLe,
        Long backlogId,
        Long epicId,
        String epicTitre,
        Long sprintId,
        List<TaskResponse> tasks
) {}