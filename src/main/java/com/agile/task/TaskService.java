package com.agile.task;

import com.agile.task.dto.TaskAssignRequest;
import com.agile.task.dto.TaskCreateRequest;
import com.agile.task.dto.TaskResponse;
import com.agile.task.dto.TaskStatusRequest;
import com.agile.task.dto.TaskUpdateRequest;

import java.util.List;

public interface TaskService {

    TaskResponse creer(Long userStoryId, TaskCreateRequest req);

    List<TaskResponse> lister(Long userStoryId);

    TaskResponse modifier(Long id, TaskUpdateRequest req);

    void supprimer(Long id);

    TaskResponse assigner(Long id, TaskAssignRequest req);

    TaskResponse changerStatut(Long id, TaskStatusRequest req);

    // The controller will pass the connected user's id (Ahmed's utilisateurCourant())
    List<TaskResponse> mesTaches(Long utilisateurId);
}