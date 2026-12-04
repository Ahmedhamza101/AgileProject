package com.agile.sprint;

import com.agile.common.ApiException;
import com.agile.common.Statut;
import com.agile.task.Task;
import com.agile.userstory.UserStory;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Règles portées par les entités : D9, D14, D24. */
class RegleMetierEntitesTest {

    private UserStory usAvecTache(Task task) {
        UserStory us = new UserStory();
        task.setUserStory(us);
        us.getTasks().add(task);
        return us;
    }

    @Test
    void usNePassePasDoneSiUneTacheEstOuverte() {
        UserStory us = usAvecTache(new Task());

        assertThatThrownBy(() -> us.changerStatut(Statut.DONE)).isInstanceOf(ApiException.class);
        assertThat(us.getStatut()).isEqualTo(Statut.TO_DO);
    }

    @Test
    void rouvrirUneTacheRouvreLUs() {
        Task task = new Task();
        UserStory us = usAvecTache(task);
        task.changerStatut(Statut.DONE);
        us.changerStatut(Statut.DONE);
        assertThat(us.getTermineeLe()).isNotNull();

        task.changerStatut(Statut.IN_PROGRESS);

        assertThat(us.getStatut()).isEqualTo(Statut.IN_PROGRESS);
        assertThat(us.getTermineeLe()).isNull();
    }

    @Test
    void cloturerRenvoieLesUsNonTermineesAuBacklog() {
        Sprint sprint = new Sprint();
        UserStory finie = new UserStory();
        finie.changerStatut(Statut.DONE);
        UserStory enCours = new UserStory();
        for (UserStory us : new UserStory[]{finie, enCours}) {
            us.setSprint(sprint);
            sprint.getUserStories().add(us);
        }
        sprint.demarrer();

        sprint.cloturer();

        assertThat(sprint.getStatut()).isEqualTo(StatutSprint.CLOSED);
        assertThat(sprint.getUserStories()).containsExactly(finie);
        assertThat(enCours.getSprint()).isNull();
        assertThatThrownBy(sprint::cloturer).isInstanceOf(ApiException.class);
    }
}
