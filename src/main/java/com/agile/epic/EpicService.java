package com.agile.epic;

import com.agile.auth.Role;
import com.agile.common.ApiException;
import com.agile.epic.dto.EpicRequest;
import com.agile.epic.dto.EpicResponse;
import com.agile.projet.Projet;
import com.agile.projet.ProjetAccessService;
import com.agile.userstory.UserStoryMapper;
import com.agile.userstory.dto.StorySummary;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
@RequiredArgsConstructor
public class EpicService {

    private final EpicRepository epicRepository;
    private final ProjetAccessService access;
    private final EpicMapper mapper;
    private final UserStoryMapper userStoryMapper;

    // Gestion des epics : Product Owner du projet seulement
    public EpicResponse creer(Long projetId, EpicRequest req) {
        Projet projet = access.verifierRole(projetId, Role.PRODUCT_OWNER);
        Epic epic = new Epic();
        epic.setBacklog(projet.getBacklog());
        remplir(epic, req);
        return mapper.toResponse(epicRepository.save(epic));
    }

    public EpicResponse modifier(Long id, EpicRequest req) {
        Epic epic = chargerPour(id, Role.PRODUCT_OWNER);
        remplir(epic, req);
        return mapper.toResponse(epic);
    }

    // Les user stories de l'epic ne sont pas supprimées : elles sont déliées (voir Epic.delierUserStories)
    public void supprimer(Long id) {
        epicRepository.delete(chargerPour(id, Role.PRODUCT_OWNER));
    }

    // Lecture : tout membre du projet
    @Transactional(readOnly = true)
    public List<EpicResponse> lister(Long projetId) {
        access.verifierMembre(projetId);
        return epicRepository.findByBacklogProjetIdOrderByIdAsc(projetId).stream().map(mapper::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public EpicResponse consulter(Long id) {
        return mapper.toResponse(chargerPour(id));
    }

    @Transactional(readOnly = true)
    public List<StorySummary> userStories(Long id) {
        return chargerPour(id).getUserStories().stream().map(userStoryMapper::toSummary).toList();
    }

    // ----- helpers -----

    // Charge l'epic puis vérifie le rôle dans son projet (sans rôle donné : tout membre)
    private Epic chargerPour(Long id, Role... roles) {
        Epic epic = epicRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("Epic introuvable : " + id));
        access.verifierRole(epic.getBacklog().getProjet().getId(), roles);
        return epic;
    }

    private void remplir(Epic epic, EpicRequest req) {
        epic.setTitre(req.titre().trim());
        epic.setDescription(req.description());
    }
}
