package com.agile.userstory;

import com.agile.common.Statut;
import com.agile.userstory.dto.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface UserStoryService {

    StoryResponse creer(Long projetId, StoryCreateRequest req);

    StoryResponse modifier(Long id, StoryUpdateRequest req);

    void supprimer(Long id);

    StoryResponse consulter(Long id);

    Page<StorySummary> lister(Long projetId, Statut statut, Long epicId,
                              Long sprintId, boolean sansSprint, String q, Pageable pageable);

    StoryResponse changerStatut(Long id, StoryStatusRequest req);

    StoryResponse estimer(Long id, StoryEstimateRequest req);
}