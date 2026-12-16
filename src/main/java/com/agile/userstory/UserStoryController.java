package com.agile.userstory;

import com.agile.common.Statut;
import com.agile.userstory.dto.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class UserStoryController {

    private final UserStoryService service; // depends on the interface, not the implementation

    // Create and list live under the parent (the project)
    @PostMapping("/projets/{projetId}/user-stories")
    @ResponseStatus(HttpStatus.CREATED)
    public StoryResponse creer(@PathVariable Long projetId,
                               @Valid @RequestBody StoryCreateRequest req) {
        return service.creer(projetId, req);
    }

    @GetMapping("/projets/{projetId}/user-stories")
    public Page<StorySummary> lister(
            @PathVariable Long projetId,
            @RequestParam(required = false) Statut statut,
            @RequestParam(required = false) Long epicId,
            @RequestParam(required = false) Long sprintId,
            @RequestParam(defaultValue = "false") boolean sansSprint,
            @RequestParam(required = false) String q,
            @PageableDefault(size = 20, sort = "scorePriorite", direction = Sort.Direction.DESC)
            Pageable pageable) {
        return service.lister(projetId, statut, epicId, sprintId, sansSprint, q, pageable);
    }

    // Actions on one story use its own path
    @GetMapping("/user-stories/{id}")
    public StoryResponse consulter(@PathVariable Long id) {
        return service.consulter(id);
    }

    @PutMapping("/user-stories/{id}")
    public StoryResponse modifier(@PathVariable Long id,
                                  @Valid @RequestBody StoryUpdateRequest req) {
        return service.modifier(id, req);
    }

    @DeleteMapping("/user-stories/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable Long id) {
        service.supprimer(id);
    }

    @PatchMapping("/user-stories/{id}/statut")
    public StoryResponse changerStatut(@PathVariable Long id,
                                       @Valid @RequestBody StoryStatusRequest req) {
        return service.changerStatut(id, req);
    }

    @PatchMapping("/user-stories/{id}/estimation")
    public StoryResponse estimer(@PathVariable Long id,
                                 @Valid @RequestBody StoryEstimateRequest req) {
        return service.estimer(id, req);
    }
}