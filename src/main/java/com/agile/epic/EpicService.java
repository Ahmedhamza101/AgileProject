package com.agile.epic;

import com.agile.epic.dto.EpicRequest;
import com.agile.epic.dto.EpicResponse;
import com.agile.userstory.dto.StorySummary;

import java.util.List;

public interface EpicService {

    EpicResponse creer(Long projetId, EpicRequest req);

    EpicResponse modifier(Long id, EpicRequest req);

    void supprimer(Long id);

    List<EpicResponse> lister(Long projetId);

    EpicResponse consulter(Long id);

    List<StorySummary> userStories(Long id);
}
