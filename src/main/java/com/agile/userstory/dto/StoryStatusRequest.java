package com.agile.userstory.dto;

import com.agile.common.Statut;
import jakarta.validation.constraints.NotNull;

public record StoryStatusRequest(@NotNull Statut statut) {}