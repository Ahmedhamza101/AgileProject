package com.agile.epic;

import com.agile.ApiTest;
import org.junit.jupiter.api.Test;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Epics : gestion par le Product Owner, lecture par les membres
class EpicIntegrationTest extends ApiTest {

    private long creerEpic(Compte po, long projetId, String titre) throws Exception {
        return idDe(appel(po, post("/api/projets/" + projetId + "/epics"), """
                {"titre":"%s"}""".formatted(titre))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString());
    }

    private long creerStory(Compte po, long projetId, Long epicId) throws Exception {
        return idDe(appel(po, post("/api/projets/" + projetId + "/user-stories"), """
                {"titre":"Une story","epicId":%s}""".formatted(epicId))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString());
    }

    @Test
    void lePoCreeUnEpicQueLesMembresVoient() throws Exception {
        Compte po = compte();
        Compte dev = compte();
        long projetId = creerProjet(po);
        ajouter(po, projetId, dev, "DEVELOPER");

        creerEpic(po, projetId, "Paiement");
        creerEpic(po, projetId, "Catalogue");

        appel(dev, get("/api/projets/" + projetId + "/epics"), null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].titre").value("Paiement"))
                .andExpect(jsonPath("$[1].titre").value("Catalogue"));
        appel(compte(), get("/api/projets/" + projetId + "/epics"), null).andExpect(status().isForbidden());
    }

    @Test
    void seulLePoGereLesEpics() throws Exception {
        Compte po = compte();
        Compte sm = compte();
        long projetId = creerProjet(po);
        ajouter(po, projetId, sm, "SCRUM_MASTER");
        long epicId = creerEpic(po, projetId, "Paiement");
        String json = """
                {"titre":"Nouveau titre"}""";

        appel(sm, post("/api/projets/" + projetId + "/epics"), json).andExpect(status().isForbidden());
        appel(sm, put("/api/epics/" + epicId), json).andExpect(status().isForbidden());
        appel(sm, delete("/api/epics/" + epicId), null).andExpect(status().isForbidden());

        appel(po, put("/api/epics/" + epicId), json)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.titre").value("Nouveau titre"));
        appel(sm, get("/api/epics/" + epicId), null).andExpect(status().isOk());
        appel(po, get("/api/epics/999999"), null).andExpect(status().isNotFound());
    }

    @Test
    void supprimerUnEpicDelieSesUserStoriesSansLesSupprimer() throws Exception {
        Compte po = compte();
        long projetId = creerProjet(po);
        long epicId = creerEpic(po, projetId, "Paiement");
        long usId = creerStory(po, projetId, epicId);

        appel(po, get("/api/epics/" + epicId + "/user-stories"), null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(usId));

        appel(po, delete("/api/epics/" + epicId), null).andExpect(status().isNoContent());

        appel(po, get("/api/epics/" + epicId), null).andExpect(status().isNotFound());
        appel(po, get("/api/user-stories/" + usId), null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.epicId").doesNotExist());
    }

    @Test
    void unEpicDunAutreProjetEstRefuse() throws Exception {
        Compte po = compte();
        long projetA = creerProjet(po);
        long projetB = creerProjet(po);
        long epicDeA = creerEpic(po, projetA, "Paiement");

        appel(po, post("/api/projets/" + projetB + "/user-stories"), """
                {"titre":"Une story","epicId":%d}""".formatted(epicDeA))
                .andExpect(status().isConflict());
    }
}
