package com.agile.userstory;

import com.agile.common.ApiException;
import com.agile.common.Statut;
import com.agile.epic.Epic;
import com.agile.epic.EpicRepository;
import com.agile.projet.ProductBacklog;
import com.agile.projet.ProductBacklogRepository;
import com.agile.userstory.dto.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

@Service
@Transactional
@RequiredArgsConstructor // constructor injection for the final fields
public class UserStoryServiceImpl implements UserStoryService {

    private static final Set<Integer> FIBONACCI = Set.of(1, 2, 3, 5, 8, 13, 21);

    private final UserStoryRepository userStoryRepository;
    private final ProductBacklogRepository backlogRepository;
    private final EpicRepository epicRepository;
    private final UserStoryMapper mapper;

    @Override
    public StoryResponse creer(Long projetId, StoryCreateRequest req) {
        UserStory us = new UserStory();
        us.setBacklog(chargerBacklog(projetId));
        us.setTitre(req.titre());
        us.setDescription(req.description());
        remplacerCriteres(us, req.criteresAcceptation());
        us.lierEpic(chargerEpic(req.epicId())); // D19: the epic must belong to the same backlog
        return mapper.toResponse(userStoryRepository.save(us));
    }

    @Override
    public StoryResponse modifier(Long id, StoryUpdateRequest req) {
        UserStory us = charger(id);
        us.setTitre(req.titre());
        us.setDescription(req.description());
        remplacerCriteres(us, req.criteresAcceptation());
        us.lierEpic(chargerEpic(req.epicId())); // null unlinks the epic
        return mapper.toResponse(us); // no save() needed: the entity is managed
    }

    @Override
    public void supprimer(Long id) {
        userStoryRepository.delete(charger(id)); // tasks are deleted by cascade (D18)
    }

    @Override
    @Transactional(readOnly = true)
    public StoryResponse consulter(Long id) {
        return mapper.toResponse(charger(id));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<StorySummary> lister(Long projetId, Statut statut, Long epicId,
                                     Long sprintId, boolean sansSprint, String q, Pageable pageable) {
        Long backlogId = chargerBacklog(projetId).getId();
        String recherche = "%" + (q == null ? "" : q.trim().toLowerCase()) + "%";
        return userStoryRepository
                .rechercher(backlogId, statut, epicId, sprintId, sansSprint, recherche, pageable)
                .map(mapper::toSummary);
    }

    @Override
    public StoryResponse changerStatut(Long id, StoryStatusRequest req) {
        UserStory us = charger(id);
        us.changerStatut(req.statut()); // the entity enforces the "all tasks DONE" rule (D24)
        return mapper.toResponse(us);
    }

    @Override
    public StoryResponse estimer(Long id, StoryEstimateRequest req) {
        if (!FIBONACCI.contains(req.storyPoints())) {
            throw ApiException.badRequest("Les story points doivent suivre Fibonacci : " + FIBONACCI);
        }
        UserStory us = charger(id);
        us.setStoryPoints(req.storyPoints());
        return mapper.toResponse(us);
    }

    // ----- helpers -----

    private UserStory charger(Long id) {
        return userStoryRepository.findByIdAvecBacklog(id)
                .orElseThrow(() -> ApiException.notFound("User Story introuvable : " + id));
    }

    private ProductBacklog chargerBacklog(Long projetId) {
        return backlogRepository.findByProjetId(projetId)
                .orElseThrow(() -> ApiException.notFound("Backlog introuvable pour le projet " + projetId));
    }

    private Epic chargerEpic(Long epicId) {
        if (epicId == null) return null;
        return epicRepository.findById(epicId)
                .orElseThrow(() -> ApiException.notFound("Epic introuvable : " + epicId));
    }

    private void remplacerCriteres(UserStory us, List<String> criteres) {
        us.getCriteresAcceptation().clear();
        if (criteres != null) us.getCriteresAcceptation().addAll(criteres);
    }
}