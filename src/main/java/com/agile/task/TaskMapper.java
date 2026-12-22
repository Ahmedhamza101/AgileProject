package com.agile.task;

import com.agile.task.dto.TaskResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper
public interface TaskMapper {

    @Mapping(source = "userStory.id", target = "userStoryId")
    @Mapping(source = "userStory.titre", target = "userStoryTitre")
    @Mapping(source = "assigne.id", target = "assigneId")
    @Mapping(source = "assigne.nomComplet", target = "assigneNom")
    TaskResponse toResponse(Task task);
}