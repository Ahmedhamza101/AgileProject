package com.agile.priorisation;

import com.agile.userstory.UserStory;
import org.springframework.stereotype.Component;

import static com.agile.priorisation.PrioritizationStrategy.ouZero;

// MUST > SHOULD > COULD > WONT, puis départage par la valeur métier (1 à 10)
@Component
public class MoscowStrategy implements PrioritizationStrategy {

    @Override
    public Technique technique() {
        return Technique.MOSCOW;
    }

    @Override
    public double score(UserStory us) {
        int rang = us.getMoscow() == null ? 0 : switch (us.getMoscow()) {
            case MUST_HAVE -> 4;
            case SHOULD_HAVE -> 3;
            case COULD_HAVE -> 2;
            case WONT_HAVE -> 1;
        };
        // 100 par rang : la valeur métier (max 10) ne fait jamais passer une catégorie devant une autre
        return rang * 100 + ouZero(us.getValeurMetier());
    }
}
