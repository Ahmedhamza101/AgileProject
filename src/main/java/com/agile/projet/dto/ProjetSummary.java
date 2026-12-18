package com.agile.projet.dto;

import com.agile.auth.Role;

import java.time.LocalDate;

// Une ligne de "mes projets"
public record ProjetSummary(Long id, String nom, LocalDate dateDebut, LocalDate dateFin, Role monRole) {}
