package com.agile.priorisation;

import com.agile.userstory.UserStory;
import org.springframework.stereotype.Component;

import static com.agile.priorisation.PrioritizationStrategy.ouZero;

// WSJF = (valeurMetier + urgence + reductionRisque) / storyPoints ; sans estimation, score le plus bas (0)
@Component
public class WsjfStrategy implements PrioritizationStrategy {

    @Override
    public Technique technique() {
        return Technique.WSJF;
    }

    @Override
    public double score(UserStory us) {
        int points = ouZero(us.getStoryPoints());
        if (points == 0) return 0;
        int coutDuRetard = ouZero(us.getValeurMetier()) + ouZero(us.getUrgence()) + ouZero(us.getReductionRisque());
        return (double) coutDuRetard / points;
    }
}
