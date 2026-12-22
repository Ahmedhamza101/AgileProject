package com.agile.priorisation;

import com.agile.priorisation.dto.FacteursRequest;
import com.agile.userstory.dto.StoryResponse;
import com.agile.userstory.dto.StorySummary;

import java.util.List;

public interface PriorisationService {

    StoryResponse saisirFacteurs(Long userStoryId, FacteursRequest req);

    List<StorySummary> prioriser(Long projetId, Technique technique);
}
