package com.agile.sprint.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record SprintCreateRequest(
        @NotBlank @Size(max = 255) String nom,
        @Size(max = 2000) String objectif,
        @NotNull LocalDate dateDebut,
        @NotNull LocalDate dateFin
) {}