package com.agile.epic;

import com.agile.projet.ProductBacklog;
import com.agile.userstory.UserStory;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class Epic {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String titre;

    @Column(length = 2000)
    private String description;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "backlog_id")
    private ProductBacklog backlog;

    /** Agrégation : pas de cascade, supprimer l'Epic délie ses US (D18). */
    @OneToMany(mappedBy = "epic")
    private List<UserStory> userStories = new ArrayList<>();

    @PreRemove
    void delierUserStories() {
        userStories.forEach(us -> us.setEpic(null));
    }
}
