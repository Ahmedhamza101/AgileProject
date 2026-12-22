package com.agile.priorisation;

import com.agile.priorisation.dto.FacteursRequest;
import com.agile.userstory.dto.StoryResponse;
import com.agile.userstory.dto.StorySummary;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class PriorisationController {

    private final PriorisationService service;

    @PatchMapping("/user-stories/{id}/facteurs")
    public StoryResponse saisirFacteurs(@PathVariable Long id, @Valid @RequestBody FacteursRequest req) {
        return service.saisirFacteurs(id, req);
    }

    // Exemple : POST /api/projets/1/backlog/prioriser?technique=WSJF
    @PostMapping("/projets/{projetId}/backlog/prioriser")
    public List<StorySummary> prioriser(@PathVariable Long projetId, @RequestParam Technique technique) {
        return service.prioriser(projetId, technique);
    }
}
