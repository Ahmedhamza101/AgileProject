package com.agile.priorisation;

import com.agile.userstory.UserStory;
import org.springframework.stereotype.Component;

import static com.agile.priorisation.PrioritizationStrategy.ouZero;

// valeurMetier / storyPoints ; sans estimation, score le plus bas (0)
@Component
public class ValeurEffortStrategy implements PrioritizationStrategy {

    @Override
    public Technique technique() {
        return Technique.VALEUR_EFFORT;
    }

    @Override
    public double score(UserStory us) {
        int points = ouZero(us.getStoryPoints());
        return points == 0 ? 0 : (double) ouZero(us.getValeurMetier()) / points;
    }
}
