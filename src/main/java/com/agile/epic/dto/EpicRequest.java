package com.agile.epic.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record EpicRequest(
        @NotBlank @Size(max = 255) String titre,
        @Size(max = 2000) String description
) {}
