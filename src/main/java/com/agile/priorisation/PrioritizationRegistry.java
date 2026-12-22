package com.agile.priorisation;

import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

// Range les stratégies injectées par Spring par technique
@Component
public class PrioritizationRegistry {

    private final List<PrioritizationStrategy> strategies;
    private final Map<Technique, PrioritizationStrategy> parTechnique = new EnumMap<>(Technique.class);

    public PrioritizationRegistry(List<PrioritizationStrategy> strategies) {
        this.strategies = strategies;
    }

    // Fail fast : deux stratégies pour la même technique empêchent le démarrage
    @PostConstruct
    void init() {
        for (PrioritizationStrategy s : strategies) {
            if (parTechnique.putIfAbsent(s.technique(), s) != null) {
                throw new IllegalStateException("Deux stratégies pour la technique " + s.technique());
            }
        }
    }

    public PrioritizationStrategy pour(Technique technique) {
        PrioritizationStrategy s = parTechnique.get(technique);
        if (s == null) {
            throw new IllegalStateException("Aucune stratégie pour la technique " + technique);
        }
        return s;
    }
}
