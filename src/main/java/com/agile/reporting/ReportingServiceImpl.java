package com.agile.reporting;

import com.agile.auth.SecurityUtils;
import com.agile.auth.Utilisateur;
import com.agile.common.ApiException;
import com.agile.common.Statut;
import com.agile.projet.Projet;
import com.agile.projet.ProjetAccessService;
import com.agile.projet.ProjetMembre;
import com.agile.projet.ProjetMembreRepository;
import com.agile.reporting.dto.*;
import com.agile.sprint.Sprint;
import com.agile.sprint.StatutSprint;
import com.agile.task.Task;
import com.agile.userstory.UserStory;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

// Statistiques calculées à la demande à partir des sprints, des user stories et des tâches (pas de table dédiée)
@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class ReportingServiceImpl implements ReportingService {

    private final EntityManager em;
    private final ProjetAccessService access;
    private final SecurityUtils securityUtils;
    private final ProjetMembreRepository membreRepository;

    // Une valeur par jour du sprint : points du sprint moins les points des user stories terminées à cette date
    public BurndownResponse burndown(Long sprintId) {
        Sprint sprint = chargerSprint(sprintId);
        // shortcut: à la clôture, les US non terminées quittent le sprint, donc le total ne compte plus que les US terminées
        List<UserStory> stories = sprint.getUserStories();
        int total = stories.stream().mapToInt(ReportingServiceImpl::points).sum();
        long nbJours = ChronoUnit.DAYS.between(sprint.getDateDebut(), sprint.getDateFin()) + 1;
        LocalDate aujourdhui = LocalDate.now();

        List<JourBurndown> jours = new ArrayList<>();
        for (int i = 0; i < nbJours; i++) {
            LocalDate jour = sprint.getDateDebut().plusDays(i);
            Integer restant = jour.isAfter(aujourdhui) ? null : total - pointsTerminesLe(stories, jour);
            double ideal = nbJours == 1 ? 0 : total * (1 - (double) i / (nbJours - 1));
            jours.add(new JourBurndown(jour, restant, arrondi(ideal)));
        }
        return new BurndownResponse(sprint.getId(), sprint.getNom(), total, jours);
    }

    public ProgressionResponse progression(Long sprintId) {
        return progressionDe(chargerSprint(sprintId));
    }

    public HistoriqueResponse historique(Long projetId) {
        Projet projet = access.verifierMembre(projetId);
        List<SprintHistorique> sprints = projet.getSprints().stream()
                .sorted(Comparator.comparing(Sprint::getDateDebut))
                .map(s -> new SprintHistorique(s.getId(), s.getNom(), s.getStatut(), s.getDateDebut(), s.getDateFin(),
                        s.getUserStories().stream().mapToInt(ReportingServiceImpl::points).sum(),
                        pointsTermines(s.getUserStories())))
                .toList();
        double velocite = sprints.stream()
                .filter(s -> s.statut() == StatutSprint.CLOSED)
                .mapToInt(SprintHistorique::pointsTermines)
                .average().orElse(0);
        return new HistoriqueResponse(projetId, arrondi(velocite), sprints);
    }

    // Tableau de bord de l'utilisateur connecté, projet par projet, selon son rôle dans chacun
    public List<ProjetDashboard> dashboard() {
        Utilisateur moi = securityUtils.utilisateurCourant();
        return membreRepository.findByUtilisateurId(moi.getId(), Pageable.unpaged()).stream()
                .map(m -> dashboardDe(m, moi))
                .toList();
    }

    // ----- helpers -----

    private ProjetDashboard dashboardDe(ProjetMembre m, Utilisateur moi) {
        Projet p = m.getProjet();
        return switch (m.getRole()) {
            case DEVELOPER -> new ProjetDashboard(p.getId(), p.getNom(), m.getRole(), mesTaches(p.getId(), moi.getId()), null, null);
            case SCRUM_MASTER -> new ProjetDashboard(p.getId(), p.getNom(), m.getRole(), null,
                    p.getSprints().stream().filter(s -> s.getStatut() == StatutSprint.ACTIVE)
                            .findFirst().map(this::progressionDe).orElse(null), null);
            case PRODUCT_OWNER -> new ProjetDashboard(p.getId(), p.getNom(), m.getRole(), null, null,
                    parStatut(p.getBacklog().getUserStories().stream().map(UserStory::getStatut)));
        };
    }

    private ProgressionResponse progressionDe(Sprint sprint) {
        List<UserStory> stories = sprint.getUserStories();
        int total = stories.stream().mapToInt(ReportingServiceImpl::points).sum();
        int termines = pointsTermines(stories);
        double pourcentage = total == 0 ? 0 : arrondi(100.0 * termines / total);
        int usTerminees = (int) stories.stream().filter(us -> us.getStatut() == Statut.DONE).count();
        Map<Statut, Long> taches = parStatut(stories.stream().flatMap(us -> us.getTasks().stream()).map(Task::getStatut));
        return new ProgressionResponse(sprint.getId(), sprint.getNom(), sprint.getStatut(), total, termines,
                pourcentage, stories.size(), usTerminees, taches);
    }

    private Map<Statut, Long> mesTaches(Long projetId, Long utilisateurId) {
        List<Statut> statuts = em.createQuery("""
                        SELECT t.statut FROM Task t
                        WHERE t.assigne.id = :u AND t.userStory.backlog.projet.id = :p""", Statut.class)
                .setParameter("u", utilisateurId)
                .setParameter("p", projetId)
                .getResultList();
        return parStatut(statuts.stream());
    }

    private Sprint chargerSprint(Long sprintId) {
        Sprint sprint = em.find(Sprint.class, sprintId);
        if (sprint == null) {
            throw ApiException.notFound("Sprint introuvable : " + sprintId);
        }
        access.verifierMembre(sprint.getProjet().getId());
        return sprint;
    }

    // Tous les statuts apparaissent, même à 0, dans l'ordre de l'enum
    private static Map<Statut, Long> parStatut(java.util.stream.Stream<Statut> statuts) {
        Map<Statut, Long> m = new EnumMap<>(Statut.class);
        for (Statut s : Statut.values()) m.put(s, 0L);
        statuts.collect(Collectors.groupingBy(s -> s, Collectors.counting())).forEach(m::put);
        return m;
    }

    private static int pointsTerminesLe(List<UserStory> stories, LocalDate jour) {
        return stories.stream()
                .filter(us -> us.getTermineeLe() != null && !us.getTermineeLe().toLocalDate().isAfter(jour))
                .mapToInt(ReportingServiceImpl::points).sum();
    }

    private static int pointsTermines(List<UserStory> stories) {
        return stories.stream().filter(us -> us.getStatut() == Statut.DONE).mapToInt(ReportingServiceImpl::points).sum();
    }

    private static int points(UserStory us) {
        return us.getStoryPoints() == null ? 0 : us.getStoryPoints();
    }

    private static double arrondi(double v) {
        return Math.round(v * 10) / 10.0;
    }
}
