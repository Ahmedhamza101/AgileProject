package com.agile.reporting;

import com.agile.ApiTest;
import com.agile.auth.Utilisateur;
import com.agile.common.Statut;
import com.agile.projet.Projet;
import com.agile.sprint.Sprint;
import com.agile.sprint.StatutSprint;
import com.agile.task.Task;
import com.agile.userstory.UserStory;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.LocalDate;

import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Statistiques sur un jeu de données connu (sprints et tâches créés directement en base)
class ReportingIntegrationTest extends ApiTest {

    @Autowired
    private EntityManager em;

    @Autowired
    private TransactionTemplate tx;

    private static final LocalDate AUJOURDHUI = LocalDate.now();

    private Compte po;
    private Compte dev;
    private Compte sm;
    private long projetId;
    private long sprintActif;

    private long story(String titre, int points) throws Exception {
        long id = idDe(appel(po, post("/api/projets/" + projetId + "/user-stories"), """
                {"titre":"%s"}""".formatted(titre)).andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString());
        appel(dev, patch("/api/user-stories/" + id + "/estimation"), """
                {"storyPoints":%d}""".formatted(points)).andExpect(status().isOk());
        return id;
    }

    // Sprint actif de 6 jours (J-3 à J+2) avec 3 stories : 5 pts finie à J-2, 3 pts finie à J, 8 pts en cours.
    // Sprint clôturé avant, avec 1 story de 2 pts finie.
    @BeforeEach
    void jeuDeDonnees() throws Exception {
        po = compte();
        dev = compte();
        sm = compte();
        projetId = creerProjet(po);
        ajouter(po, projetId, dev, "DEVELOPER");
        ajouter(po, projetId, sm, "SCRUM_MASTER");
        long us1 = story("Finie à J-2", 5);
        long us2 = story("Finie aujourd'hui", 3);
        long us3 = story("En cours", 8);
        long us4 = story("Sprint précédent", 2);
        story("Pas dans un sprint", 1);

        sprintActif = tx.execute(s -> {
            Projet projet = em.find(Projet.class, projetId);
            Sprint ancien = sprint(projet, "Sprint 0", AUJOURDHUI.minusDays(20), AUJOURDHUI.minusDays(7));
            ancien.ajouterUserStory(terminee(us4, AUJOURDHUI.minusDays(10)));
            ancien.demarrer();
            ancien.cloturer();

            Sprint actif = sprint(projet, "Sprint 1", AUJOURDHUI.minusDays(3), AUJOURDHUI.plusDays(2));
            actif.ajouterUserStory(terminee(us1, AUJOURDHUI.minusDays(2)));
            actif.ajouterUserStory(terminee(us2, AUJOURDHUI));
            UserStory enCours = em.find(UserStory.class, us3);
            actif.ajouterUserStory(enCours);
            actif.demarrer();

            Task assignee = tache(enCours, Statut.IN_PROGRESS);
            assignee.assigner(em.find(Utilisateur.class, dev.id()));
            tache(enCours, Statut.TO_DO);
            return actif.getId();
        });
    }

    private Sprint sprint(Projet projet, String nom, LocalDate debut, LocalDate fin) {
        Sprint s = new Sprint();
        s.setNom(nom);
        s.setDateDebut(debut);
        s.setDateFin(fin);
        s.setProjet(projet);
        em.persist(s);
        return s;
    }

    private UserStory terminee(long id, LocalDate le) {
        UserStory us = em.find(UserStory.class, id);
        us.changerStatut(Statut.DONE);
        us.setTermineeLe(le.atTime(10, 0));
        return us;
    }

    private Task tache(UserStory us, Statut statut) {
        Task t = new Task();
        t.setTitre("Tâche");
        t.setUserStory(us);
        t.setStatut(statut);
        us.getTasks().add(t);
        em.persist(t);
        return t;
    }

    @Test
    void burndownJourParJour() throws Exception {
        appel(dev, get("/api/sprints/" + sprintActif + "/burndown"), null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalPoints").value(16))
                .andExpect(jsonPath("$.jours.length()").value(6))
                .andExpect(jsonPath("$.jours[0].restant").value(16))
                .andExpect(jsonPath("$.jours[1].restant").value(11))
                .andExpect(jsonPath("$.jours[2].restant").value(11))
                .andExpect(jsonPath("$.jours[3].restant").value(8))
                .andExpect(jsonPath("$.jours[4].restant").value(nullValue()))
                .andExpect(jsonPath("$.jours[5].restant").value(nullValue()))
                .andExpect(jsonPath("$.jours[0].ideal").value(16.0))
                .andExpect(jsonPath("$.jours[1].ideal").value(12.8))
                .andExpect(jsonPath("$.jours[5].ideal").value(0.0));
    }

    @Test
    void progressionDuSprint() throws Exception {
        appel(sm, get("/api/sprints/" + sprintActif + "/progression"), null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statut").value("ACTIVE"))
                .andExpect(jsonPath("$.totalPoints").value(16))
                .andExpect(jsonPath("$.pointsTermines").value(8))
                .andExpect(jsonPath("$.pourcentage").value(50.0))
                .andExpect(jsonPath("$.nombreUserStories").value(3))
                .andExpect(jsonPath("$.userStoriesTerminees").value(2))
                .andExpect(jsonPath("$.tachesParStatut.IN_PROGRESS").value(1))
                .andExpect(jsonPath("$.tachesParStatut.TO_DO").value(1))
                .andExpect(jsonPath("$.tachesParStatut.DONE").value(0));
    }

    @Test
    void historiqueEtVelocite() throws Exception {
        appel(po, get("/api/projets/" + projetId + "/sprints/historique"), null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sprints.length()").value(2))
                .andExpect(jsonPath("$.sprints[0].nom").value("Sprint 0"))
                .andExpect(jsonPath("$.sprints[0].statut").value("CLOSED"))
                .andExpect(jsonPath("$.sprints[0].pointsTermines").value(2))
                .andExpect(jsonPath("$.sprints[1].pointsEngages").value(16))
                .andExpect(jsonPath("$.velociteMoyenne").value(2.0));
    }

    @Test
    void tableauDeBordSelonLeRole() throws Exception {
        appel(dev, get("/api/me/dashboard"), null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].role").value("DEVELOPER"))
                .andExpect(jsonPath("$[0].mesTachesParStatut.IN_PROGRESS").value(1))
                .andExpect(jsonPath("$[0].mesTachesParStatut.TO_DO").value(0));
        appel(sm, get("/api/me/dashboard"), null)
                .andExpect(jsonPath("$[0].role").value("SCRUM_MASTER"))
                .andExpect(jsonPath("$[0].sprintActif.pourcentage").value(50.0));
        appel(po, get("/api/me/dashboard"), null)
                .andExpect(jsonPath("$[0].role").value("PRODUCT_OWNER"))
                .andExpect(jsonPath("$[0].userStoriesParStatut.DONE").value(3))
                // "En cours" (sa story est restée TO_DO) et "Pas dans un sprint"
                .andExpect(jsonPath("$[0].userStoriesParStatut.TO_DO").value(2));
    }

    @Test
    void reserveAuxMembres() throws Exception {
        Compte externe = compte();
        appel(externe, get("/api/sprints/" + sprintActif + "/burndown"), null).andExpect(status().isForbidden());
        appel(externe, get("/api/projets/" + projetId + "/sprints/historique"), null).andExpect(status().isForbidden());
        appel(dev, get("/api/sprints/999999/progression"), null).andExpect(status().isNotFound());
    }
}
