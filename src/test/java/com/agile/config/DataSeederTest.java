package com.agile.config;

import com.agile.ApiTest;
import com.agile.auth.UtilisateurRepository;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Profil dev pour activer le seeder, sur une base H2 vide propre à ce test
@ActiveProfiles({"dev", "test"})
@TestPropertySource(properties = "spring.datasource.url=jdbc:h2:mem:seeder;MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;DEFAULT_NULL_ORDERING=HIGH")
class DataSeederTest extends ApiTest {

    @Autowired
    private DataSeeder seeder;

    @Autowired
    private UtilisateurRepository utilisateurRepository;

    private Compte connecter(String email) throws Exception {
        String body = mvc.perform(post("/api/auth/connexion").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"%s","motDePasse":"%s"}""".formatted(email, DataSeeder.MOT_DE_PASSE)))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        return new Compte(email, JsonPath.read(body, "$.token"), 0);
    }

    @Test
    void lesComptesDeDemoPeuventSeConnecterEtVoirLeProjet() throws Exception {
        Compte sm = connecter("sm@demo.agile");
        appel(sm, get("/api/me/dashboard"), null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nom").value("Boutique en ligne"))
                .andExpect(jsonPath("$[0].role").value("SCRUM_MASTER"))
                .andExpect(jsonPath("$[0].sprintActif.nom").value("Sprint 2"));

        Compte dev = connecter("dev@demo.agile");
        appel(dev, get("/api/me/dashboard"), null)
                .andExpect(jsonPath("$[0].mesTachesParStatut.DONE").value(1))
                .andExpect(jsonPath("$[0].mesTachesParStatut.IN_PROGRESS").value(1));
    }

    @Test
    void sansEffetSiLaBaseEstDejaRemplie() {
        long avant = utilisateurRepository.count();
        seeder.seed();
        assertThat(utilisateurRepository.count()).isEqualTo(avant);
    }
}
