package com.agile.epic;

import com.agile.epic.dto.EpicRequest;
import com.agile.epic.dto.EpicResponse;
import com.agile.userstory.dto.StorySummary;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class EpicController {

    private final EpicService service;

    // Création et liste sous le projet
    @PostMapping("/projets/{projetId}/epics")
    @ResponseStatus(HttpStatus.CREATED)
    public EpicResponse creer(@PathVariable Long projetId, @Valid @RequestBody EpicRequest req) {
        return service.creer(projetId, req);
    }

    @GetMapping("/projets/{projetId}/epics")
    public List<EpicResponse> lister(@PathVariable Long projetId) {
        return service.lister(projetId);
    }

    // Actions sur un epic par son propre chemin
    @GetMapping("/epics/{id}")
    public EpicResponse consulter(@PathVariable Long id) {
        return service.consulter(id);
    }

    @PutMapping("/epics/{id}")
    public EpicResponse modifier(@PathVariable Long id, @Valid @RequestBody EpicRequest req) {
        return service.modifier(id, req);
    }

    @DeleteMapping("/epics/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable Long id) {
        service.supprimer(id);
    }

    @GetMapping("/epics/{id}/user-stories")
    public List<StorySummary> userStories(@PathVariable Long id) {
        return service.userStories(id);
    }
}
