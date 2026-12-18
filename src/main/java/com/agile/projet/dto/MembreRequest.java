package com.agile.projet.dto;

import com.agile.auth.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

// Ajout d'un membre par son email, comme Scrum Master ou Développeur
public record MembreRequest(@NotBlank @Email String email, @NotNull Role role) {}
