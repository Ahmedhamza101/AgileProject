package com.agile.userstory;

import com.agile.auth.Role;
import com.agile.common.ApiException;
import com.agile.common.Statut;
import com.agile.epic.Epic;
import com.agile.epic.EpicRepository;
import com.agile.projet.ProductBacklog;
import com.agile.projet.ProductBacklogRepository;
import com.agile.projet.ProjetAccessService;
import com.agile.userstory.dto.StoryCreateRequest;
import com.agile.userstory.dto.StoryEstimateRequest;
import com.agile.userstory.dto.StoryResponse;
import com.agile.userstory.dto.StoryStatusRequest;
import com.agile.userstory.dto.StorySummary;
import com.agile.userstory.dto.StoryUpdateRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

@Service
@Transactional
@RequiredArgsConstructor
public class UserStoryServiceImpl implements UserStoryService {

    private static final Set<Integer> FIBONACCI = Set.of(1, 2, 3, 5, 8, 13, 21);

    private final UserStoryRepository userStoryRepository;
    private final ProductBacklogRepository backlogRepository;
    private final EpicRepository epicRepository;
    private final UserStoryMapper mapper;
    private final ProjetAccessService access;

    @Override
    public StoryResponse creer(Long projetId, StoryCreateRequest req) {
        access.verifierRole(projetId, Role.PRODUCT_OWNER); // D6: only the PO creates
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
        UserStory us = charger(id, Role.PRODUCT_OWNER);
        us.setTitre(req.titre());
        us.setDescription(req.description());
        remplacerCriteres(us, req.criteresAcceptation());
        us.lierEpic(chargerEpic(req.epicId())); // null unlinks the epic
        return mapper.toResponse(us); // no save() needed: the entity is managed
    }

    @Override
    public void supprimer(Long id) {
        userStoryRepository.delete(charger(id, Role.PRODUCT_OWNER)); // tasks deleted by cascade (D18)
    }

    @Override
    @Transactional(readOnly = true)
    public StoryResponse consulter(Long id) {
        return mapper.toResponse(charger(id)); // any member of the project
    }

    @Override
    @Transactional(readOnly = true)
    public Page<StorySummary> lister(Long projetId, Statut statut, Long epicId,
                                     Long sprintId, boolean sansSprint, String q, Pageable pageable) {
        access.verifierMembre(projetId);
        Long backlogId = chargerBacklog(projetId).getId();
        String recherche = "%" + (q == null ? "" : q.trim().toLowerCase()) + "%";
        return userStoryRepository
                .rechercher(backlogId, statut, epicId, sprintId, sansSprint, recherche, pageable)
                .map(mapper::toSummary);
    }

    @Override
    public StoryResponse changerStatut(Long id, StoryStatusRequest req) {
        UserStory us = charger(id); // D6: PO, SM and DEV may all change the status
        us.changerStatut(req.statut()); // the entity enforces the "all tasks DONE" rule (D24)
        return mapper.toResponse(us);
    }

    @Override
    public StoryResponse estimer(Long id, StoryEstimateRequest req) {
        if (!FIBONACCI.contains(req.storyPoints())) {
            throw ApiException.badRequest("Les story points doivent suivre Fibonacci : " + FIBONACCI);
        }
        UserStory us = charger(id, Role.SCRUM_MASTER, Role.DEVELOPER); // D25: the team estimates
        us.setStoryPoints(req.storyPoints());
        return mapper.toResponse(us);
    }

    // ----- helpers -----

    // Loads the story, then checks the caller's role in ITS project (no role given = any member)
    private UserStory charger(Long id, Role... roles) {
        UserStory us = userStoryRepository.findByIdAvecBacklog(id)
                .orElseThrow(() -> ApiException.notFound("User Story introuvable : " + id));
        access.verifierRole(us.getBacklog().getProjet().getId(), roles);
        return us;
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