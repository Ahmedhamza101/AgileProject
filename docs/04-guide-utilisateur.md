# 04 — Guide utilisateur

L'application est une API REST (sans interface graphique). On l'utilise avec **Swagger UI** dans le navigateur ou avec **Postman**.

---

## 1. Installer et lancer

**Prérequis** : Java 25, Docker.

1. Démarrer la base PostgreSQL, à la racine du projet :
   ```
   docker compose up -d
   ```
2. Démarrer l'application :
   ```
   mvnw spring-boot:run
   ```
3. L'API répond sur `http://localhost:8080`. Swagger UI : `http://localhost:8080/swagger-ui.html`.

Au premier démarrage, des **données de démonstration** sont créées.

## 2. Comptes de démonstration

| Email | Mot de passe | Rôle dans « Boutique en ligne » |
|---|---|---|
| `po@demo.agile` | `demo1234` | Product Owner |
| `sm@demo.agile` | `demo1234` | Scrum Master |
| `dev@demo.agile` | `demo1234` | Développeur |

Le projet de démo contient 2 epics, 6 user stories estimées et priorisables, un sprint terminé et un sprint en cours avec des tâches.

## 3. Se connecter dans Swagger

1. Ouvrir `POST /api/auth/connexion` → **Try it out**, saisir :
   ```json
   { "email": "po@demo.agile", "motDePasse": "demo1234" }
   ```
2. Copier la valeur de `token` dans la réponse.
3. Cliquer sur **Authorize** en haut de la page, coller le jeton, valider.

Toutes les requêtes suivantes sont faites au nom de cet utilisateur.

## 4. Scénario type

1. **Créer son compte** : `POST /api/auth/inscription`, puis se connecter.
2. **Créer un projet** : `POST /api/projets`. On en devient le Product Owner ; le backlog est créé automatiquement.
3. **Constituer l'équipe** : `POST /api/projets/{id}/membres` avec l'email d'un collègue et son rôle (`SCRUM_MASTER` ou `DEVELOPER`).
4. **Découper le produit** : créer des epics (`POST /api/projets/{id}/epics`), puis des user stories (`POST /api/projets/{id}/user-stories`).
5. **Estimer** : `PATCH /api/user-stories/{id}/estimation` (1, 2, 3, 5, 8, 13 ou 21 points).
6. **Prioriser** : saisir les facteurs (`PATCH /api/user-stories/{id}/facteurs`), puis lancer le calcul `POST /api/projets/{id}/backlog/prioriser?technique=WSJF`. Le backlog (`GET /api/projets/{id}/user-stories`) est ensuite trié par priorité.
7. **Suivre l'avancement** : faire avancer le statut des user stories (`PATCH /api/user-stories/{id}/statut`), puis consulter les statistiques d'un sprint :
   - `GET /api/sprints/{id}/burndown` : points restants jour par jour ;
   - `GET /api/sprints/{id}/progression` : pourcentage terminé et tâches par statut ;
   - `GET /api/projets/{id}/sprints/historique` : vélocité ;
   - `GET /api/me/dashboard` : mon tableau de bord, selon mon rôle dans chaque projet.

## 5. Avec Postman

Importer `docs/postman/Agile-Backend.postman_collection.json`, puis **Run collection** : le scénario complet se joue tout seul et chaque requête vérifie son résultat. Détails dans `docs/postman/README.md`.

## 6. En cas d'erreur

Chaque erreur renvoie un JSON avec un `message` clair :

| Code | Signification |
|---|---|
| 400 | Une donnée est invalide (le détail par champ est dans `fieldErrors`) |
| 401 | Pas connecté, ou jeton expiré : se reconnecter |
| 403 | Pas membre du projet, ou rôle insuffisant pour cette action |
| 404 | L'élément n'existe pas |
| 409 | Action contraire à une règle (ex. ajouter un second Product Owner) |
