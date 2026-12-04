package com.agile.task;

import com.agile.auth.Role;
import com.agile.auth.Utilisateur;
import com.agile.common.ApiException;
import com.agile.common.Statut;
import com.agile.userstory.UserStory;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class Task {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String titre;

    @Column(length = 2000)
    private String description;

    private Integer estimationHeures;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Statut statut = Statut.TO_DO;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_story_id")
    private UserStory userStory;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigne_id")
    private Utilisateur assigne;

    /** Rouvrir une tâche d'une US DONE fait repasser l'US à IN_PROGRESS (D24). */
    public void changerStatut(Statut s) {
        statut = s;
        if (s != Statut.DONE && userStory.getStatut() == Statut.DONE) {
            userStory.changerStatut(Statut.IN_PROGRESS);
        }
    }

    /** L'assigné est un DEV membre du projet (D13). */
    public void assigner(Utilisateur dev) {
        if (dev.getRole() != Role.DEVELOPER
                || !userStory.getBacklog().getProjet().estMembre(dev)) {
            throw ApiException.conflict("La tâche doit être assignée à un développeur membre du projet");
        }
        assigne = dev;
    }
}
