package com.agile.sprint;

import com.agile.auth.Role;
import com.agile.common.ApiException;
import com.agile.common.Statut;
import com.agile.projet.ProductBacklog;
import com.agile.projet.Projet;
import com.agile.projet.ProjetAccessService;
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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SprintServiceTest {

    @Mock SprintRepository sprintRepository;
    @Mock UserStoryRepository userStoryRepository;
    @Mock ProjetAccessService access;
    SprintServiceImpl service;

    @BeforeEach
    void init() {
        SprintMapperImpl mapper = new SprintMapperImpl();
        // the generated mapper normally gets this injected by Spring
        ReflectionTestUtils.setField(mapper, "userStoryMapper", Mappers.getMapper(UserStoryMapper.class));
        service = new SprintServiceImpl(sprintRepository, userStoryRepository, mapper, access);
    }

    // ----- helpers -----

    private Projet projet(Long id) {
        Projet p = new Projet();
        p.setId(id);
        p.setDateDebut(LocalDate.of(2026, 11, 1));
        p.setDateFin(LocalDate.of(2027, 1, 31));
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

    private SprintCreateRequest requete(LocalDate debut, LocalDate fin) {
        return new SprintCreateRequest("Sprint 1", "objectif", debut, fin);
    }

    private void assertStatus(HttpStatus expected, Runnable action) {
        ApiException ex = assertThrows(ApiException.class, action::run);
        assertEquals(expected, ex.getStatus());
    }

    // ----- creer -----

    @Test
    void creerUnSprintLeMetEnPlanned() {
        when(access.verifierRole(10L, Role.SCRUM_MASTER)).thenReturn(projet(10L));
        when(sprintRepository.save(any(Sprint.class))).thenAnswer(i -> i.getArgument(0));

        SprintResponse r = service.creer(10L, requete(LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 14)));

        assertEquals(StatutSprint.PLANNED, r.statut());
        assertEquals(10L, r.projetId());
    }

    @Test
    void creerSansEtreScrumMasterRenvoie403() {
        when(access.verifierRole(10L, Role.SCRUM_MASTER)).thenThrow(ApiException.forbidden("Rôle insuffisant"));

        assertStatus(HttpStatus.FORBIDDEN, () ->
                service.creer(10L, requete(LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 14))));
        verify(sprintRepository, never()).save(any());
    }

    @Test
    void creerAvecDateFinAvantDateDebutRenvoie400() {
        assertStatus(HttpStatus.BAD_REQUEST, () ->
                service.creer(10L, requete(LocalDate.of(2026, 12, 14), LocalDate.of(2026, 12, 1))));
        verify(sprintRepository, never()).save(any());
    }

    @Test
    void creerHorsDesDatesDuProjetRenvoie400() {
        when(access.verifierRole(10L, Role.SCRUM_MASTER)).thenReturn(projet(10L)); // starts 2026-11-01

        assertStatus(HttpStatus.BAD_REQUEST, () ->
                service.creer(10L, requete(LocalDate.of(2026, 10, 1), LocalDate.of(2026, 10, 14))));
    }

    @Test
    void creerQuiChevaucheUnAutreSprintRenvoie400() {
        when(access.verifierRole(10L, Role.SCRUM_MASTER)).thenReturn(projet(10L));
        when(sprintRepository.existeChevauchement(eq(10L), any(LocalDate.class), any(LocalDate.class), anyLong()))
                .thenReturn(true);

        assertStatus(HttpStatus.BAD_REQUEST, () ->
                service.creer(10L, requete(LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 14))));
        verify(sprintRepository, never()).save(any());
    }

    // ----- demarrer / cloturer -----

    @Test
    void demarrerUnSprintPlannedLePasseActifMaisPasDeuxFois() {
        when(sprintRepository.findById(3L)).thenReturn(Optional.of(sprint(projet(1L), StatutSprint.PLANNED)));

        assertEquals(StatutSprint.ACTIVE, service.demarrer(3L).statut());
        assertStatus(HttpStatus.CONFLICT, () -> service.demarrer(3L));
    }

    @Test
    void demarrerQuandUnAutreSprintEstActifRenvoie409() {
        Sprint s = sprint(projet(1L), StatutSprint.PLANNED);
        when(sprintRepository.findById(3L)).thenReturn(Optional.of(s));
        when(sprintRepository.existsByProjetIdAndStatut(1L, StatutSprint.ACTIVE)).thenReturn(true);

        assertStatus(HttpStatus.CONFLICT, () -> service.demarrer(3L));
        assertEquals(StatutSprint.PLANNED, s.getStatut());
    }

    @Test
    void demarrerSansEtreScrumMasterRenvoie403() {
        Sprint s = sprint(projet(1L), StatutSprint.PLANNED);
        when(sprintRepository.findById(3L)).thenReturn(Optional.of(s));
        when(access.verifierRole(1L, Role.SCRUM_MASTER)).thenThrow(ApiException.forbidden("Rôle insuffisant"));

        assertStatus(HttpStatus.FORBIDDEN, () -> service.demarrer(3L));
        assertEquals(StatutSprint.PLANNED, s.getStatut());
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

    // ----- supprimer -----

    @Test
    void supprimerUnSprintActifRenvoie409() {
        when(sprintRepository.findById(3L)).thenReturn(Optional.of(sprint(projet(1L), StatutSprint.ACTIVE)));

        assertStatus(HttpStatus.CONFLICT, () -> service.supprimer(3L));
        verify(sprintRepository, never()).delete(any());
    }

    @Test
    void supprimerUnSprintPlannedRemetSesUsAuBacklog() {
        Projet p = projet(1L);
        Sprint s = sprint(p, StatutSprint.PLANNED);
        UserStory us = story(5L, p);
        us.setSprint(s);
        s.getUserStories().add(us);
        when(sprintRepository.findById(3L)).thenReturn(Optional.of(s));

        service.supprimer(3L);

        verify(sprintRepository).delete(s);
        assertNull(us.getSprint());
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