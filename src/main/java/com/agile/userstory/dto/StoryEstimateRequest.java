package com.agile.userstory.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record StoryEstimateRequest(@NotNull @Min(1) Integer storyPoints) {}