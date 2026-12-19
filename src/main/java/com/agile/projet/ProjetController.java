package com.agile.projet;

import com.agile.projet.dto.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/projets")
@RequiredArgsConstructor
public class ProjetController {

    private final ProjetService service;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProjetResponse creer(@Valid @RequestBody ProjetRequest req) {
        return service.creer(req);
    }

    // Mes projets, avec mon rôle dans chacun
    @GetMapping
    public Page<ProjetSummary> lister(
            @PageableDefault(size = 20, sort = "projet.nom", direction = Sort.Direction.ASC) Pageable pageable) {
        return service.lister(pageable);
    }

    @GetMapping("/{id}")
    public ProjetResponse consulter(@PathVariable Long id) {
        return service.consulter(id);
    }

    @PutMapping("/{id}")
    public ProjetResponse modifier(@PathVariable Long id, @Valid @RequestBody ProjetRequest req) {
        return service.modifier(id, req);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable Long id) {
        service.supprimer(id);
    }

    // ----- membres -----

    @GetMapping("/{id}/membres")
    public List<MembreResponse> listerMembres(@PathVariable Long id) {
        return service.listerMembres(id);
    }

    @PostMapping("/{id}/membres")
    @ResponseStatus(HttpStatus.CREATED)
    public ProjetResponse ajouterMembre(@PathVariable Long id, @Valid @RequestBody MembreRequest req) {
        return service.ajouterMembre(id, req);
    }

    @PutMapping("/{id}/membres/{utilisateurId}")
    public ProjetResponse changerRole(@PathVariable Long id, @PathVariable Long utilisateurId,
                                      @Valid @RequestBody RoleRequest req) {
        return service.changerRole(id, utilisateurId, req);
    }

    @DeleteMapping("/{id}/membres/{utilisateurId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void retirerMembre(@PathVariable Long id, @PathVariable Long utilisateurId) {
        service.retirerMembre(id, utilisateurId);
    }
}
