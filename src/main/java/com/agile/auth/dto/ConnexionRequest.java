package com.agile.auth.dto;

import jakarta.validation.constraints.NotBlank;

public record ConnexionRequest(
        @NotBlank String email,
        @NotBlank String motDePasse
) {}
