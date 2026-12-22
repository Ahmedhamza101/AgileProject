package com.agile.reporting.dto;

import java.util.List;

public record BurndownResponse(Long sprintId, String nom, int totalPoints, List<JourBurndown> jours) {}
