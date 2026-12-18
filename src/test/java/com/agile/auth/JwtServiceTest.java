package com.agile.auth;

import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtException;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class JwtServiceTest {

    private static final String SECRET = "un-secret-de-test-assez-long-pour-hs256!";

    private Utilisateur utilisateur(long id) {
        Utilisateur u = new Utilisateur();
        u.setId(id);
        u.setEmail("a@test.com");
        return u;
    }

    @Test
    void secretTropCourtEmpecheLeDemarrage() {
        JwtService service = new JwtService("trop-court", Duration.ofHours(24));
        assertThrows(IllegalStateException.class, service::init);
    }

    @Test
    void leJetonContientLIdDeLUtilisateur() {
        JwtService service = new JwtService(SECRET, Duration.ofHours(24));
        service.init();

        Jwt jwt = service.decoder().decode(service.genererToken(utilisateur(42)));

        assertEquals("42", jwt.getSubject());
        assertEquals("a@test.com", jwt.getClaimAsString("email"));
    }

    @Test
    void jetonSigneAvecUnAutreSecretEstRefuse() {
        JwtService autre = new JwtService("un-autre-secret-tout-aussi-long-pour-hs256", Duration.ofHours(1));
        autre.init();
        JwtService service = new JwtService(SECRET, Duration.ofHours(1));
        service.init();

        assertThrows(JwtException.class, () -> service.decoder().decode(autre.genererToken(utilisateur(1))));
    }
}
