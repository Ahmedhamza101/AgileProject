package com.agile.sprint;

import com.agile.common.ApiException;
import com.agile.projet.Projet;
import com.agile.projet.ProjetRepository;
import com.agile.sprint.dto.*;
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
public class SprintServiceImpl implements SprintService {

    private final SprintRepository sprintRepository;
    private final ProjetRepository projetRepository;
    private final UserStoryRepository userStoryRepository;
    private final SprintMapper mapper;

    @Override
    public SprintResponse creer(Long projetId, SprintCreateRequest req) {
        if (req.dateFin().isBefore(req.dateDebut())) {
            throw ApiException.badRequest("La date de fin doit être après la date de début");
        }
        Projet projet = projetRepository.findById(projetId)
                .orElseThrow(() -> ApiException.notFound("Projet introuvable : " + projetId));
        Sprint s = new Sprint();
        s.setNom(req.nom());
        s.setObjectif(req.objectif());
        s.setDateDebut(req.dateDebut());
        s.setDateFin(req.dateFin());
        s.setProjet(projet); // status starts at PLANNED (entity default)
        return mapper.toResponse(sprintRepository.save(s));
    }

    @Override
    @Transactional(readOnly = true)
    public List<SprintSummary> lister(Long projetId) {
        return sprintRepository.findByProjetIdOrderByDateDebutAsc(projetId)
                .stream().map(mapper::toSummary).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public SprintResponse consulter(Long id) {
        return mapper.toResponse(charger(id));
    }

    @Override
    public SprintResponse demarrer(Long id) {
        Sprint s = charger(id);
        s.demarrer(); // entity rule: only PLANNED can start
        return mapper.toResponse(s);
    }

    @Override
    public SprintResponse cloturer(Long id) {
        Sprint s = charger(id);
        s.cloturer(); // entity rule: only ACTIVE; unfinished stories go back to the backlog
        return mapper.toResponse(s);
    }

    @Override
    public SprintResponse ajouterUserStory(Long sprintId, Long userStoryId) {
        Sprint s = charger(sprintId);
        UserStory us = chargerUserStory(userStoryId);
        if (us.getSprint() != null && !Objects.equals(us.getSprint().getId(), s.getId())) {
            throw ApiException.conflict("La User Story est déjà dans un autre sprint");
        }
        s.ajouterUserStory(us); // entity rules: sprint not closed, same project
        return mapper.toResponse(s);
    }

    @Override
    public SprintResponse retirerUserStory(Long sprintId, Long userStoryId) {
        Sprint s = charger(sprintId);
        UserStory us = chargerUserStory(userStoryId);
        if (us.getSprint() == null || !Objects.equals(us.getSprint().getId(), s.getId())) {
            throw ApiException.conflict("La User Story n'est pas dans ce sprint");
        }
        s.retirerUserStory(us);
        return mapper.toResponse(s);
    }

    private Sprint charger(Long id) {
        return sprintRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("Sprint introuvable : " + id));
    }

    private UserStory chargerUserStory(Long id) {
        return userStoryRepository.findByIdAvecBacklog(id)
                .orElseThrow(() -> ApiException.notFound("User Story introuvable : " + id));
    }
}