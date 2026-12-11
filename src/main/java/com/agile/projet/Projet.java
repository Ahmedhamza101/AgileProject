package com.agile.projet;

import com.agile.auth.Role;
import com.agile.auth.Utilisateur;
import com.agile.common.ApiException;
import com.agile.sprint.Sprint;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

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

    /**
     * Membres du projet et leur rôle <b>dans ce projet</b> (D1, D22).
     * Table {@code projet_membre(projet_id, utilisateur_id, role)} : un seul rôle par utilisateur et par projet.
     * Modifiée uniquement via {@link #ajouterMembre} et {@link #retirerMembre}.
     */
    @ElementCollection
    @CollectionTable(name = "projet_membre", joinColumns = @JoinColumn(name = "projet_id"))
    @MapKeyJoinColumn(name = "utilisateur_id")
    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false)
    @Getter(AccessLevel.NONE)
    @Setter(AccessLevel.NONE)
    private Map<Utilisateur, Role> membres = new HashMap<>();

    @OneToOne(mappedBy = "projet", cascade = CascadeType.ALL, orphanRemoval = true)
    private ProductBacklog backlog;

    @OneToMany(mappedBy = "projet", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Sprint> sprints = new ArrayList<>();

    /** Vue en lecture seule des membres et de leur rôle. */
    public Map<Utilisateur, Role> getMembres() {
        return Collections.unmodifiableMap(membres);
    }

    /**
     * Ajoute un membre avec son rôle, ou change le rôle d'un membre existant.
     * Un projet a exactement un PRODUCT_OWNER (D22) : le créateur, ajouté en premier.
     */
    public void ajouterMembre(Utilisateur u, Role role) {
        Objects.requireNonNull(role, "role");
        Optional<Utilisateur> po = getProductOwner();
        boolean estLePo = po.isPresent() && memeUtilisateur(po.get(), u);
        if (role == Role.PRODUCT_OWNER && po.isPresent() && !estLePo) {
            throw ApiException.conflict("Le projet a déjà un Product Owner");
        }
        if (estLePo && role != Role.PRODUCT_OWNER) {
            throw ApiException.conflict("Le Product Owner ne peut pas changer de rôle dans son projet");
        }
        trouver(u).ifPresentOrElse(m -> membres.put(m, role), () -> membres.put(u, role));
    }

    public void retirerMembre(Utilisateur u) {
        if (roleDe(u).orElse(null) == Role.PRODUCT_OWNER) {
            throw ApiException.conflict("Le Product Owner ne peut pas être retiré de son projet");
        }
        trouver(u).ifPresent(membres::remove);
    }

    /** Rôle de l'utilisateur dans ce projet, vide s'il n'est pas membre. */
    public Optional<Role> roleDe(Utilisateur u) {
        return trouver(u).map(membres::get);
    }

    /** Vrai pour tout membre, PO compris (D21). */
    public boolean estMembre(Utilisateur u) {
        return trouver(u).isPresent();
    }

    public boolean aLeRole(Utilisateur u, Role role) {
        return roleDe(u).orElse(null) == role;
    }

    public Optional<Utilisateur> getProductOwner() {
        return membres.entrySet().stream()
                .filter(e -> e.getValue() == Role.PRODUCT_OWNER)
                .map(Map.Entry::getKey)
                .findFirst();
    }

    /** Recherche par id : les clés de la map sont des entités sans equals/hashCode. */
    private Optional<Utilisateur> trouver(Utilisateur u) {
        return membres.keySet().stream().filter(m -> memeUtilisateur(m, u)).findFirst();
    }

    private static boolean memeUtilisateur(Utilisateur a, Utilisateur b) {
        return a == b || (a.getId() != null && Objects.equals(a.getId(), b.getId()));
    }
}
