package com.agile;

import com.jayway.jsonpath.JsonPath;
import jakarta.servlet.Filter;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Base des tests d'API : vraie chaîne de sécurité, comptes et projets de test
@SpringBootTest
@ActiveProfiles("test")
public abstract class ApiTest {

    @Autowired
    protected WebApplicationContext context;

    protected MockMvc mvc;

    @BeforeEach
    void initMvc() {
        mvc = MockMvcBuilders.webAppContextSetup(context)
                .addFilters(context.getBean("springSecurityFilterChain", Filter.class))
                .build();
    }

    protected record Compte(String email, String token, long id) {}

    // Inscrit un nouvel utilisateur et le connecte
    protected Compte compte() throws Exception {
        String email = "user-" + UUID.randomUUID() + "@test.com";
        String inscrit = mvc.perform(post("/api/auth/inscription").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nomComplet":"Test","email":"%s","motDePasse":"motdepasse123"}""".formatted(email)))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        String token = JsonPath.read(mvc.perform(post("/api/auth/connexion").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"%s","motDePasse":"motdepasse123"}""".formatted(email)))
                .andReturn().getResponse().getContentAsString(), "$.token");
        return new Compte(email, token, idDe(inscrit));
    }

    // Requête authentifiée, avec un corps JSON facultatif
    protected ResultActions appel(Compte c, MockHttpServletRequestBuilder req, String json) throws Exception {
        req.header("Authorization", "Bearer " + c.token());
        if (json != null) req.contentType(MediaType.APPLICATION_JSON).content(json);
        return mvc.perform(req);
    }

    protected long creerProjet(Compte po) throws Exception {
        return idDe(appel(po, post("/api/projets"), """
                {"nom":"Projet test","dateDebut":"2026-01-01","dateFin":"2026-06-30"}""")
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString());
    }

    protected void ajouter(Compte po, long projetId, Compte membre, String role) throws Exception {
        appel(po, post("/api/projets/" + projetId + "/membres"), """
                {"email":"%s","role":"%s"}""".formatted(membre.email(), role))
                .andExpect(status().isCreated());
    }

    protected static long idDe(String json) {
        return ((Number) JsonPath.read(json, "$.id")).longValue();
    }
}
