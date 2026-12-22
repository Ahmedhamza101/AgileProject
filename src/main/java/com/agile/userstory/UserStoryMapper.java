package com.agile.userstory;

import com.agile.task.TaskMapper;
import com.agile.userstory.dto.StoryResponse;
import com.agile.userstory.dto.StorySummary;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

// "uses" lets MapStruct reuse TaskMapper for the tasks inside the story detail
@Mapper(uses = TaskMapper.class)
public interface UserStoryMapper {

    @Mapping(source = "backlog.id", target = "backlogId")
    @Mapping(source = "epic.id", target = "epicId")
    @Mapping(source = "epic.titre", target = "epicTitre")
    @Mapping(source = "sprint.id", target = "sprintId")
    StoryResponse toResponse(UserStory us);

    @Mapping(source = "epic.titre", target = "epicTitre")
    @Mapping(source = "sprint.id", target = "sprintId")
    StorySummary toSummary(UserStory us);
}