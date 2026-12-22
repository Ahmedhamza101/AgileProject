package com.agile.task;

import com.agile.auth.Utilisateur;
import com.agile.auth.UtilisateurRepository;
import com.agile.common.ApiException;
import com.agile.task.dto.TaskAssignRequest;
import com.agile.task.dto.TaskCreateRequest;
import com.agile.task.dto.TaskResponse;
import com.agile.task.dto.TaskStatusRequest;
import com.agile.task.dto.TaskUpdateRequest;
import com.agile.userstory.UserStory;
import com.agile.userstory.UserStoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
@RequiredArgsConstructor
public class TaskServiceImpl implements TaskService {

    private final TaskRepository taskRepository;
    private final UserStoryRepository userStoryRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final TaskMapper mapper;

    @Override
    public TaskResponse creer(Long userStoryId, TaskCreateRequest req) {
        UserStory us = userStoryRepository.findByIdAvecBacklog(userStoryId)
                .orElseThrow(() -> ApiException.notFound("User Story introuvable : " + userStoryId));
        Task t = new Task();
        t.setTitre(req.titre());
        t.setDescription(req.description());
        t.setEstimationHeures(req.estimationHeures());
        t.setUserStory(us); // status starts at TO_DO (entity default)
        Task saved = taskRepository.save(t);
        us.getTasks().add(saved); // keep the in-memory story consistent
        return mapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TaskResponse> lister(Long userStoryId) {
        return taskRepository.findByUserStoryIdOrderByIdAsc(userStoryId)
                .stream().map(mapper::toResponse).toList();
    }

    @Override
    public TaskResponse modifier(Long id, TaskUpdateRequest req) {
        Task t = charger(id);
        t.setTitre(req.titre());
        t.setDescription(req.description());
        t.setEstimationHeures(req.estimationHeures());
        return mapper.toResponse(t);
    }

    @Override
    public void supprimer(Long id) {
        Task t = charger(id);
        // orphanRemoval on UserStory.tasks deletes the row when the task leaves the list
        t.getUserStory().getTasks().remove(t);
    }

    @Override
    public TaskResponse assigner(Long id, TaskAssignRequest req) {
        Task t = charger(id);
        Utilisateur dev = utilisateurRepository.findById(req.utilisateurId())
                .orElseThrow(() -> ApiException.notFound("Utilisateur introuvable : " + req.utilisateurId()));
        t.assigner(dev); // entity rule: must be a DEVELOPER of the project
        return mapper.toResponse(t);
    }

    @Override
    public TaskResponse changerStatut(Long id, TaskStatusRequest req) {
        Task t = charger(id);
        t.changerStatut(req.statut()); // entity rule: reopening a task reopens a DONE story
        return mapper.toResponse(t);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TaskResponse> mesTaches(Long utilisateurId) {
        return taskRepository.findByAssigneIdOrderByIdDesc(utilisateurId)
                .stream().map(mapper::toResponse).toList();
    }

    private Task charger(Long id) {
        return taskRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("Tâche introuvable : " + id));
    }
}