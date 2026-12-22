package com.agile.projet;

import com.agile.auth.Role;
import com.agile.auth.Utilisateur;
import com.agile.auth.UtilisateurRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

// Test de la couche repository seule : JPA + H2, sans services ni sécurité
@DataJpaTest
@ActiveProfiles("test")
class ProjetMembreRepositoryTest {

    @Autowired
    private TestEntityManager em;

    @Autowired
    private ProjetMembreRepository repository;

    @Autowired
    private UtilisateurRepository utilisateurRepository;

    private Utilisateur utilisateur(String email) {
        Utilisateur u = new Utilisateur();
        u.setNomComplet(email);
        u.setEmail(email);
        u.setMotDePasseHash("x");
        return em.persist(u);
    }

    private Projet projet(String nom, Utilisateur membre, Role role) {
        Projet p = new Projet();
        p.setNom(nom);
        p.setDateDebut(LocalDate.now());
        p.ajouterMembre(membre, role);
        return em.persist(p);
    }

    @Test
    void queryMethodsParUtilisateurEtParProjet() {
        Utilisateur alice = utilisateur("alice@test.ma");
        Utilisateur bob = utilisateur("bob@test.ma");
        projet("P1", alice, Role.PRODUCT_OWNER);
        projet("P2", alice, Role.DEVELOPER);
        projet("P3", bob, Role.PRODUCT_OWNER);
        em.flush();
        em.clear();

        var page = repository.findByUtilisateurId(alice.getId(), PageRequest.of(0, 10));
        assertThat(page.getTotalElements()).isEqualTo(2);
        assertThat(page.getContent()).extracting(m -> m.getProjet().getNom()).containsExactlyInAnyOrder("P1", "P2");

        assertThat(utilisateurRepository.existsByEmail("bob@test.ma")).isTrue();
        assertThat(utilisateurRepository.existsByEmail("inconnu@test.ma")).isFalse();
        assertThat(utilisateurRepository.findByEmail("alice@test.ma")).hasValueSatisfying(u -> assertThat(u.getId()).isEqualTo(alice.getId()));
    }
}
