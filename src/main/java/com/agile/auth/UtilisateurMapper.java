package com.agile.auth;

import com.agile.auth.dto.UtilisateurResponse;
import org.mapstruct.Mapper;

@Mapper
public interface UtilisateurMapper {

    UtilisateurResponse toResponse(Utilisateur u);
}
