package com.agile.priorisation;

import com.agile.auth.Role;
import com.agile.common.ApiException;
import com.agile.projet.ProductBacklog;
import com.agile.projet.Projet;
import com.agile.projet.ProjetAccessService;
import com.agile.userstory.UserStory;
import com.agile.userstory.UserStoryMapper;
import com.agile.userstory.UserStoryRepository;
import com.agile.userstory.dto.StorySummary;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PriorisationServiceTest {

    @Mock
    private PrioritizationRegistry registry;
    @Mock
    private ProjetAccessService access;
    @Mock
    private UserStoryRepository userStoryRepository;
    @Mock
    private UserStoryMapper mapper;
    @Mock
    private FacteursMapper facteursMapper;

    @InjectMocks
    private PriorisationServiceImpl service;

    private UserStory story(String titre, int points) {
        UserStory us = new UserStory();
        us.setTitre(titre);
        us.setStoryPoints(points);
        return us;
    }

    @Test
    void prioriserUtiliseLaStrategieDemandeeEtTrieParScore() {
        UserStory petite = story("petite", 1);
        UserStory grosse = story("grosse", 13);
        ProductBacklog backlog = new ProductBacklog();
        backlog.getUserStories().addAll(List.of(grosse, petite));
        Projet projet = new Projet();
        projet.setBacklog(backlog);
        when(access.verifierRole(7L, Role.PRODUCT_OWNER)).thenReturn(projet);
        // Stratégie simulée : score = 1 / story points
        PrioritizationStrategy strategie = mock(PrioritizationStrategy.class);
        when(strategie.score(any())).thenAnswer(inv -> 1.0 / inv.<UserStory>getArgument(0).getStoryPoints());
        when(registry.pour(Technique.WSJF)).thenReturn(strategie);
        when(mapper.toSummary(any())).thenAnswer(inv -> resume(inv.getArgument(0)));

        List<StorySummary> resultat = service.prioriser(7L, Technique.WSJF);

        assertThat(resultat).extracting(StorySummary::titre).containsExactly("petite", "grosse");
        assertThat(petite.getScorePriorite()).isEqualTo(1.0);
        verify(registry).pour(Technique.WSJF);
    }

    @Test
    void prioriserEstRefuseSiLeRoleNeConvientPas() {
        when(access.verifierRole(7L, Role.PRODUCT_OWNER)).thenThrow(ApiException.forbidden("Rôle insuffisant"));

        assertThatThrownBy(() -> service.prioriser(7L, Technique.MOSCOW)).isInstanceOf(ApiException.class);
        verifyNoInteractions(registry);
    }

    @Test
    void saisirFacteursIntrouvable() {
        when(userStoryRepository.findByIdAvecBacklog(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.saisirFacteurs(99L, null)).isInstanceOf(ApiException.class);
        verifyNoInteractions(access, facteursMapper);
    }

    private static StorySummary resume(UserStory us) {
        return new StorySummary(null, us.getTitre(), us.getStatut(), us.getStoryPoints(), us.getScorePriorite(), null, null);
    }
}
