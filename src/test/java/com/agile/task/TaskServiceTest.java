package com.agile.task;

import com.agile.auth.Role;
import com.agile.auth.SecurityUtils;
import com.agile.auth.Utilisateur;
import com.agile.auth.UtilisateurRepository;
import com.agile.common.ApiException;
import com.agile.common.Statut;
import com.agile.projet.ProductBacklog;
import com.agile.projet.Projet;
import com.agile.projet.ProjetAccessService;
import com.agile.task.dto.TaskAssignRequest;
import com.agile.task.dto.TaskCreateRequest;
import com.agile.task.dto.TaskResponse;
import com.agile.task.dto.TaskStatusRequest;
import com.agile.userstory.UserStory;
import com.agile.userstory.UserStoryRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock TaskRepository taskRepository;
    @Mock UserStoryRepository userStoryRepository;
    @Mock UtilisateurRepository utilisateurRepository;
    @Mock ProjetAccessService access;
    @Mock SecurityUtils securityUtils;
    @Spy TaskMapper mapper = Mappers.getMapper(TaskMapper.class); // real mapper
    @InjectMocks TaskServiceImpl service;

    // ----- helpers -----

    private Projet projet() {
        Projet p = new Projet();
        p.setId(10L);
        return p;
    }

    private UserStory story(Projet projet) {
        ProductBacklog b = new ProductBacklog();
        b.setProjet(projet);
        UserStory us = new UserStory();
        us.setId(5L);
        us.setTitre("Se connecter");
        us.setBacklog(b);
        return us;
    }

    private Task task(UserStory us, Statut statut) {
        Task t = new Task();
        t.setId(8L);
        t.setTitre("Écrire le formulaire");
        t.setStatut(statut);
        t.setUserStory(us);
        us.getTasks().add(t);
        return t;
    }

    private Utilisateur user(Long id) {
        Utilisateur u = new Utilisateur();
        u.setId(id);
        u.setNomComplet("Dev " + id);
        return u;
    }

    private void assertStatus(HttpStatus expected, Runnable action) {
        ApiException ex = assertThrows(ApiException.class, action::run);
        assertEquals(expected, ex.getStatus());
    }

    // ----- creer -----

    @Test
    void creerUneTacheLaMetATodoDansLaUserStory() {
        UserStory us = story(projet());
        when(userStoryRepository.findByIdAvecBacklog(5L)).thenReturn(Optional.of(us));
        when(taskRepository.save(any(Task.class))).thenAnswer(i -> i.getArgument(0));

        TaskResponse r = service.creer(5L, new TaskCreateRequest("Écrire le formulaire", null, 4));

        assertEquals(Statut.TO_DO, r.statut());
        assertEquals(5L, r.userStoryId());
        assertNull(r.assigneId());
        assertEquals(1, us.getTasks().size());
        verify(access).verifierRole(10L, Role.SCRUM_MASTER, Role.DEVELOPER);
    }

    @Test
    void ajouterUneTacheAUneUserStoryDoneLaRepasseEnInProgress() {
        UserStory us = story(projet());
        us.changerStatut(Statut.DONE); // allowed: it has no task yet
        when(userStoryRepository.findByIdAvecBacklog(5L)).thenReturn(Optional.of(us));
        when(taskRepository.save(any(Task.class))).thenAnswer(i -> i.getArgument(0));

        service.creer(5L, new TaskCreateRequest("Nouvelle tâche", null, null));

        assertEquals(Statut.IN_PROGRESS, us.getStatut());
        assertNull(us.getTermineeLe());
    }

    @Test
    void creerSansEtreSmOuDevRenvoie403() {
        UserStory us = story(projet());
        when(userStoryRepository.findByIdAvecBacklog(5L)).thenReturn(Optional.of(us));
        when(access.verifierRole(10L, Role.SCRUM_MASTER, Role.DEVELOPER))
                .thenThrow(ApiException.forbidden("Rôle insuffisant"));

        assertStatus(HttpStatus.FORBIDDEN, () -> service.creer(5L, new TaskCreateRequest("t", null, null)));
        verify(taskRepository, never()).save(any());
    }

    @Test
    void creerSurUneUserStoryInexistanteRenvoie404() {
        when(userStoryRepository.findByIdAvecBacklog(99L)).thenReturn(Optional.empty());

        assertStatus(HttpStatus.NOT_FOUND, () -> service.creer(99L, new TaskCreateRequest("t", null, null)));
        verify(taskRepository, never()).save(any());
    }

    // ----- assigner -----

    @Test
    void unDeveloppeurPeutSAssignerUneTache() {
        Projet p = projet();
        Utilisateur dev = user(2L);
        p.ajouterMembre(dev, Role.DEVELOPER);
        Task t = task(story(p), Statut.TO_DO);
        when(taskRepository.findById(8L)).thenReturn(Optional.of(t));
        when(access.verifierRole(10L, Role.SCRUM_MASTER, Role.DEVELOPER)).thenReturn(p);
        when(utilisateurRepository.findById(2L)).thenReturn(Optional.of(dev));
        when(securityUtils.utilisateurCourant()).thenReturn(dev);

        TaskResponse r = service.assigner(8L, new TaskAssignRequest(2L));

        assertEquals(2L, r.assigneId());
        assertEquals("Dev 2", r.assigneNom());
    }

    @Test
    void unDeveloppeurNePeutPasAssignerUneTacheAUnAutre() {
        Projet p = projet();
        Utilisateur dev2 = user(2L);
        Utilisateur dev3 = user(3L);
        p.ajouterMembre(dev2, Role.DEVELOPER);
        p.ajouterMembre(dev3, Role.DEVELOPER);
        Task t = task(story(p), Statut.TO_DO);
        when(taskRepository.findById(8L)).thenReturn(Optional.of(t));
        when(access.verifierRole(10L, Role.SCRUM_MASTER, Role.DEVELOPER)).thenReturn(p);
        when(utilisateurRepository.findById(3L)).thenReturn(Optional.of(dev3));
        when(securityUtils.utilisateurCourant()).thenReturn(dev2);

        assertStatus(HttpStatus.FORBIDDEN, () -> service.assigner(8L, new TaskAssignRequest(3L)));
        assertNull(t.getAssigne());
    }

    @Test
    void assignerUnScrumMasterRenvoie409() {
        Projet p = projet();
        Utilisateur sm = user(3L);
        p.ajouterMembre(sm, Role.SCRUM_MASTER);
        Task t = task(story(p), Statut.TO_DO);
        when(taskRepository.findById(8L)).thenReturn(Optional.of(t));
        when(access.verifierRole(10L, Role.SCRUM_MASTER, Role.DEVELOPER)).thenReturn(p);
        when(utilisateurRepository.findById(3L)).thenReturn(Optional.of(sm));
        when(securityUtils.utilisateurCourant()).thenReturn(sm);

        assertStatus(HttpStatus.CONFLICT, () -> service.assigner(8L, new TaskAssignRequest(3L)));
        assertNull(t.getAssigne());
    }

    @Test
    void assignerUnUtilisateurInconnuRenvoie404() {
        Task t = task(story(projet()), Statut.TO_DO);
        when(taskRepository.findById(8L)).thenReturn(Optional.of(t));
        when(utilisateurRepository.findById(77L)).thenReturn(Optional.empty());

        assertStatus(HttpStatus.NOT_FOUND, () -> service.assigner(8L, new TaskAssignRequest(77L)));
    }

    // ----- statut -----

    @Test
    void rouvrirUneTacheRepasseLaUserStoryTermineeEnInProgress() {
        UserStory us = story(projet());
        Task t = task(us, Statut.DONE);
        us.changerStatut(Statut.DONE); // allowed: its only task is DONE
        when(taskRepository.findById(8L)).thenReturn(Optional.of(t));

        TaskResponse r = service.changerStatut(8L, new TaskStatusRequest(Statut.IN_PROGRESS));

        assertEquals(Statut.IN_PROGRESS, r.statut());
        assertEquals(Statut.IN_PROGRESS, us.getStatut());
    }

    // ----- supprimer -----

    @Test
    void supprimerRetireLaTacheDeLaUserStory() {
        UserStory us = story(projet());
        Task t = task(us, Statut.TO_DO);
        when(taskRepository.findById(8L)).thenReturn(Optional.of(t));

        service.supprimer(8L);

        assertTrue(us.getTasks().isEmpty());
    }

    @Test
    void supprimerUneTacheInexistanteRenvoie404() {
        when(taskRepository.findById(404L)).thenReturn(Optional.empty());

        assertStatus(HttpStatus.NOT_FOUND, () -> service.supprimer(404L));
    }

    // ----- mes taches -----

    @Test
    void mesTachesRenvoieLesTachesAssigneesALUtilisateur() {
        Task t = task(story(projet()), Statut.IN_PROGRESS);
        t.setAssigne(user(2L));
        when(taskRepository.findByAssigneIdOrderByIdDesc(2L)).thenReturn(List.of(t));

        List<TaskResponse> r = service.mesTaches(2L);

        assertEquals(1, r.size());
        assertEquals(2L, r.get(0).assigneId());
    }
}