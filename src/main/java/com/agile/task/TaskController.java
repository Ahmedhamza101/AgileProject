package com.agile.task;

import com.agile.auth.SecurityUtils;
import com.agile.task.dto.TaskAssignRequest;
import com.agile.task.dto.TaskCreateRequest;
import com.agile.task.dto.TaskResponse;
import com.agile.task.dto.TaskStatusRequest;
import com.agile.task.dto.TaskUpdateRequest;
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
public class TaskController {

    private final TaskService service;
    private final SecurityUtils securityUtils;

    @PostMapping("/user-stories/{userStoryId}/tasks")
    @ResponseStatus(HttpStatus.CREATED)
    public TaskResponse creer(@PathVariable Long userStoryId,
                              @Valid @RequestBody TaskCreateRequest req) {
        return service.creer(userStoryId, req);
    }

    @GetMapping("/user-stories/{userStoryId}/tasks")
    public List<TaskResponse> lister(@PathVariable Long userStoryId) {
        return service.lister(userStoryId);
    }

    // The connected user comes from the JWT, never from the URL
    @GetMapping("/tasks/mes-taches")
    public List<TaskResponse> mesTaches() {
        return service.mesTaches(securityUtils.utilisateurCourant().getId());
    }

    @PutMapping("/tasks/{id}")
    public TaskResponse modifier(@PathVariable Long id,
                                 @Valid @RequestBody TaskUpdateRequest req) {
        return service.modifier(id, req);
    }

    @DeleteMapping("/tasks/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable Long id) {
        service.supprimer(id);
    }

    @PatchMapping("/tasks/{id}/assignation")
    public TaskResponse assigner(@PathVariable Long id,
                                 @Valid @RequestBody TaskAssignRequest req) {
        return service.assigner(id, req);
    }

    @PatchMapping("/tasks/{id}/statut")
    public TaskResponse changerStatut(@PathVariable Long id,
                                      @Valid @RequestBody TaskStatusRequest req) {
        return service.changerStatut(id, req);
    }
}