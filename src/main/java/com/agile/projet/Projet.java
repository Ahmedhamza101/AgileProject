package com.agile.projet;

import com.agile.auth.Role;
import com.agile.auth.Utilisateur;
import com.agile.common.ApiException;
import com.agile.sprint.Sprint;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class Projet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nom;

    @Column(length = 2000)
    private String description;

    @Column(nullable = false)
    private LocalDate dateDebut;

    /** Facultative (D23). */
    private LocalDate dateFin;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_id")
    private Utilisateur owner;

    @ManyToMany
    @JoinTable(name = "projet_membre",
            joinColumns = @JoinColumn(name = "projet_id"),
            inverseJoinColumns = @JoinColumn(name = "utilisateur_id"))
    private Set<Utilisateur> membres = new HashSet<>();

    @OneToOne(mappedBy = "projet", cascade = CascadeType.ALL, orphanRemoval = true)
    private ProductBacklog backlog;

    @OneToMany(mappedBy = "projet", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Sprint> sprints = new ArrayList<>();

    /** Seuls des SM et des DEV peuvent être membres (D22). */
    public void ajouterMembre(Utilisateur u) {
        if (u.getRole() == Role.PRODUCT_OWNER) {
            throw ApiException.conflict("Seuls des Scrum Masters et des développeurs peuvent être membres");
        }
        membres.add(u);
    }

    public void retirerMembre(Utilisateur u) {
        membres.removeIf(m -> Objects.equals(m.getId(), u.getId()));
    }

    /** Vrai pour l'owner et pour les membres (D21). */
    public boolean estMembre(Utilisateur u) {
        return Objects.equals(owner.getId(), u.getId())
                || membres.stream().anyMatch(m -> Objects.equals(m.getId(), u.getId()));
    }
}
