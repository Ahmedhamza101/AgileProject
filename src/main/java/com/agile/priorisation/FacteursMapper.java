package com.agile.priorisation;

import com.agile.priorisation.dto.FacteursRequest;
import com.agile.userstory.UserStory;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;

// Mise à jour partielle (PATCH) : un facteur absent de la requête garde sa valeur actuelle
@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface FacteursMapper {

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void appliquer(FacteursRequest req, @MappingTarget UserStory us);
}
