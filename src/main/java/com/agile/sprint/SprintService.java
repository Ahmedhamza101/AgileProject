package com.agile.sprint;

import com.agile.sprint.dto.SprintCreateRequest;
import com.agile.sprint.dto.SprintResponse;
import com.agile.sprint.dto.SprintSummary;

import java.util.List;

public interface SprintService {
    SprintResponse creer(Long projetId, SprintCreateRequest req);
    List<SprintSummary> lister(Long projetId);
    SprintResponse consulter(Long id);
    SprintResponse modifier(Long id, SprintCreateRequest req);
    void supprimer(Long id);
    SprintResponse demarrer(Long id);
    SprintResponse cloturer(Long id);
    SprintResponse ajouterUserStory(Long sprintId, Long userStoryId);
    SprintResponse retirerUserStory(Long sprintId, Long userStoryId);
}