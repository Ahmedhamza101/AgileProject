package com.agile.auth.dto;

// Jamais de mot de passe dans une réponse
public record UtilisateurResponse(Long id, String nomComplet, String email) {}
