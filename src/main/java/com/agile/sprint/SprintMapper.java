package com.agile.sprint;

import com.agile.sprint.dto.SprintResponse;
import com.agile.sprint.dto.SprintSummary;
import com.agile.userstory.UserStoryMapper;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

// "uses" lets MapStruct reuse UserStoryMapper.toSummary for the stories inside a sprint
@Mapper(uses = UserStoryMapper.class)
public interface SprintMapper {

    @Mapping(source = "projet.id", target = "projetId")
    SprintResponse toResponse(Sprint sprint);

    SprintSummary toSummary(Sprint sprint);
}