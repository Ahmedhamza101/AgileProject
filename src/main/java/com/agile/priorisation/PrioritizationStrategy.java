package com.agile.priorisation;

import com.agile.userstory.UserStory;

// Patron Strategy : une implémentation par technique. Ajouter une technique = ajouter un @Component.
public interface PrioritizationStrategy {

    Technique technique();

    // Plus le score est grand, plus la user story est prioritaire
    double score(UserStory us);

    static int ouZero(Integer valeur) {
        return valeur == null ? 0 : valeur;
    }
}
