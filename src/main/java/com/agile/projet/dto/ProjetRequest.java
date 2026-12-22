package com.agile.projet.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record ProjetRequest(
        @NotBlank @Size(max = 255) String nom,
        @Size(max = 2000) String description,
        @NotNull LocalDate dateDebut,
        LocalDate dateFin // facultative
) {}
