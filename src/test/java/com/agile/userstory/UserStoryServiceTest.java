package com.agile.userstory;

import com.agile.common.ApiException;
import com.agile.common.Statut;
import com.agile.epic.Epic;
import com.agile.epic.EpicRepository;
import com.agile.projet.ProductBacklog;
import com.agile.projet.ProductBacklogRepository;
import com.agile.task.Task;
import com.agile.userstory.dto.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserStoryServiceTest {

    @Mock UserStoryRepository userStoryRepository;
    @Mock ProductBacklogRepository backlogRepository;
    @Mock EpicRepository epicRepository;
    @Spy UserStoryMapper mapper = Mappers.getMapper(UserStoryMapper.class); // real mapper
    @InjectMocks UserStoryServiceImpl service;

    // ----- helpers -----

    private ProductBacklog backlog(Long id) {
        ProductBacklog b = new ProductBacklog();
        b.setId(id);
        return b;
    }

    private UserStory story(ProductBacklog b) {
        UserStory us = new UserStory();
        us.setId(5L);
        us.setTitre("Se connecter");
        us.setBacklog(b);
        return us;
    }

    private void assertStatus(HttpStatus expected, Runnable action) {
        ApiException ex = assertThrows(ApiException.class, action::run);
        assertEquals(expected, ex.getStatus());
    }

    // ----- creer -----

    @Test
    void creerUneUserStoryDansLeBacklogDuProjet() {
        when(backlogRepository.findByProjetId(10L)).thenReturn(Optional.of(backlog(1L)));
        when(userStoryRepository.save(any(UserStory.class))).thenAnswer(i -> i.getArgument(0));

        StoryResponse r = service.creer(10L,
                new StoryCreateRequest("Se connecter", "desc", List.of("Email valide"), null));

        assertEquals("Se connecter", r.titre());
        assertEquals(Statut.TO_DO, r.statut());
        assertEquals(List.of("Email valide"), r.criteresAcceptation());
        assertEquals(1L, r.backlogId());
        verify(userStoryRepository).save(any(UserStory.class));
    }

    @Test
    void creerAvecUnProjetSansBacklogRenvoie404() {
        when(backlogRepository.findByProjetId(99L)).thenReturn(Optional.empty());

        assertStatus(HttpStatus.NOT_FOUND, () ->
                service.creer(99L, new StoryCreateRequest("t", null, null, null)));
        verify(userStoryRepository, never()).save(any());
    }

    @Test
    void creerAvecUnEpicDunAutreBacklogRenvoie409() {
        when(backlogRepository.findByProjetId(10L)).thenReturn(Optional.of(backlog(1L)));
        Epic epicAutreBacklog = new Epic();
        epicAutreBacklog.setBacklog(backlog(2L));
        when(epicRepository.findById(7L)).thenReturn(Optional.of(epicAutreBacklog));

        assertStatus(HttpStatus.CONFLICT, () ->
                service.creer(10L, new StoryCreateRequest("t", null, null, 7L)));
        verify(userStoryRepository, never()).save(any());
    }

    // ----- modifier -----

    @Test
    void modifierSansEpicDelieLEpic() {
        ProductBacklog b = backlog(1L);
        UserStory us = story(b);
        Epic epic = new Epic();
        epic.setBacklog(b);
        us.setEpic(epic);
        when(userStoryRepository.findByIdAvecBacklog(5L)).thenReturn(Optional.of(us));

        StoryResponse r = service.modifier(5L, new StoryUpdateRequest("Nouveau titre", null, null, null));

        assertEquals("Nouveau titre", r.titre());
        assertNull(r.epicId());
    }

    // ----- statut (D24) -----

    @Test
    void passerADoneAvecUneTacheNonTermineeRenvoie409() {
        UserStory us = story(backlog(1L));
        Task t = new Task();
        t.setStatut(Statut.IN_PROGRESS);
        us.getTasks().add(t);
        when(userStoryRepository.findByIdAvecBacklog(5L)).thenReturn(Optional.of(us));

        assertStatus(HttpStatus.CONFLICT, () ->
                service.changerStatut(5L, new StoryStatusRequest(Statut.DONE)));
        assertEquals(Statut.TO_DO, us.getStatut());
    }

    @Test
    void passerADoneQuandToutesLesTachesSontDoneRenseigneTermineeLe() {
        UserStory us = story(backlog(1L));
        Task t = new Task();
        t.setStatut(Statut.DONE);
        us.getTasks().add(t);
        when(userStoryRepository.findByIdAvecBacklog(5L)).thenReturn(Optional.of(us));

        StoryResponse r = service.changerStatut(5L, new StoryStatusRequest(Statut.DONE));

        assertEquals(Statut.DONE, r.statut());
        assertNotNull(r.termineeLe());
    }

    // ----- estimation (D25) -----

    @Test
    void estimerAvecUneValeurHorsFibonacciRenvoie400() {
        assertStatus(HttpStatus.BAD_REQUEST, () ->
                service.estimer(5L, new StoryEstimateRequest(4)));
        verifyNoInteractions(userStoryRepository);
    }

    @Test
    void estimerAvecUneValeurFibonacciEnregistreLesPoints() {
        UserStory us = story(backlog(1L));
        when(userStoryRepository.findByIdAvecBacklog(5L)).thenReturn(Optional.of(us));

        StoryResponse r = service.estimer(5L, new StoryEstimateRequest(5));

        assertEquals(5, r.storyPoints());
    }

    // ----- supprimer / lister -----

    @Test
    void supprimerUneUserStoryInexistanteRenvoie404() {
        when(userStoryRepository.findByIdAvecBacklog(404L)).thenReturn(Optional.empty());

        assertStatus(HttpStatus.NOT_FOUND, () -> service.supprimer(404L));
        verify(userStoryRepository, never()).delete(any());
    }

    @Test
    void listerSansTexteUtiliseLeJokerPourToutAfficher() {
        when(backlogRepository.findByProjetId(10L)).thenReturn(Optional.of(backlog(1L)));
        Pageable pageable = PageRequest.of(0, 20);
        when(userStoryRepository.rechercher(eq(1L), isNull(), isNull(), isNull(), eq(false), eq("%%"), eq(pageable)))
                .thenReturn(new PageImpl<>(List.of(story(backlog(1L)))));

        Page<StorySummary> page = service.lister(10L, null, null, null, false, null, pageable);

        assertEquals(1, page.getTotalElements());
        assertEquals("Se connecter", page.getContent().get(0).titre());
    }
}