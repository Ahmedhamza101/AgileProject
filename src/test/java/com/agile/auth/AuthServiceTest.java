package com.agile.auth;

import com.agile.auth.dto.ConnexionRequest;
import com.agile.auth.dto.InscriptionRequest;
import com.agile.auth.dto.TokenResponse;
import com.agile.auth.dto.UtilisateurResponse;
import com.agile.common.ApiException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.Duration;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

// Test unitaire du service : les dépendances sont simulées avec Mockito, sans Spring ni base
@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UtilisateurRepository repository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private JwtService jwtService;
    @Mock
    private UtilisateurMapper mapper;

    @InjectMocks
    private AuthServiceImpl service;

    @Test
    void inscrireHacheLeMotDePasseEtNormaliseLEmail() {
        when(repository.existsByEmail("alice@test.ma")).thenReturn(false);
        when(passwordEncoder.encode("motdepasse1")).thenReturn("HASH");
        when(repository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(mapper.toResponse(any())).thenReturn(new UtilisateurResponse(1L, "Alice", "alice@test.ma"));

        service.inscrire(new InscriptionRequest(" Alice ", " Alice@Test.MA ", "motdepasse1"));

        ArgumentCaptor<Utilisateur> enregistre = ArgumentCaptor.forClass(Utilisateur.class);
        verify(repository).save(enregistre.capture());
        assertThat(enregistre.getValue().getEmail()).isEqualTo("alice@test.ma");
        assertThat(enregistre.getValue().getNomComplet()).isEqualTo("Alice");
        assertThat(enregistre.getValue().getMotDePasseHash()).isEqualTo("HASH");
    }

    @Test
    void inscrireRefuseUnEmailDejaUtilise() {
        when(repository.existsByEmail("alice@test.ma")).thenReturn(true);

        assertThatThrownBy(() -> service.inscrire(new InscriptionRequest("Alice", "alice@test.ma", "motdepasse1")))
                .isInstanceOfSatisfying(ApiException.class, e -> assertThat(e.getStatus()).isEqualTo(HttpStatus.CONFLICT));
        verify(repository, never()).save(any());
    }

    @Test
    void connecterRenvoieUnJeton() {
        Utilisateur u = new Utilisateur();
        u.setMotDePasseHash("HASH");
        when(repository.findByEmail("alice@test.ma")).thenReturn(Optional.of(u));
        when(passwordEncoder.matches("motdepasse1", "HASH")).thenReturn(true);
        when(jwtService.genererToken(u)).thenReturn("JETON");
        when(jwtService.expiration()).thenReturn(Duration.ofHours(24));

        TokenResponse jeton = service.connecter(new ConnexionRequest("alice@test.ma", "motdepasse1"));

        assertThat(jeton.token()).isEqualTo("JETON");
        assertThat(jeton.expireDans()).isEqualTo(86400);
    }

    @Test
    void connecterRefuseUnMauvaisMotDePasse() {
        Utilisateur u = new Utilisateur();
        u.setMotDePasseHash("HASH");
        when(repository.findByEmail("alice@test.ma")).thenReturn(Optional.of(u));
        when(passwordEncoder.matches("faux", "HASH")).thenReturn(false);

        assertThatThrownBy(() -> service.connecter(new ConnexionRequest("alice@test.ma", "faux")))
                .isInstanceOfSatisfying(ApiException.class, e -> assertThat(e.getStatus()).isEqualTo(HttpStatus.UNAUTHORIZED));
        verifyNoInteractions(jwtService);
    }
}
