package com.agile.sprint;

import com.agile.common.ApiException;
import com.agile.common.Statut;
import com.agile.projet.Projet;
import com.agile.userstory.UserStory;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Entity
@Table(indexes = @Index(name = "idx_sprint_projet_statut", columnList = "projet_id, statut"))
@Getter
@Setter
@NoArgsConstructor
public class Sprint {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nom;

    @Column(length = 2000)
    private String objectif;

    @Column(nullable = false)
    private LocalDate dateDebut;

    @Column(nullable = false)
    private LocalDate dateFin;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatutSprint statut = StatutSprint.PLANNED;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "projet_id")
    private Projet projet;

    // Une US peut exister sans sprint
    @OneToMany(mappedBy = "sprint")
    private List<UserStory> userStories = new ArrayList<>();

    public void demarrer() {
        if (statut != StatutSprint.PLANNED) {
            throw ApiException.conflict("Seul un sprint PLANNED peut démarrer");
        }
        statut = StatutSprint.ACTIVE;
    }

    // Les US non terminées retournent au backlog
    public void cloturer() {
        if (statut != StatutSprint.ACTIVE) {
            throw ApiException.conflict("Seul un sprint ACTIVE peut être clôturé");
        }
        userStories.removeIf(us -> {
            boolean retour = us.getStatut() != Statut.DONE;
            if (retour) {
                us.setSprint(null);
            }
            return retour;
        });
        statut = StatutSprint.CLOSED;
    }

    // Le sprint ne doit pas être clôturé et l'US doit être du même projet
    public void ajouterUserStory(UserStory us) {
        if (statut == StatutSprint.CLOSED) {
            throw ApiException.conflict("Impossible de modifier un sprint clôturé");
        }
        if (!Objects.equals(us.getBacklog().getProjet().getId(), projet.getId())) {
            throw ApiException.conflict("La User Story appartient à un autre projet");
        }
        us.setSprint(this);
        if (!userStories.contains(us)) {
            userStories.add(us);
        }
    }

    public void retirerUserStory(UserStory us) {
        if (statut == StatutSprint.CLOSED) {
            throw ApiException.conflict("Impossible de modifier un sprint clôturé");
        }
        us.setSprint(null);
        userStories.remove(us);
    }
}
