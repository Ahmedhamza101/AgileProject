package com.agile.auth;

import com.agile.auth.dto.ConnexionRequest;
import com.agile.auth.dto.InscriptionRequest;
import com.agile.auth.dto.TokenResponse;
import com.agile.auth.dto.UtilisateurResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final SecurityUtils securityUtils;
    private final UtilisateurMapper mapper;

    @PostMapping("/auth/inscription")
    @ResponseStatus(HttpStatus.CREATED)
    public UtilisateurResponse inscrire(@Valid @RequestBody InscriptionRequest req) {
        return authService.inscrire(req);
    }

    @PostMapping("/auth/connexion")
    public TokenResponse connecter(@Valid @RequestBody ConnexionRequest req) {
        return authService.connecter(req);
    }

    @GetMapping("/me")
    public UtilisateurResponse moi() {
        return mapper.toResponse(securityUtils.utilisateurCourant());
    }
}
