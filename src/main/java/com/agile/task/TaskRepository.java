package com.agile.task;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TaskRepository extends JpaRepository<Task, Long> {

    // WHERE userStory.id = ? ORDER BY id ASC
    List<Task> findByUserStoryIdOrderByIdAsc(Long userStoryId);

    // WHERE assigne.id = ? ORDER BY id DESC ("my tasks")
    List<Task> findByAssigneIdOrderByIdDesc(Long utilisateurId);
}