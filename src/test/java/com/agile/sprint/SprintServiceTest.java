package com.agile.sprint;

import com.agile.common.ApiException;
import com.agile.common.Statut;
import com.agile.projet.ProductBacklog;
import com.agile.projet.Projet;
import com.agile.projet.ProjetRepository;
import com.agile.sprint.dto.SprintCreateRequest;
import com.agile.sprint.dto.SprintResponse;
import com.agile.userstory.UserStory;
import com.agile.userstory.UserStoryMapper;
import com.agile.userstory.UserStoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SprintServiceTest {

    @Mock SprintRepository sprintRepository;
    @Mock ProjetRepository projetRepository;
    @Mock UserStoryRepository userStoryRepository;
    SprintServiceImpl service;

    @BeforeEach
    void init() {
        SprintMapperImpl mapper = new SprintMapperImpl();
        // the generated mapper normally gets this injected by Spring
        ReflectionTestUtils.setField(mapper, "userStoryMapper", Mappers.getMapper(UserStoryMapper.class));
        service = new SprintServiceImpl(sprintRepository, projetRepository, userStoryRepository, mapper);
    }

    // ----- helpers -----

    private Projet projet(Long id) {
        Projet p = new Projet();
        p.setId(id);
        return p;
    }

    private Sprint sprint(Projet p, StatutSprint statut) {
        Sprint s = new Sprint();
        s.setId(3L);
        s.setNom("Sprint 1");
        s.setDateDebut(LocalDate.of(2026, 12, 1));
        s.setDateFin(LocalDate.of(2026, 12, 14));
        s.setStatut(statut);
        s.setProjet(p);
        return s;
    }

    private UserStory story(Long id, Projet p) {
        ProductBacklog b = new ProductBacklog();
        b.setProjet(p);
        UserStory us = new UserStory();
        us.setId(id);
        us.setTitre("US " + id);
        us.setBacklog(b);
        return us;
    }

    private void assertStatus(HttpStatus expected, Runnable action) {
        ApiException ex = assertThrows(ApiException.class, action::run);
        assertEquals(expected, ex.getStatus());
    }

    // ----- creer -----

    @Test
    void creerUnSprintLeMetEnPlanned() {
        when(projetRepository.findById(10L)).thenReturn(Optional.of(projet(10L)));
        when(sprintRepository.save(any(Sprint.class))).thenAnswer(i -> i.getArgument(0));

        SprintResponse r = service.creer(10L, new SprintCreateRequest(
                "Sprint 1", "objectif", LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 14)));

        assertEquals(StatutSprint.PLANNED, r.statut());
        assertEquals(10L, r.projetId());
    }

    @Test
    void creerAvecDateFinAvantDateDebutRenvoie400() {
        assertStatus(HttpStatus.BAD_REQUEST, () -> service.creer(10L, new SprintCreateRequest(
                "S", null, LocalDate.of(2026, 12, 14), LocalDate.of(2026, 12, 1))));
        verifyNoInteractions(sprintRepository);
    }

    @Test
    void creerSurUnProjetInexistantRenvoie404() {
        when(projetRepository.findById(99L)).thenReturn(Optional.empty());

        assertStatus(HttpStatus.NOT_FOUND, () -> service.creer(99L, new SprintCreateRequest(
                "S", null, LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 14))));
    }

    // ----- demarrer / cloturer -----

    @Test
    void demarrerUnSprintPlannedLePasseActifMaisPasDeuxFois() {
        when(sprintRepository.findById(3L)).thenReturn(Optional.of(sprint(projet(1L), StatutSprint.PLANNED)));

        assertEquals(StatutSprint.ACTIVE, service.demarrer(3L).statut());
        assertStatus(HttpStatus.CONFLICT, () -> service.demarrer(3L));
    }

    @Test
    void cloturerRenvoieLesUsNonTermineesAuBacklog() {
        Projet p = projet(1L);
        Sprint s = sprint(p, StatutSprint.ACTIVE);
        UserStory terminee = story(5L, p);
        terminee.changerStatut(Statut.DONE);
        UserStory enCours = story(6L, p);
        for (UserStory us : new UserStory[]{terminee, enCours}) {
            us.setSprint(s);
            s.getUserStories().add(us);
        }
        when(sprintRepository.findById(3L)).thenReturn(Optional.of(s));

        SprintResponse r = service.cloturer(3L);

        assertEquals(StatutSprint.CLOSED, r.statut());
        assertEquals(1, r.userStories().size());
        assertNull(enCours.getSprint());
        assertSame(s, terminee.getSprint());
    }

    @Test
    void cloturerUnSprintPlannedRenvoie409() {
        when(sprintRepository.findById(3L)).thenReturn(Optional.of(sprint(projet(1L), StatutSprint.PLANNED)));

        assertStatus(HttpStatus.CONFLICT, () -> service.cloturer(3L));
    }

    // ----- ajouter / retirer -----

    @Test
    void ajouterUneUserStoryDuMemeProjetLaMetDansLeSprint() {
        Projet p = projet(1L);
        Sprint s = sprint(p, StatutSprint.PLANNED);
        UserStory us = story(5L, p);
        when(sprintRepository.findById(3L)).thenReturn(Optional.of(s));
        when(userStoryRepository.findByIdAvecBacklog(5L)).thenReturn(Optional.of(us));

        SprintResponse r = service.ajouterUserStory(3L, 5L);

        assertEquals(1, r.userStories().size());
        assertSame(s, us.getSprint());
    }

    @Test
    void ajouterDansUnSprintClotureRenvoie409() {
        Projet p = projet(1L);
        when(sprintRepository.findById(3L)).thenReturn(Optional.of(sprint(p, StatutSprint.CLOSED)));
        when(userStoryRepository.findByIdAvecBacklog(5L)).thenReturn(Optional.of(story(5L, p)));

        assertStatus(HttpStatus.CONFLICT, () -> service.ajouterUserStory(3L, 5L));
    }

    @Test
    void ajouterUneUserStoryDunAutreProjetRenvoie409() {
        when(sprintRepository.findById(3L)).thenReturn(Optional.of(sprint(projet(1L), StatutSprint.PLANNED)));
        when(userStoryRepository.findByIdAvecBacklog(5L)).thenReturn(Optional.of(story(5L, projet(2L))));

        assertStatus(HttpStatus.CONFLICT, () -> service.ajouterUserStory(3L, 5L));
    }

    @Test
    void retirerUneUserStoryQuiNEstPasDansLeSprintRenvoie409() {
        Projet p = projet(1L);
        when(sprintRepository.findById(3L)).thenReturn(Optional.of(sprint(p, StatutSprint.PLANNED)));
        when(userStoryRepository.findByIdAvecBacklog(5L)).thenReturn(Optional.of(story(5L, p)));

        assertStatus(HttpStatus.CONFLICT, () -> service.retirerUserStory(3L, 5L));
    }

    @Test
    void retirerUneUserStoryLaRemetDansLeBacklog() {
        Projet p = projet(1L);
        Sprint s = sprint(p, StatutSprint.PLANNED);
        UserStory us = story(5L, p);
        us.setSprint(s);
        s.getUserStories().add(us);
        when(sprintRepository.findById(3L)).thenReturn(Optional.of(s));
        when(userStoryRepository.findByIdAvecBacklog(5L)).thenReturn(Optional.of(us));

        SprintResponse r = service.retirerUserStory(3L, 5L);

        assertTrue(r.userStories().isEmpty());
        assertNull(us.getSprint());
    }
}