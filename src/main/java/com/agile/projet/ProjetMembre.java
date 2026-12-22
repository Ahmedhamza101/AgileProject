package com.agile.projet;

import com.agile.auth.Role;
import com.agile.auth.Utilisateur;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

// Lien entre un projet et un utilisateur, avec son rôle dans ce projet
@Entity
@Table(name = "projet_membre",
        uniqueConstraints = @UniqueConstraint(columnNames = {"projet_id", "utilisateur_id"}),
        indexes = @Index(name = "idx_membre_utilisateur", columnList = "utilisateur_id"))
@Getter
@Setter
@NoArgsConstructor
public class ProjetMembre {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "projet_id")
    private Projet projet;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "utilisateur_id")
    private Utilisateur utilisateur;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    @Column(nullable = false)
    private LocalDate ajouteLe;

    public ProjetMembre(Projet projet, Utilisateur utilisateur, Role role) {
        this.projet = projet;
        this.utilisateur = utilisateur;
        this.role = role;
        this.ajouteLe = LocalDate.now();
    }
}
