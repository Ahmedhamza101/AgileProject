package com.agile.priorisation.dto;

import com.agile.userstory.MoSCoW;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

// Facteurs de valeur d'une user story, chacun de 1 à 10 (facultatifs)
public record FacteursRequest(
        @Min(1) @Max(10) Integer valeurMetier,
        @Min(1) @Max(10) Integer urgence,
        @Min(1) @Max(10) Integer reductionRisque,
        MoSCoW moscow
) {}
