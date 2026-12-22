package com.agile.auth;

import com.agile.auth.dto.ConnexionRequest;
import com.agile.auth.dto.InscriptionRequest;
import com.agile.auth.dto.TokenResponse;
import com.agile.auth.dto.UtilisateurResponse;

// Le controller dépend de cette interface, pas de l'implémentation (DIP)
public interface AuthService {

    UtilisateurResponse inscrire(InscriptionRequest req);

    TokenResponse connecter(ConnexionRequest req);
}
