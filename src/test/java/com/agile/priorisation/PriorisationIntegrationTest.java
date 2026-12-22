package com.agile.priorisation;

import com.agile.ApiTest;
import org.junit.jupiter.api.Test;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Saisie des facteurs et calcul de la priorité du backlog
class PriorisationIntegrationTest extends ApiTest {

    private long story(Compte po, Compte dev, long projetId, String titre, int points, String facteurs) throws Exception {
        long id = idDe(appel(po, post("/api/projets/" + projetId + "/user-stories"), """
                {"titre":"%s"}""".formatted(titre)).andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString());
        // C'est l'équipe qui estime, pas le Product Owner
        appel(dev, patch("/api/user-stories/" + id + "/estimation"), """
                {"storyPoints":%d}""".formatted(points)).andExpect(status().isOk());
        appel(po, patch("/api/user-stories/" + id + "/facteurs"), facteurs).andExpect(status().isOk());
        return id;
    }

    @Test
    void wsjfTrieLeBacklogEtEnregistreLeScore() throws Exception {
        Compte po = compte();
        Compte dev = compte();
        long projetId = creerProjet(po);
        ajouter(po, projetId, dev, "DEVELOPER");
        // WSJF : (2+2+2)/8 = 0.75 ; (8+5+2)/5 = 3 ; (5+5+5)/3 = 5
        long faible = story(po, dev, projetId, "Faible", 8, """
                {"valeurMetier":2,"urgence":2,"reductionRisque":2}""");
        long moyenne = story(po, dev, projetId, "Moyenne", 5, """
                {"valeurMetier":8,"urgence":5,"reductionRisque":2}""");
        long forte = story(po, dev, projetId, "Forte", 3, """
                {"valeurMetier":5,"urgence":5,"reductionRisque":5}""");

        appel(po, post("/api/projets/" + projetId + "/backlog/prioriser?technique=WSJF"), null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(forte))
                .andExpect(jsonPath("$[0].scorePriorite").value(5.0))
                .andExpect(jsonPath("$[1].id").value(moyenne))
                .andExpect(jsonPath("$[2].id").value(faible));

        // Le score est enregistré : la liste du backlog est triée par priorité par défaut
        appel(po, get("/api/projets/" + projetId + "/user-stories"), null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(forte))
                .andExpect(jsonPath("$.content[2].id").value(faible));
    }

    @Test
    void moscowPasseAvantLaValeur() throws Exception {
        Compte po = compte();
        Compte dev = compte();
        long projetId = creerProjet(po);
        ajouter(po, projetId, dev, "DEVELOPER");
        long could = story(po, dev, projetId, "Could", 3, """
                {"valeurMetier":10,"moscow":"COULD_HAVE"}""");
        long must = story(po, dev, projetId, "Must", 3, """
                {"valeurMetier":1,"moscow":"MUST_HAVE"}""");

        appel(po, post("/api/projets/" + projetId + "/backlog/prioriser?technique=MOSCOW"), null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(must))
                .andExpect(jsonPath("$[1].id").value(could));
    }

    @Test
    void reglesDeSaisieEtDeDroits() throws Exception {
        Compte po = compte();
        Compte dev = compte();
        long projetId = creerProjet(po);
        ajouter(po, projetId, dev, "DEVELOPER");
        long id = idDe(appel(po, post("/api/projets/" + projetId + "/user-stories"), """
                {"titre":"Story"}""").andReturn().getResponse().getContentAsString());

        // Facteur hors de 1 à 10 → 400
        appel(po, patch("/api/user-stories/" + id + "/facteurs"), """
                {"valeurMetier":11}""").andExpect(status().isBadRequest());
        // Seul le Product Owner saisit les facteurs et lance le calcul → 403
        appel(dev, patch("/api/user-stories/" + id + "/facteurs"), """
                {"valeurMetier":5}""").andExpect(status().isForbidden());
        appel(dev, post("/api/projets/" + projetId + "/backlog/prioriser?technique=WSJF"), null)
                .andExpect(status().isForbidden());
        // Le Product Owner n'estime pas → 403
        appel(po, patch("/api/user-stories/" + id + "/estimation"), """
                {"storyPoints":5}""").andExpect(status().isForbidden());
        // Technique inconnue → 400
        appel(po, post("/api/projets/" + projetId + "/backlog/prioriser?technique=INCONNUE"), null)
                .andExpect(status().isBadRequest());
        // Une story sans estimation ne fait pas planter le calcul
        appel(po, post("/api/projets/" + projetId + "/backlog/prioriser?technique=VALEUR_EFFORT"), null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].scorePriorite").value(0.0));
    }
}
