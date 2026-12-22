package com.agile.reporting.dto;

import java.util.List;

// velociteMoyenne : moyenne des points terminés par sprint clôturé
public record HistoriqueResponse(Long projetId, double velociteMoyenne, List<SprintHistorique> sprints) {}
