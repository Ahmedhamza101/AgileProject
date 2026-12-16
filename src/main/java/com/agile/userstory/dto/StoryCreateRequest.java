package com.agile.userstory.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.List;

public record StoryCreateRequest(
        @NotBlank @Size(max = 255) String titre,
        @Size(max = 2000) String description,
        List<@NotBlank @Size(max = 1000) String> criteresAcceptation,
        Long epicId // optional
) {}