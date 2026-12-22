package com.agile.config;

import com.agile.auth.Role;
import com.agile.auth.Utilisateur;
import com.agile.auth.UtilisateurRepository;
import com.agile.common.Statut;
import com.agile.epic.Epic;
import com.agile.projet.ProductBacklog;
import com.agile.projet.Projet;
import com.agile.projet.ProjetRepository;
import com.agile.sprint.Sprint;
import com.agile.task.Task;
import com.agile.userstory.MoSCoW;
import com.agile.userstory.UserStory;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.LocalDate;

// Données de démonstration, profil dev seulement, sans effet si la base contient déjà des utilisateurs.
// Comptes : po@demo.agile, sm@demo.agile, dev@demo.agile (mot de passe : demo1234)
@Slf4j
@Component
@Profile("dev")
@RequiredArgsConstructor
public class DataSeeder {

    static final String MOT_DE_PASSE = "demo1234";

    private final UtilisateurRepository utilisateurRepository;
    private final ProjetRepository projetRepository;
    private final PasswordEncoder passwordEncoder;
    private final TransactionTemplate tx;

    @PostConstruct
    void seed() {
        if (utilisateurRepository.count() > 0) {
            log.info("Données de démo : base déjà remplie, rien à faire");
            return;
        }
        tx.executeWithoutResult(s -> creerDonnees());
        log.info("Données de démo créées : po@demo.agile, sm@demo.agile, dev@demo.agile (mot de passe {})", MOT_DE_PASSE);
    }

    @PreDestroy
    void arret() {
        log.info("Arrêt de l'application : le DataSeeder est détruit");
    }

    private void creerDonnees() {
        Utilisateur po = utilisateur("Alice Martin", "po@demo.agile");
        Utilisateur sm = utilisateur("Samir Benali", "sm@demo.agile");
        Utilisateur dev = utilisateur("David Leroy", "dev@demo.agile");

        LocalDate aujourdhui = LocalDate.now();
        Projet projet = new Projet();
        projet.setNom("Boutique en ligne");
        projet.setDescription("Site de vente en ligne : catalogue, panier et paiement");
        projet.setDateDebut(aujourdhui.minusDays(30));
        projet.setDateFin(aujourdhui.plusDays(60));
        projet.ajouterMembre(po, Role.PRODUCT_OWNER);
        projet.ajouterMembre(sm, Role.SCRUM_MASTER);
        projet.ajouterMembre(dev, Role.DEVELOPER);

        ProductBacklog backlog = new ProductBacklog();
        backlog.setNom("Backlog Boutique en ligne");
        backlog.setProjet(projet);
        projet.setBacklog(backlog);

        Epic catalogue = epic(backlog, "Catalogue", "Consulter et rechercher les produits");
        Epic paiement = epic(backlog, "Paiement", "Payer sa commande en ligne");

        UserStory voir = story(backlog, catalogue, "Voir la liste des produits", 3, 8, 6, 3, MoSCoW.MUST_HAVE);
        UserStory chercher = story(backlog, catalogue, "Rechercher un produit", 5, 7, 5, 2, MoSCoW.SHOULD_HAVE);
        UserStory panier = story(backlog, null, "Ajouter un produit au panier", 5, 9, 7, 4, MoSCoW.MUST_HAVE);
        UserStory carte = story(backlog, paiement, "Payer par carte", 8, 10, 8, 6, MoSCoW.MUST_HAVE);
        story(backlog, paiement, "Payer en plusieurs fois", 13, 4, 2, 2, MoSCoW.COULD_HAVE);
        story(backlog, null, "Recevoir une newsletter", 2, 2, 1, 1, MoSCoW.WONT_HAVE);

        // Sprint 1 terminé, sprint 2 en cours
        Sprint sprint1 = sprint(projet, "Sprint 1", aujourdhui.minusDays(28), aujourdhui.minusDays(15));
        sprint1.ajouterUserStory(voir);
        terminer(voir, aujourdhui.minusDays(18));
        sprint1.demarrer();
        sprint1.cloturer();

        Sprint sprint2 = sprint(projet, "Sprint 2", aujourdhui.minusDays(7), aujourdhui.plusDays(6));
        sprint2.ajouterUserStory(chercher);
        sprint2.ajouterUserStory(panier);
        sprint2.ajouterUserStory(carte);
        sprint2.demarrer();
        terminer(chercher, aujourdhui.minusDays(3));
        panier.changerStatut(Statut.IN_PROGRESS);
        tache(panier, "Créer l'API du panier", Statut.DONE, dev);
        tache(panier, "Calculer le total", Statut.IN_PROGRESS, dev);
        tache(carte, "Intégrer le prestataire de paiement", Statut.TO_DO, null);

        projetRepository.save(projet); // le reste est enregistré en cascade
    }

    private Utilisateur utilisateur(String nom, String email) {
        Utilisateur u = new Utilisateur();
        u.setNomComplet(nom);
        u.setEmail(email);
        u.setMotDePasseHash(passwordEncoder.encode(MOT_DE_PASSE));
        return utilisateurRepository.save(u);
    }

    private Epic epic(ProductBacklog backlog, String titre, String description) {
        Epic e = new Epic();
        e.setTitre(titre);
        e.setDescription(description);
        e.setBacklog(backlog);
        backlog.getEpics().add(e);
        return e;
    }

    private UserStory story(ProductBacklog backlog, Epic epic, String titre, int points,
                            int valeur, int urgence, int risque, MoSCoW moscow) {
        UserStory us = new UserStory();
        us.setTitre(titre);
        us.setDescription("En tant que client, je veux " + titre.toLowerCase());
        us.getCriteresAcceptation().add("Le cas nominal fonctionne");
        us.setBacklog(backlog);
        us.setEpic(epic);
        us.setStoryPoints(points);
        us.setValeurMetier(valeur);
        us.setUrgence(urgence);
        us.setReductionRisque(risque);
        us.setMoscow(moscow);
        backlog.getUserStories().add(us);
        return us;
    }

    private Sprint sprint(Projet projet, String nom, LocalDate debut, LocalDate fin) {
        Sprint s = new Sprint();
        s.setNom(nom);
        s.setObjectif("Objectif du " + nom);
        s.setDateDebut(debut);
        s.setDateFin(fin);
        s.setProjet(projet);
        projet.getSprints().add(s);
        return s;
    }

    private void terminer(UserStory us, LocalDate le) {
        us.changerStatut(Statut.DONE);
        us.setTermineeLe(le.atTime(17, 0));
    }

    private void tache(UserStory us, String titre, Statut statut, Utilisateur assigne) {
        Task t = new Task();
        t.setTitre(titre);
        t.setEstimationHeures(4);
        t.setUserStory(us);
        t.setStatut(statut);
        if (assigne != null) t.assigner(assigne);
        us.getTasks().add(t);
    }
}
