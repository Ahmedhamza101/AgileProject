package com.agile.auth;

import com.jayway.jsonpath.JsonPath;
import jakarta.servlet.Filter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Inscription, connexion et accès protégé, avec la vraie chaîne de sécurité
@SpringBootTest
@ActiveProfiles("test")
class AuthIntegrationTest {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private UtilisateurRepository utilisateurRepository;

    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(context)
                .addFilters(context.getBean("springSecurityFilterChain", Filter.class))
                .build();
    }

    private String emailUnique() {
        return "user-" + UUID.randomUUID() + "@test.com";
    }

    private ResultActions inscrire(String email, String motDePasse) throws Exception {
        return mvc.perform(post("/api/auth/inscription").contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"nomComplet":"Ahmed Test","email":"%s","motDePasse":"%s"}""".formatted(email, motDePasse)));
    }

    private ResultActions connecter(String email, String motDePasse) throws Exception {
        return mvc.perform(post("/api/auth/connexion").contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"email":"%s","motDePasse":"%s"}""".formatted(email, motDePasse)));
    }

    @Test
    void inscriptionDonne201SansMotDePasseEtLeStockeHache() throws Exception {
        String email = emailUnique();
        inscrire(email, "motdepasse123")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value(email))
                .andExpect(jsonPath("$.motDePasse").doesNotExist())
                .andExpect(jsonPath("$.motDePasseHash").doesNotExist());

        String hash = utilisateurRepository.findByEmail(email).orElseThrow().getMotDePasseHash();
        assertTrue(hash.startsWith("$2"), "le mot de passe doit être haché avec BCrypt");
    }

    @Test
    void emailDejaUtiliseDonne409() throws Exception {
        String email = emailUnique();
        inscrire(email, "motdepasse123").andExpect(status().isCreated());
        // Même email avec des majuscules : c'est le même compte
        inscrire(email.toUpperCase(), "autremotdepasse").andExpect(status().isConflict());
    }

    @Test
    void emailInvalideDonne400AvecErreurParChamp() throws Exception {
        inscrire("pas-un-email", "motdepasse123")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.email").exists());
    }

    @Test
    void connexionDonneUnJetonQuiOuvreMe() throws Exception {
        String email = emailUnique();
        inscrire(email, "motdepasse123").andExpect(status().isCreated());

        String body = connecter(email, "motdepasse123")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.type").value("Bearer"))
                .andExpect(jsonPath("$.expireDans").value(86400))
                .andReturn().getResponse().getContentAsString();
        String token = JsonPath.read(body, "$.token");

        mvc.perform(get("/api/me").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(email))
                .andExpect(jsonPath("$.motDePasseHash").doesNotExist());
    }

    @Test
    void mauvaisMotDePasseEtEmailInconnuDonnent401AvecLeMemeMessage() throws Exception {
        String email = emailUnique();
        inscrire(email, "motdepasse123").andExpect(status().isCreated());

        connecter(email, "mauvais-mot-de-passe")
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Email ou mot de passe incorrect"));
        connecter(emailUnique(), "motdepasse123")
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Email ou mot de passe incorrect"));
    }

    @Test
    void sansJetonOuAvecJetonInvalideDonne401() throws Exception {
        mvc.perform(get("/api/me")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/me").header("Authorization", "Bearer faux.jeton.jwt"))
                .andExpect(status().isUnauthorized());
        // Les autres endpoints sont aussi protégés
        mvc.perform(get("/api/user-stories/1")).andExpect(status().isUnauthorized());
    }
}
