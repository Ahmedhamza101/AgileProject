package com.agile.reporting.dto;

import java.time.LocalDate;

// restant : null pour les jours à venir ; ideal : ligne droite du total à 0
public record JourBurndown(LocalDate date, Integer restant, double ideal) {}
