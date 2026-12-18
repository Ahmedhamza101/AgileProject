package com.agile.auth;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;

// Crée et vérifie les jetons JWT (HS256). Le jeton ne contient pas de rôle : le rôle dépend du projet.
@Service
public class JwtService {

    private final String secret;
    private final Duration expiration;
    private JwtEncoder encoder;
    private JwtDecoder decoder;

    public JwtService(@Value("${jwt.secret}") String secret,
                      @Value("${jwt.expiration}") Duration expiration) {
        this.secret = secret;
        this.expiration = expiration;
    }

    // Fail fast : l'application ne démarre pas si le secret est trop court pour HS256
    @PostConstruct
    void init() {
        byte[] octets = secret.getBytes(StandardCharsets.UTF_8);
        if (octets.length < 32) {
            throw new IllegalStateException("jwt.secret doit faire au moins 256 bits (32 caractères)");
        }
        SecretKey cle = new SecretKeySpec(octets, "HmacSHA256");
        encoder = new NimbusJwtEncoder(new ImmutableSecret<>(cle));
        decoder = NimbusJwtDecoder.withSecretKey(cle).macAlgorithm(MacAlgorithm.HS256).build();
    }

    public String genererToken(Utilisateur u) {
        Instant maintenant = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .subject(u.getId().toString())
                .claim("email", u.getEmail())
                .issuedAt(maintenant)
                .expiresAt(maintenant.plus(expiration))
                .build();
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        return encoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    }

    public JwtDecoder decoder() {
        return decoder;
    }

    public Duration expiration() {
        return expiration;
    }
}
