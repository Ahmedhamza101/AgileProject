package com.agile.task.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record TaskCreateRequest(
        @NotBlank @Size(max = 255) String titre,
        @Size(max = 2000) String description,
        @Min(1) Integer estimationHeures
) {}