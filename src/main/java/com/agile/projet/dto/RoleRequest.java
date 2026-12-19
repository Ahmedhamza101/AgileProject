package com.agile.projet.dto;

import com.agile.auth.Role;
import jakarta.validation.constraints.NotNull;

public record RoleRequest(@NotNull Role role) {}
