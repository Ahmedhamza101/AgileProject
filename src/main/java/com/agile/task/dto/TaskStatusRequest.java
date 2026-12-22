package com.agile.task.dto;

import com.agile.common.Statut;
import jakarta.validation.constraints.NotNull;

public record TaskStatusRequest(@NotNull Statut statut) {}