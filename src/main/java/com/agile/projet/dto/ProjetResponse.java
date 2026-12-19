package com.agile.projet.dto;

import com.agile.auth.Role;

import java.time.LocalDate;
import java.util.List;

public record ProjetResponse(
        Long id,
        String nom,
        String description,
        LocalDate dateDebut,
        LocalDate dateFin,
        Long backlogId,
        Role monRole,
        List<MembreResponse> membres
) {}
