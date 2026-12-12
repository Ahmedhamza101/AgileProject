package com.agile.common;

import java.time.Instant;
import java.util.Map;

// Format des erreurs renvoyées par l'API
public record ErrorResponse(
        Instant timestamp,
        int status,
        String error,
        String message,
        String path,
        Map<String, String> fieldErrors) {
}
