package com.agile.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record InscriptionRequest(
        @NotBlank @Size(max = 100) String nomComplet,
        @NotBlank @Email @Size(max = 255) String email,
        // BCrypt ne prend en compte que les 72 premiers octets
        @NotBlank @Size(min = 8, max = 72) String motDePasse
) {}
