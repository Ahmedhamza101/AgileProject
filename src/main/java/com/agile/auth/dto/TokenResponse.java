package com.agile.auth.dto;

// expireDans : durée de validité du jeton, en secondes
public record TokenResponse(String token, String type, long expireDans) {}
