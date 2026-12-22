package com.agile.task;

import com.agile.auth.Role;
import com.agile.auth.SecurityUtils;
import com.agile.auth.Utilisateur;
import com.agile.auth.UtilisateurRepository;
import com.agile.common.ApiException;
import com.agile.common.Statut;
import com.agile.projet.Projet;
import com.agile.projet.ProjetAccessService;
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
import java.util.Objects;

@Service
@Transactional
@RequiredArgsConstructor
public class TaskServiceImpl implements TaskService {

    private final TaskRepository taskRepository;
    private final UserStoryRepository userStoryRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final TaskMapper mapper;
    private final ProjetAccessService access;
    private final SecurityUtils securityUtils;

    @Override
    public TaskResponse creer(Long userStoryId, TaskCreateRequest req) {
        UserStory us = chargerUserStory(userStoryId);
        access.verifierRole(projetDe(us), Role.SCRUM_MASTER, Role.DEVELOPER); // the team manages tasks
        Task t = new Task();
        t.setTitre(req.titre());
        t.setDescription(req.description());
        t.setEstimationHeures(req.estimationHeures());
        t.setUserStory(us); // status starts at TO_DO (entity default)
        Task saved = taskRepository.save(t);
        us.getTasks().add(saved); // keep the in-memory story consistent
        if (us.getStatut() == Statut.DONE) {
            us.changerStatut(Statut.IN_PROGRESS); // D24: a new task reopens a DONE story
        }
        return mapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TaskResponse> lister(Long userStoryId) {
        UserStory us = chargerUserStory(userStoryId);
        access.verifierRole(projetDe(us)); // any member
        return taskRepository.findByUserStoryIdOrderByIdAsc(userStoryId)
                .stream().map(mapper::toResponse).toList();
    }

    @Override
    public TaskResponse modifier(Long id, TaskUpdateRequest req) {
        Task t = charger(id);
        access.verifierRole(projetDe(t.getUserStory()), Role.SCRUM_MASTER, Role.DEVELOPER);
        t.setTitre(req.titre());
        t.setDescription(req.description());
        t.setEstimationHeures(req.estimationHeures());
        return mapper.toResponse(t);
    }

    @Override
    public void supprimer(Long id) {
        Task t = charger(id);
        access.verifierRole(projetDe(t.getUserStory()), Role.SCRUM_MASTER, Role.DEVELOPER);
        // orphanRemoval on UserStory.tasks deletes the row when the task leaves the list
        t.getUserStory().getTasks().remove(t);
    }

    @Override
    public TaskResponse assigner(Long id, TaskAssignRequest req) {
        Task t = charger(id);
        Projet projet = access.verifierRole(projetDe(t.getUserStory()), Role.SCRUM_MASTER, Role.DEVELOPER);
        Utilisateur dev = utilisateurRepository.findById(req.utilisateurId())
                .orElseThrow(() -> ApiException.notFound("Utilisateur introuvable : " + req.utilisateurId()));
        Utilisateur moi = securityUtils.utilisateurCourant();
        // D13: a DEV may only assign a task to himself; the SM may assign to any developer
        if (projet.aLeRole(moi, Role.DEVELOPER) && !Objects.equals(moi.getId(), dev.getId())) {
            throw ApiException.forbidden("Un développeur ne peut s'assigner une tâche qu'à lui-même");
        }
        t.assigner(dev); // entity rule: the assignee must be a DEVELOPER of the project
        return mapper.toResponse(t);
    }

    @Override
    public TaskResponse changerStatut(Long id, TaskStatusRequest req) {
        Task t = charger(id);
        access.verifierRole(projetDe(t.getUserStory()), Role.SCRUM_MASTER, Role.DEVELOPER);
        t.changerStatut(req.statut()); // entity rule: reopening a task reopens a DONE story (D24)
        return mapper.toResponse(t);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TaskResponse> mesTaches(Long utilisateurId) {
        return taskRepository.findByAssigneIdOrderByIdDesc(utilisateurId)
                .stream().map(mapper::toResponse).toList();
    }

    // ----- helpers -----

    private Long projetDe(UserStory us) {
        return us.getBacklog().getProjet().getId();
    }

    private UserStory chargerUserStory(Long id) {
        return userStoryRepository.findByIdAvecBacklog(id)
                .orElseThrow(() -> ApiException.notFound("User Story introuvable : " + id));
    }

    private Task charger(Long id) {
        return taskRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("Tâche introuvable : " + id));
    }
}