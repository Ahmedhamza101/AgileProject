package com.agile.epic;

import com.agile.epic.dto.EpicResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper
public interface EpicMapper {

    @Mapping(source = "backlog.id", target = "backlogId")
    EpicResponse toResponse(Epic e);
}
