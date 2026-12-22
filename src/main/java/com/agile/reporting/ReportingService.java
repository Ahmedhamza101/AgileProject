package com.agile.reporting;

import com.agile.reporting.dto.BurndownResponse;
import com.agile.reporting.dto.HistoriqueResponse;
import com.agile.reporting.dto.ProgressionResponse;
import com.agile.reporting.dto.ProjetDashboard;

import java.util.List;

public interface ReportingService {

    BurndownResponse burndown(Long sprintId);

    ProgressionResponse progression(Long sprintId);

    HistoriqueResponse historique(Long projetId);

    List<ProjetDashboard> dashboard();
}
