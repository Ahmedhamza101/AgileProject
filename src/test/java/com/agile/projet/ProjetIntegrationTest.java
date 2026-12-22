package com.agile.projet;

import com.agile.ApiTest;
import com.agile.sprint.Sprint;
import com.agile.userstory.UserStory;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.LocalDate;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Projets, membres et contrôle d'accès par rôle, avec la vraie chaîne de sécurité
class ProjetIntegrationTest extends ApiTest {

    @Autowired
    private EntityManager em;

    @Autowired
    private TransactionTemplate tx;

    // ----- création et consultation -----

    @Test
    void creerUnProjetCreeSonBacklogEtFaitDuCreateurLeProductOwner() throws Exception {
        Compte po = compte();
        appel(po, post("/api/projets"), """
                {"nom":"Mon projet","dateDebut":"2026-01-01"}""")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.backlogId").isNumber())
                .andExpect(jsonPath("$.monRole").value("PRODUCT_OWNER"))
                .andExpect(jsonPath("$.membres.length()").value(1))
                .andExpect(jsonPath("$.membres[0].email").value(po.email()));
    }

    @Test
    void dateDeFinAvantLaDateDeDebutDonne400() throws Exception {
        appel(compte(), post("/api/projets"), """
                {"nom":"Mauvaises dates","dateDebut":"2026-06-01","dateFin":"2026-01-01"}""")
                .andExpect(status().isBadRequest());
    }

    @Test
    void unNonMembreRecoit403EtUnProjetInexistant404() throws Exception {
        long projetId = creerProjet(compte());
        Compte autre = compte();
        appel(autre, get("/api/projets/" + projetId), null).andExpect(status().isForbidden());
        appel(autre, get("/api/projets/999999"), null).andExpect(status().isNotFound());
    }

    @Test
    void laListeNeContientQueMesProjetsAvecMonRole() throws Exception {
        Compte po = compte();
        Compte dev = compte();
        long monProjet = creerProjet(po);
        long projetDev = creerProjet(dev);
        ajouter(dev, projetDev, po, "DEVELOPER");
        creerProjet(compte()); // projet d'un inconnu : ne doit pas apparaître

        appel(po, get("/api/projets"), null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.content[?(@.id == %d)].monRole".formatted(monProjet)).value("PRODUCT_OWNER"))
                .andExpect(jsonPath("$.content[?(@.id == %d)].monRole".formatted(projetDev)).value("DEVELOPER"));
    }

    // ----- modification et suppression : Product Owner seulement -----

    @Test
    void seulLeProductOwnerPeutModifier() throws Exception {
        Compte po = compte();
        Compte dev = compte();
        long projetId = creerProjet(po);
        ajouter(po, projetId, dev, "DEVELOPER");
        String json = """
                {"nom":"Nouveau nom","dateDebut":"2026-01-01"}""";

        appel(dev, put("/api/projets/" + projetId), json).andExpect(status().isForbidden());
        appel(po, put("/api/projets/" + projetId), json)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nom").value("Nouveau nom"));
    }

    @Test
    void supprimerUnProjetSupprimeTousSonContenu() throws Exception {
        Compte po = compte();
        long projetId = creerProjet(po);
        String us = appel(po, post("/api/projets/" + projetId + "/user-stories"), """
                {"titre":"Une story"}""").andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        long usId = idDe(us);
        // Un sprint qui contient la story (pas encore d'endpoint pour les sprints)
        tx.executeWithoutResult(s -> {
            Sprint sprint = new Sprint();
            sprint.setNom("Sprint 1");
            sprint.setDateDebut(LocalDate.of(2026, 1, 1));
            sprint.setDateFin(LocalDate.of(2026, 1, 14));
            sprint.setProjet(em.find(Projet.class, projetId));
            em.persist(sprint);
            em.find(UserStory.class, usId).setSprint(sprint);
        });

        appel(compte(), delete("/api/projets/" + projetId), null).andExpect(status().isForbidden());
        appel(po, delete("/api/projets/" + projetId), null).andExpect(status().isNoContent());

        appel(po, get("/api/projets/" + projetId), null).andExpect(status().isNotFound());
        assertNull(tx.execute(s -> em.find(UserStory.class, usId)));
    }

    // ----- membres -----

    @Test
    void gererLesMembres() throws Exception {
        Compte po = compte();
        Compte dev = compte();
        long projetId = creerProjet(po);

        ajouter(po, projetId, dev, "DEVELOPER");
        appel(dev, get("/api/projets/" + projetId), null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.monRole").value("DEVELOPER"));

        // Changer son rôle
        appel(po, put("/api/projets/" + projetId + "/membres/" + dev.id()), """
                {"role":"SCRUM_MASTER"}""")
                .andExpect(status().isOk());
        appel(dev, get("/api/projets/" + projetId + "/membres"), null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.utilisateurId == %d)].role".formatted(dev.id())).value("SCRUM_MASTER"));

        // Un membre retiré n'a plus accès
        appel(po, delete("/api/projets/" + projetId + "/membres/" + dev.id()), null).andExpect(status().isNoContent());
        appel(dev, get("/api/projets/" + projetId), null).andExpect(status().isForbidden());
    }

    @Test
    void reglesDesMembres() throws Exception {
        Compte po = compte();
        Compte dev = compte();
        long projetId = creerProjet(po);
        ajouter(po, projetId, dev, "DEVELOPER");

        // Seul le Product Owner gère les membres
        appel(dev, post("/api/projets/" + projetId + "/membres"), """
                {"email":"%s","role":"DEVELOPER"}""".formatted(compte().email()))
                .andExpect(status().isForbidden());
        // Un second Product Owner → 409
        appel(po, post("/api/projets/" + projetId + "/membres"), """
                {"email":"%s","role":"PRODUCT_OWNER"}""".formatted(compte().email()))
                .andExpect(status().isConflict());
        // Le Product Owner ne peut pas être retiré → 409
        appel(po, delete("/api/projets/" + projetId + "/membres/" + po.id()), null)
                .andExpect(status().isConflict());
        // Email inconnu → 404
        appel(po, post("/api/projets/" + projetId + "/membres"), """
                {"email":"inconnu-%s@test.com","role":"DEVELOPER"}""".formatted(UUID.randomUUID()))
                .andExpect(status().isNotFound());
    }
}
