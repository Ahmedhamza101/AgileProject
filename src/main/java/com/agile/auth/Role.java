package com.agile.auth;

/** Rôle d'un utilisateur <b>dans un projet</b> (D1) : il est porté par {@code Projet.membres}, pas par l'utilisateur. */
public enum Role {
    PRODUCT_OWNER,
    SCRUM_MASTER,
    DEVELOPER
}
