package com.agile.priorisation;

import com.agile.auth.Role;
import com.agile.common.ApiException;
import com.agile.priorisation.dto.FacteursRequest;
import com.agile.projet.Projet;
import com.agile.projet.ProjetAccessService;
import com.agile.userstory.UserStory;
import com.agile.userstory.UserStoryMapper;
import com.agile.userstory.UserStoryRepository;
import com.agile.userstory.dto.StoryResponse;
import com.agile.userstory.dto.StorySummary;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;

// Priorisation du backlog : Product Owner seulement
@Service
@Transactional
@RequiredArgsConstructor
public class PriorisationService {

    private final PrioritizationRegistry registry;
    private final ProjetAccessService access;
    private final UserStoryRepository userStoryRepository;
    private final UserStoryMapper mapper;

    public StoryResponse saisirFacteurs(Long userStoryId, FacteursRequest req) {
        UserStory us = userStoryRepository.findByIdAvecBacklog(userStoryId)
                .orElseThrow(() -> ApiException.notFound("User Story introuvable : " + userStoryId));
        access.verifierRole(us.getBacklog().getProjet().getId(), Role.PRODUCT_OWNER);
        us.setValeurMetier(req.valeurMetier());
        us.setUrgence(req.urgence());
        us.setReductionRisque(req.reductionRisque());
        us.setMoscow(req.moscow());
        return mapper.toResponse(us);
    }

    // Calcule et enregistre le score de toutes les user stories du backlog, puis les renvoie triées
    public List<StorySummary> prioriser(Long projetId, Technique technique) {
        Projet projet = access.verifierRole(projetId, Role.PRODUCT_OWNER);
        PrioritizationStrategy strategie = registry.pour(technique); // le service ignore quelle implémentation il reçoit
        List<UserStory> stories = projet.getBacklog().getUserStories();
        stories.forEach(us -> us.setScorePriorite(strategie.score(us)));
        return stories.stream()
                .sorted(Comparator.comparing(UserStory::getScorePriorite).reversed())
                .map(mapper::toSummary)
                .toList();
    }
}
