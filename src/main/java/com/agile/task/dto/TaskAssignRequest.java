package com.agile.task.dto;

import jakarta.validation.constraints.NotNull;

public record TaskAssignRequest(@NotNull Long utilisateurId) {}