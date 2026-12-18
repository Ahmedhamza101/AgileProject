package com.agile.projet.dto;

import com.agile.auth.Role;

import java.time.LocalDate;

public record MembreResponse(Long utilisateurId, String nomComplet, String email, Role role, LocalDate ajouteLe) {}
