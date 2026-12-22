package com.agile.auth;

import com.agile.auth.dto.ConnexionRequest;
import com.agile.auth.dto.InscriptionRequest;
import com.agile.auth.dto.TokenResponse;
import com.agile.auth.dto.UtilisateurResponse;
import com.agile.common.ApiException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
@Transactional
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UtilisateurRepository utilisateurRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final UtilisateurMapper mapper;

    public UtilisateurResponse inscrire(InscriptionRequest req) {
        String email = normaliser(req.email());
        if (utilisateurRepository.existsByEmail(email)) {
            throw ApiException.conflict("Cet email est déjà utilisé");
        }
        Utilisateur u = new Utilisateur();
        u.setNomComplet(req.nomComplet().trim());
        u.setEmail(email);
        u.setMotDePasseHash(passwordEncoder.encode(req.motDePasse()));
        return mapper.toResponse(utilisateurRepository.save(u));
    }

    @Transactional(readOnly = true)
    public TokenResponse connecter(ConnexionRequest req) {
        // Même message pour un email inconnu et un mauvais mot de passe
        Utilisateur u = utilisateurRepository.findByEmail(normaliser(req.email()))
                .filter(x -> passwordEncoder.matches(req.motDePasse(), x.getMotDePasseHash()))
                .orElseThrow(() -> ApiException.unauthorized("Email ou mot de passe incorrect"));
        return new TokenResponse(jwtService.genererToken(u), "Bearer", jwtService.expiration().toSeconds());
    }

    private String normaliser(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
