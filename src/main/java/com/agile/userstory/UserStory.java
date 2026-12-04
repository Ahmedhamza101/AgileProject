package com.agile.userstory;

import com.agile.common.ApiException;
import com.agile.common.Statut;
import com.agile.epic.Epic;
import com.agile.projet.ProductBacklog;
import com.agile.sprint.Sprint;
import com.agile.task.Task;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "user_story")
@Getter
@Setter
@NoArgsConstructor
public class UserStory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String titre;

    @Column(length = 2000)
    private String description;

    @ElementCollection
    @CollectionTable(name = "user_story_critere", joinColumns = @JoinColumn(name = "user_story_id"))
    @OrderColumn(name = "position")
    @Column(name = "critere", nullable = false, length = 1000)
    private List<String> criteresAcceptation = new ArrayList<>();

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Statut statut = Statut.TO_DO;

    private Integer storyPoints;
    private Integer valeurMetier;
    private Integer urgence;
    private Integer reductionRisque;

    @Enumerated(EnumType.STRING)
    private MoSCoW moscow;

    private Double scorePriorite;

    /** Renseigné au passage à DONE, pour le burndown (D14). */
    private LocalDateTime termineeLe;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "backlog_id")
    private ProductBacklog backlog;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "epic_id")
    private Epic epic;

    /** Null : l'US est dans le backlog, hors sprint. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sprint_id")
    private Sprint sprint;

    @OneToMany(mappedBy = "userStory", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Task> tasks = new ArrayList<>();

    /** DONE seulement si toutes les tâches sont DONE (D24) ; tient {@code termineeLe} à jour (D14). */
    public void changerStatut(Statut s) {
        if (s == Statut.DONE && tasks.stream().anyMatch(t -> t.getStatut() != Statut.DONE)) {
            throw ApiException.conflict("Toutes les tâches doivent être DONE avant de terminer la User Story");
        }
        if (s == Statut.DONE && statut != Statut.DONE) {
            termineeLe = LocalDateTime.now();
        } else if (s != Statut.DONE) {
            termineeLe = null;
        }
        statut = s;
    }

    /** {@code null} délie l'US. L'Epic doit être du même backlog (D19). */
    public void lierEpic(Epic e) {
        if (e != null && !Objects.equals(e.getBacklog().getId(), backlog.getId())) {
            throw ApiException.conflict("L'Epic appartient à un autre backlog");
        }
        epic = e;
    }
}
