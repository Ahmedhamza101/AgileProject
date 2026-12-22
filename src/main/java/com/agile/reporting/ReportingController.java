package com.agile.reporting;

import com.agile.reporting.dto.BurndownResponse;
import com.agile.reporting.dto.HistoriqueResponse;
import com.agile.reporting.dto.ProgressionResponse;
import com.agile.reporting.dto.ProjetDashboard;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

// Statistiques : lecture seule, pour tout membre du projet
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ReportingController {

    private final ReportingService service;

    @GetMapping("/sprints/{id}/burndown")
    public BurndownResponse burndown(@PathVariable Long id) {
        return service.burndown(id);
    }

    @GetMapping("/sprints/{id}/progression")
    public ProgressionResponse progression(@PathVariable Long id) {
        return service.progression(id);
    }

    @GetMapping("/projets/{id}/sprints/historique")
    public HistoriqueResponse historique(@PathVariable Long id) {
        return service.historique(id);
    }

    @GetMapping("/me/dashboard")
    public List<ProjetDashboard> dashboard() {
        return service.dashboard();
    }
}
