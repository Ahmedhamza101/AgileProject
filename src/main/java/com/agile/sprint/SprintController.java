package com.agile.sprint;

import com.agile.sprint.dto.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class SprintController {

    private final SprintService service;

    @PostMapping("/projets/{projetId}/sprints")
    @ResponseStatus(HttpStatus.CREATED)
    public SprintResponse creer(@PathVariable Long projetId,
                                @Valid @RequestBody SprintCreateRequest req) {
        return service.creer(projetId, req);
    }

    @GetMapping("/projets/{projetId}/sprints")
    public List<SprintSummary> lister(@PathVariable Long projetId) {
        return service.lister(projetId);
    }

    @GetMapping("/sprints/{id}")
    public SprintResponse consulter(@PathVariable Long id) {
        return service.consulter(id);
    }

    @PatchMapping("/sprints/{id}/demarrer")
    public SprintResponse demarrer(@PathVariable Long id) {
        return service.demarrer(id);
    }

    @PatchMapping("/sprints/{id}/cloturer")
    public SprintResponse cloturer(@PathVariable Long id) {
        return service.cloturer(id);
    }

    @PostMapping("/sprints/{id}/user-stories/{userStoryId}")
    public SprintResponse ajouterUserStory(@PathVariable Long id, @PathVariable Long userStoryId) {
        return service.ajouterUserStory(id, userStoryId);
    }

    @DeleteMapping("/sprints/{id}/user-stories/{userStoryId}")
    public SprintResponse retirerUserStory(@PathVariable Long id, @PathVariable Long userStoryId) {
        return service.retirerUserStory(id, userStoryId);
    }
}