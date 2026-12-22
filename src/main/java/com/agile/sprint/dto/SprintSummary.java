package com.agile.sprint.dto;

import com.agile.sprint.StatutSprint;

import java.time.LocalDate;

public record SprintSummary(Long id, String nom, LocalDate dateDebut,
                            LocalDate dateFin, StatutSprint statut) {}
