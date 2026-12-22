# Scénario Postman

La collection `Agile-Backend.postman_collection.json` rejoue tout le projet dans l'ordre (79 requêtes). Chaque requête a un script de test.

## Lancer la démo

1. Démarrer Docker, puis la base PostgreSQL (à la racine du projet) :
   ```
   docker compose up -d
   ```
2. Démarrer l'application (profil `dev` par défaut, port 8080) :
   ```
   mvnw spring-boot:run
   ```
3. Dans Postman : **Import** → choisir `Agile-Backend.postman_collection.json`.
4. Clic droit sur la collection → **Run collection** → **Run**. Toutes les requêtes passent au vert.

On peut relancer le scénario autant de fois qu'on veut : les emails changent à chaque lancement, il n'est pas nécessaire de vider la base.

## Le scénario

| Dossier | Ce qu'on montre |
|---|---|
| 1. Authentification | Inscription de 3 comptes (Product Owner, Développeur, externe), email en double (409), email invalide (400), connexion et jeton JWT, mauvais mot de passe (401), `/api/me` sans jeton (401) et avec jeton |
| 2. Projets et membres | Création (le créateur devient Product Owner, le backlog est créé), dates invalides (400), ajout du Développeur, second Product Owner refusé (409), « mes projets » avec le rôle, externe refusé (403), Développeur qui veut modifier (403), modification par le Product Owner |
| 3. Epics | Création par le Product Owner, refus pour le Développeur (403), liste |
| 4. User stories | 3 stories avec critères d'acceptation, estimation en points, estimation hors Fibonacci (400), recherche, stories d'un epic |
| 5. Priorisation | Facteurs de valeur, facteur hors limites (400), Développeur refusé (403), calcul WSJF et MoSCoW avec vérification de l'ordre, backlog trié par priorité |
| 6. Statut | Story en cours puis terminée (date de fin enregistrée) |
| 7. Sprints | Création du Scrum Master et ajout au projet, création d'un sprint (Développeur refusé en 403), dates hors projet et chevauchement (400), ajout de stories, démarrage, un seul sprint actif (409), consultation |
| 8. Tâches | Création d'une tâche, non-membre refusé (403), assignation (seul un développeur du projet : 409 sinon), changement de statut, « mes tâches », story non terminable avec une tâche ouverte (409), détail de la story avec ses tâches |
| 9. Statistiques et clôture | Progression et burndown du sprint, clôture (les stories non terminées retournent au backlog), historique et vélocité, suppression d'un sprint PLANNED seulement |
| 10. Suppressions | Suppression de l'epic (la story reste, sans epic), retrait du Développeur (il perd l'accès), suppression du projet (404 ensuite) |

## Les scripts

- Après chaque connexion, le script enregistre le jeton dans une variable (`tokenPO`, `tokenDev`, `tokenExterne`) ; les requêtes suivantes l'envoient dans l'en-tête `Authorization: Bearer ...`.
- Après chaque création, le script enregistre l'id (`projetId`, `epicId`, `us1`…) pour les requêtes suivantes.
- Chaque requête vérifie le code HTTP attendu, et souvent le contenu de la réponse (rôle, ordre de priorité, absence du mot de passe…).
- L'adresse du serveur est dans la variable de collection `baseUrl` (`http://localhost:8080` par défaut).
