package com.agile.epic;

import com.agile.epic.dto.EpicRequest;
import com.agile.epic.dto.EpicResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper
public interface EpicMapper {

    @Mapping(source = "backlog.id", target = "backlogId")
    EpicResponse toResponse(Epic e);

    // Mise à jour d'une entité existante (création et modification)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "backlog", ignore = true)
    @Mapping(target = "userStories", ignore = true)
    void mettreAJour(EpicRequest req, @MappingTarget Epic epic);
}
