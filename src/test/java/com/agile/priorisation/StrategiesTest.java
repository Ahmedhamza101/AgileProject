package com.agile.priorisation;

import com.agile.userstory.MoSCoW;
import com.agile.userstory.UserStory;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.within;

// Tests unitaires purs des formules de priorisation
class StrategiesTest {

    private static UserStory us(Integer points, Integer valeur, Integer urgence, Integer risque, MoSCoW moscow) {
        UserStory us = new UserStory();
        us.setStoryPoints(points);
        us.setValeurMetier(valeur);
        us.setUrgence(urgence);
        us.setReductionRisque(risque);
        us.setMoscow(moscow);
        return us;
    }

    private final MoscowStrategy moscow = new MoscowStrategy();
    private final ValeurEffortStrategy valeurEffort = new ValeurEffortStrategy();
    private final WsjfStrategy wsjf = new WsjfStrategy();

    @Test
    void moscowRangeParCategoriePuisParValeur() {
        double mustFaible = moscow.score(us(null, 1, null, null, MoSCoW.MUST_HAVE));
        double shouldFort = moscow.score(us(null, 10, null, null, MoSCoW.SHOULD_HAVE));
        double shouldFaible = moscow.score(us(null, 2, null, null, MoSCoW.SHOULD_HAVE));
        double wont = moscow.score(us(null, 10, null, null, MoSCoW.WONT_HAVE));
        double sansCategorie = moscow.score(us(null, 10, null, null, null));

        assertThat(mustFaible).isGreaterThan(shouldFort);
        assertThat(shouldFort).isGreaterThan(shouldFaible);
        assertThat(wont).isGreaterThan(sansCategorie);
    }

    @Test
    void valeurEffort() {
        assertThat(valeurEffort.score(us(4, 8, null, null, null))).isEqualTo(2.0);
        assertThat(valeurEffort.score(us(3, 1, null, null, null))).isCloseTo(0.333, within(0.001));
    }

    @Test
    void wsjf() {
        // (8 + 5 + 2) / 5 = 3
        assertThat(wsjf.score(us(5, 8, 5, 2, null))).isEqualTo(3.0);
        // facteur manquant compté comme 0 : (6 + 0 + 0) / 2 = 3
        assertThat(wsjf.score(us(2, 6, null, null, null))).isEqualTo(3.0);
    }

    @Test
    void sansStoryPointsLeScoreEstLePlusBasSansPlanter() {
        assertThat(valeurEffort.score(us(null, 10, null, null, null))).isZero();
        assertThat(wsjf.score(us(null, 10, 10, 10, null))).isZero();
        assertThat(wsjf.score(us(0, 10, 10, 10, null))).isZero();
        assertThat(wsjf.score(us(21, 1, null, null, null))).isPositive();
    }

    @Test
    void egaliteDonneLeMemeScore() {
        assertThat(wsjf.score(us(2, 4, 2, 2, null))).isEqualTo(wsjf.score(us(4, 8, 4, 4, null)));
    }

    @Test
    void leRegistreTrouveChaqueTechniqueEtRefuseLesDoublons() {
        PrioritizationRegistry registry = new PrioritizationRegistry(List.of(moscow, valeurEffort, wsjf));
        registry.init();
        assertThat(registry.pour(Technique.WSJF)).isSameAs(wsjf);
        assertThat(registry.pour(Technique.MOSCOW)).isSameAs(moscow);

        PrioritizationRegistry doublon = new PrioritizationRegistry(List.of(wsjf, new WsjfStrategy()));
        assertThatThrownBy(doublon::init).isInstanceOf(IllegalStateException.class);
    }
}
