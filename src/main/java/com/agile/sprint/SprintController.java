package com.agile.sprint;

import com.agile.sprint.dto.SprintCreateRequest;
import com.agile.sprint.dto.SprintResponse;
import com.agile.sprint.dto.SprintSummary;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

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

    @PutMapping("/sprints/{id}")
    public SprintResponse modifier(@PathVariable Long id,
                                   @Valid @RequestBody SprintCreateRequest req) {
        return service.modifier(id, req);
    }

    @DeleteMapping("/sprints/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable Long id) {
        service.supprimer(id);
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