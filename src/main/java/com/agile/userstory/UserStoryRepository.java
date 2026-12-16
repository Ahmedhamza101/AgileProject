package com.agile.userstory;

import com.agile.common.Statut;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface UserStoryRepository extends JpaRepository<UserStory, Long> {

    // Filtered, sorted and paginated list of one backlog's user stories
    @Query("""
            SELECT us FROM UserStory us
            WHERE us.backlog.id = :backlogId
              AND (:statut IS NULL OR us.statut = :statut)
              AND (:epicId IS NULL OR us.epic.id = :epicId)
              AND (:sprintId IS NULL OR us.sprint.id = :sprintId)
              AND (:sansSprint = false OR us.sprint IS NULL)
              AND LOWER(us.titre) LIKE :recherche
            """)
    Page<UserStory> rechercher(@Param("backlogId") Long backlogId,
                               @Param("statut") Statut statut,
                               @Param("epicId") Long epicId,
                               @Param("sprintId") Long sprintId,
                               @Param("sansSprint") boolean sansSprint,
                               @Param("recherche") String recherche,
                               Pageable pageable);

    // Used by services to load a story together with its backlog (avoids lazy-loading surprises)
    @Query("SELECT us FROM UserStory us JOIN FETCH us.backlog WHERE us.id = :id")
    Optional<UserStory> findByIdAvecBacklog(@Param("id") Long id);
}