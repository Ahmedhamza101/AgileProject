package com.agile.projet;

import com.agile.auth.Role;
import com.agile.auth.Utilisateur;
import com.agile.common.ApiException;
import com.agile.task.Task;
import com.agile.userstory.UserStory;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

// Tests des rôles dans un projet
class RoleParProjetTest {

    private static Utilisateur utilisateur(long id) {
        Utilisateur u = new Utilisateur();
        u.setId(id);
        return u;
    }

    private static Projet projetAvecPo(Utilisateur po) {
        Projet p = new Projet();
        p.ajouterMembre(po, Role.PRODUCT_OWNER);
        return p;
    }

    @Test
    void unMemeUtilisateurPeutAvoirUnRoleDifferentSelonLeProjet() {
        Utilisateur ali = utilisateur(1);
        Projet a = projetAvecPo(ali);
        Projet b = projetAvecPo(utilisateur(2));
        b.ajouterMembre(ali, Role.DEVELOPER);

        assertThat(a.roleDe(ali)).contains(Role.PRODUCT_OWNER);
        assertThat(b.roleDe(ali)).contains(Role.DEVELOPER);
        assertThat(new Projet().roleDe(ali)).isEmpty();
    }

    @Test
    void unSeulProductOwnerParProjet() {
        Utilisateur po = utilisateur(1);
        Projet p = projetAvecPo(po);

        assertThatThrownBy(() -> p.ajouterMembre(utilisateur(2), Role.PRODUCT_OWNER)).isInstanceOf(ApiException.class);
        assertThatThrownBy(() -> p.ajouterMembre(po, Role.DEVELOPER)).isInstanceOf(ApiException.class);
        assertThatThrownBy(() -> p.retirerMembre(po)).isInstanceOf(ApiException.class);
        assertThat(p.getProductOwner()).contains(po);
    }

    @Test
    void changerLeRoleDunMembreEtLeRetirer() {
        Projet p = projetAvecPo(utilisateur(1));
        Utilisateur u = utilisateur(2);
        p.ajouterMembre(u, Role.DEVELOPER);

        p.ajouterMembre(utilisateur(2), Role.SCRUM_MASTER);
        assertThat(p.getMembres()).hasSize(2);
        assertThat(p.roleDe(u)).contains(Role.SCRUM_MASTER);

        p.retirerMembre(u);
        assertThat(p.estMembre(u)).isFalse();
    }

    @Test
    void ajouterUnMembreCreeUnLienProjetMembre() {
        Projet p = projetAvecPo(utilisateur(1));
        Utilisateur dev = utilisateur(2);
        p.ajouterMembre(dev, Role.DEVELOPER);

        ProjetMembre lien = p.getMembres().get(1);
        assertThat(lien.getProjet()).isSameAs(p);
        assertThat(lien.getUtilisateur()).isSameAs(dev);
        assertThat(lien.getRole()).isEqualTo(Role.DEVELOPER);
        assertThat(lien.getAjouteLe()).isEqualTo(LocalDate.now());
    }

    @Test
    void uneTacheNestAssigneeQuaUnDeveloppeurDuProjet() {
        Projet p = projetAvecPo(utilisateur(1));
        Utilisateur dev = utilisateur(2);
        Utilisateur sm = utilisateur(3);
        p.ajouterMembre(dev, Role.DEVELOPER);
        p.ajouterMembre(sm, Role.SCRUM_MASTER);
        ProductBacklog backlog = new ProductBacklog();
        backlog.setProjet(p);
        UserStory us = new UserStory();
        us.setBacklog(backlog);
        Task t = new Task();
        t.setUserStory(us);

        t.assigner(dev);
        assertThat(t.getAssigne()).isSameAs(dev);
        assertThatThrownBy(() -> t.assigner(sm)).isInstanceOf(ApiException.class);
        assertThatThrownBy(() -> t.assigner(utilisateur(4))).isInstanceOf(ApiException.class);
    }
}
