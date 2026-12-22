package com.agile.sprint;

import com.agile.auth.Role;
import com.agile.common.ApiException;
import com.agile.projet.Projet;
import com.agile.projet.ProjetAccessService;
import com.agile.sprint.dto.SprintCreateRequest;
import com.agile.sprint.dto.SprintResponse;
import com.agile.sprint.dto.SprintSummary;
import com.agile.userstory.UserStory;
import com.agile.userstory.UserStoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

@Service
@Transactional
@RequiredArgsConstructor
public class SprintServiceImpl implements SprintService {

    private final SprintRepository sprintRepository;
    private final UserStoryRepository userStoryRepository;
    private final SprintMapper mapper;
    private final ProjetAccessService access;

    @Override
    public SprintResponse creer(Long projetId, SprintCreateRequest req) {
        Projet projet = access.verifierRole(projetId, Role.SCRUM_MASTER); // only the SM manages sprints
        verifierDates(projet, req.dateDebut(), req.dateFin(), -1L);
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
        access.verifierMembre(projetId);
        return sprintRepository.findByProjetIdOrderByDateDebutAsc(projetId)
                .stream().map(mapper::toSummary).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public SprintResponse consulter(Long id) {
        Sprint s = charger(id);
        access.verifierMembre(s.getProjet().getId());
        return mapper.toResponse(s);
    }

    @Override
    public SprintResponse modifier(Long id, SprintCreateRequest req) {
        Sprint s = charger(id);
        Projet projet = access.verifierRole(s.getProjet().getId(), Role.SCRUM_MASTER);
        if (s.getStatut() != StatutSprint.PLANNED) {
            throw ApiException.conflict("Seul un sprint PLANNED peut être modifié");
        }
        verifierDates(projet, req.dateDebut(), req.dateFin(), s.getId());
        s.setNom(req.nom());
        s.setObjectif(req.objectif());
        s.setDateDebut(req.dateDebut());
        s.setDateFin(req.dateFin());
        return mapper.toResponse(s);
    }

    @Override
    public void supprimer(Long id) {
        Sprint s = charger(id);
        access.verifierRole(s.getProjet().getId(), Role.SCRUM_MASTER);
        if (s.getStatut() != StatutSprint.PLANNED) {
            throw ApiException.conflict("Seul un sprint PLANNED peut être supprimé"); // D18
        }
        s.getUserStories().forEach(us -> us.setSprint(null)); // stories go back to the backlog
        sprintRepository.delete(s);
    }

    @Override
    public SprintResponse demarrer(Long id) {
        Sprint s = charger(id);
        access.verifierRole(s.getProjet().getId(), Role.SCRUM_MASTER);
        if (s.getStatut() == StatutSprint.PLANNED
                && sprintRepository.existsByProjetIdAndStatut(s.getProjet().getId(), StatutSprint.ACTIVE)) {
            throw ApiException.conflict("Un sprint est déjà actif dans ce projet"); // D8
        }
        s.demarrer(); // entity rule: only PLANNED can start
        return mapper.toResponse(s);
    }

    @Override
    public SprintResponse cloturer(Long id) {
        Sprint s = charger(id);
        access.verifierRole(s.getProjet().getId(), Role.SCRUM_MASTER);
        s.cloturer(); // entity rule: only ACTIVE; unfinished stories go back to the backlog (D9)
        return mapper.toResponse(s);
    }

    @Override
    public SprintResponse ajouterUserStory(Long sprintId, Long userStoryId) {
        Sprint s = charger(sprintId);
        access.verifierRole(s.getProjet().getId(), Role.SCRUM_MASTER);
        UserStory us = chargerUserStory(userStoryId);
        if (us.getSprint() != null && !Objects.equals(us.getSprint().getId(), s.getId())) {
            throw ApiException.conflict("La User Story est déjà dans un autre sprint");
        }
        s.ajouterUserStory(us); // entity rules: sprint not closed, same project (D19)
        return mapper.toResponse(s);
    }

    @Override
    public SprintResponse retirerUserStory(Long sprintId, Long userStoryId) {
        Sprint s = charger(sprintId);
        access.verifierRole(s.getProjet().getId(), Role.SCRUM_MASTER);
        UserStory us = chargerUserStory(userStoryId);
        if (us.getSprint() == null || !Objects.equals(us.getSprint().getId(), s.getId())) {
            throw ApiException.conflict("La User Story n'est pas dans ce sprint");
        }
        s.retirerUserStory(us);
        return mapper.toResponse(s);
    }

    // ----- helpers -----

    // D23: dates inside the project's dates, and no overlap with another sprint
    private void verifierDates(Projet projet, LocalDate debut, LocalDate fin, Long exclureId) {
        if (fin.isBefore(debut)) {
            throw ApiException.badRequest("La date de fin doit être après la date de début");
        }
        if (debut.isBefore(projet.getDateDebut())
                || (projet.getDateFin() != null && fin.isAfter(projet.getDateFin()))) {
            throw ApiException.badRequest("Les dates du sprint doivent être comprises dans celles du projet");
        }
        if (sprintRepository.existeChevauchement(projet.getId(), debut, fin, exclureId)) {
            throw ApiException.badRequest("Ce sprint chevauche un autre sprint du projet");
        }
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