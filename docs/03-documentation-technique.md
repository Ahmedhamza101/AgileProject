# 03 — Documentation technique

Backend REST de gestion de projets Agile : Spring Boot 4, Spring Security (JWT), Spring Data JPA, PostgreSQL, MapStruct, Swagger (springdoc).

---

## 1. Architecture

Le code est organisé **par fonctionnalité** (un package par domaine), et chaque package suit les mêmes couches :

```
Controller  →  Service  →  Repository  →  base de données
   (REST)     (règles,       (Spring
    DTO        droits)       Data JPA)
```

| Package | Contenu |
|---|---|
| `auth` | `Utilisateur`, inscription, connexion, `JwtService`, `SecurityUtils.utilisateurCourant()` |
| `projet` | `Projet`, `ProjetMembre` (rôle par projet), `ProductBacklog`, `ProjetAccessService` (contrôle d'accès) |
| `epic` | `Epic` |
| `userstory` | `UserStory`, critères d'acceptation, statut, estimation, recherche paginée |
| `priorisation` | Patron Strategy : `MoscowStrategy`, `ValeurEffortStrategy`, `WsjfStrategy`, `PrioritizationRegistry` |
| `sprint`, `task` | `Sprint`, `Task` et leurs règles métier |
| `reporting` | Burndown, progression, historique, tableau de bord (calculés à la demande) |
| `common` | `ApiException`, `GlobalExceptionHandler`, `ErrorResponse`, enum `Statut` |
| `config` | `SecurityConfig`, `DataSeeder` (données de démo) |

**Cycle de vie des beans**

| Mécanisme | Où | Rôle |
|---|---|---|
| `@PostConstruct` | `JwtService` | Refuse de démarrer si le secret JWT est trop court |
| `@PostConstruct` | `PrioritizationRegistry` | Range les stratégies par technique, refuse les doublons |
| `@PostConstruct` / `@PreDestroy` | `DataSeeder` | Crée les données de démo / journalise l'arrêt |
| `BeanPostProcessor` | `StrategyLoggingPostProcessor` | Journalise chaque stratégie de priorisation créée par Spring |

**Règles communes**

- Chaque service est une **interface** (`ProjetService`) avec son implémentation (`ProjetServiceImpl`) : le controller ne dépend que de l'interface (principe DIP), et toutes les dépendances sont injectées par le constructeur.
- L'API n'expose **jamais d'entité** : uniquement des DTO (records Java), convertis par MapStruct. Les mises à jour passent aussi par MapStruct (`@MappingTarget`), et la saisie des facteurs est partielle (`NullValuePropertyMappingStrategy.IGNORE`).
- Les règles métier simples sont dans les entités (`Projet.ajouterMembre`, `UserStory.changerStatut`, `Sprint.cloturer`, `Task.assigner`…), les règles qui demandent la base sont dans les services.
- Toutes les erreurs passent par `ApiException` et le `GlobalExceptionHandler`, qui renvoie un `ErrorResponse` (code, message, chemin, erreurs par champ).

## 2. Sécurité

- **Authentification** : `POST /api/auth/connexion` renvoie un jeton JWT signé HS256, valable 24 h. Le jeton contient l'id de l'utilisateur, **pas de rôle** (le rôle dépend du projet).
- **Lecture du jeton** : le module Spring `oauth2-resource-server` lit l'en-tête `Authorization: Bearer <jeton>`. Jeton absent, invalide ou expiré → 401.
- **API sans état** : pas de session, pas de cookie, donc pas de CSRF.
- **Mots de passe** : hachés avec BCrypt, jamais renvoyés.
- **Secret JWT** : variable d'environnement `JWT_SECRET` ; valeur par défaut seulement dans les profils `dev` et `test`. `JwtService` refuse de démarrer si le secret fait moins de 256 bits (`@PostConstruct`).
- **Droits par projet** : chaque service appelle `ProjetAccessService` au début :
  - `verifierMembre(projetId)` : lecture, tout membre (sinon 403) ;
  - `verifierRole(projetId, Role...)` : écriture, rôles autorisés (sinon 403).

| Action | Product Owner | Scrum Master | Développeur |
|---|:-:|:-:|:-:|
| Modifier / supprimer le projet, gérer les membres | ✅ | ❌ | ❌ |
| Gérer les epics, saisir les facteurs, prioriser | ✅ | ❌ | ❌ |
| Lire le projet, le backlog, les epics, les statistiques | ✅ | ✅ | ✅ |

## 3. API

Toutes les URL commencent par `/api`. La documentation interactive est sur **`/swagger-ui.html`** (bouton **Authorize** pour coller le jeton).

### Authentification
| Méthode | URL | Description |
|---|---|---|
| POST | `/auth/inscription` | Créer un compte (201) |
| POST | `/auth/connexion` | Recevoir un jeton JWT |
| GET | `/me` | Mon profil |
| GET | `/me/dashboard` | Mon tableau de bord, projet par projet selon mon rôle |

### Projets et membres
| Méthode | URL | Description |
|---|---|---|
| POST | `/projets` | Créer un projet et son backlog ; le créateur devient Product Owner |
| GET | `/projets` | Mes projets avec mon rôle (paginé) |
| GET / PUT / DELETE | `/projets/{id}` | Consulter, modifier, supprimer (en cascade) |
| GET / POST | `/projets/{id}/membres` | Lister, ajouter un membre par email |
| PUT / DELETE | `/projets/{id}/membres/{utilisateurId}` | Changer le rôle, retirer |

### Epics
| Méthode | URL | Description |
|---|---|---|
| POST / GET | `/projets/{projetId}/epics` | Créer, lister |
| GET / PUT / DELETE | `/epics/{id}` | Consulter, modifier, supprimer (les user stories sont déliées) |
| GET | `/epics/{id}/user-stories` | User stories de l'epic |

### User stories
| Méthode | URL | Description |
|---|---|---|
| POST | `/projets/{projetId}/user-stories` | Créer |
| GET | `/projets/{projetId}/user-stories` | Lister : filtres `statut`, `epicId`, `sprintId`, `sansSprint`, `q` ; pagination ; tri par priorité par défaut |
| GET / PUT / DELETE | `/user-stories/{id}` | Consulter, modifier, supprimer |
| PATCH | `/user-stories/{id}/statut` | Changer le statut (DONE seulement si toutes les tâches sont DONE) |
| PATCH | `/user-stories/{id}/estimation` | Story points (suite de Fibonacci) |

### Priorisation
| Méthode | URL | Description |
|---|---|---|
| PATCH | `/user-stories/{id}/facteurs` | Valeur métier, urgence, réduction de risque (1 à 10), catégorie MoSCoW |
| POST | `/projets/{projetId}/backlog/prioriser?technique=WSJF` | Calcule et enregistre le score de toutes les user stories, puis les renvoie triées |

| Technique | Formule |
|---|---|
| `MOSCOW` | MUST > SHOULD > COULD > WONT, départage par la valeur métier |
| `VALEUR_EFFORT` | valeur métier / story points |
| `WSJF` | (valeur métier + urgence + réduction de risque) / story points |

Une user story sans story points reçoit le score le plus bas (0).

### Statistiques
| Méthode | URL | Description |
|---|---|---|
| GET | `/sprints/{id}/burndown` | Points restants jour par jour et ligne idéale |
| GET | `/sprints/{id}/progression` | % de points terminés, tâches par statut |
| GET | `/projets/{id}/sprints/historique` | Points engagés / terminés par sprint, vélocité moyenne |

### Codes de réponse
| Code | Quand |
|---|---|
| 400 | Données invalides (avec `fieldErrors`), paramètre invalide, dates incohérentes |
| 401 | Pas de jeton, jeton invalide ou expiré, mauvais identifiants |
| 403 | Non membre du projet, ou rôle insuffisant |
| 404 | Élément introuvable |
| 409 | Conflit métier : email déjà utilisé, second Product Owner, epic d'un autre projet… |

## 4. Base de données

Tables créées par Hibernate (`ddl-auto: update` en dev) :

| Table | Rôle | Liens |
|---|---|---|
| `utilisateur` | Comptes | — |
| `projet` | Projets | — |
| `projet_membre` | Rôle d'un utilisateur dans un projet | → `projet`, → `utilisateur` (unique par couple) |
| `product_backlog` | Backlog d'un projet | → `projet` (1-1) |
| `epic` | Groupes de user stories | → `product_backlog` |
| `user_story` | User stories, facteurs, score de priorité, `terminee_le` | → `product_backlog`, → `epic` (facultatif), → `sprint` (facultatif) |
| `user_story_critere` | Critères d'acceptation | → `user_story` |
| `sprint` | Sprints (PLANNED, ACTIVE, CLOSED) | → `projet` |
| `task` | Tâches | → `user_story`, → `utilisateur` (assigné, facultatif) |

Index (performance) : sur toutes les clés étrangères (PostgreSQL ne les crée pas tout seul) et sur les statuts filtrés : `idx_us_backlog_statut`, `idx_us_epic`, `idx_us_sprint`, `idx_task_story`, `idx_task_assigne_statut`, `idx_sprint_projet_statut`, `idx_epic_backlog`, `idx_membre_utilisateur`.

Suppressions : supprimer un projet supprime tout son contenu ; supprimer une user story supprime ses tâches ; supprimer un epic délie ses user stories.

## 5. Profils et configuration

| Profil | Base | Usage |
|---|---|---|
| `dev` (par défaut) | PostgreSQL (`docker compose up -d`) | Développement et démo ; `DataSeeder` crée les données de démo |
| `test` | H2 en mémoire | Tests automatiques |

## 6. Tests

`mvnw test` lance 58 tests :

- **Tests unitaires avec Mockito** (`AuthServiceTest`, `PriorisationServiceTest`) : le service est testé seul, ses repositories et dépendances sont simulés (`@Mock`, `when/thenReturn`, `verify`).
- **Test de repository** (`ProjetMembreRepositoryTest`, `@DataJpaTest`) : query methods sur une base H2, sans services ni sécurité.
- **Tests d'intégration** (`*IntegrationTest`) : vraie chaîne de sécurité, vraie base H2, appels HTTP avec MockMvc. La classe commune `ApiTest` crée des comptes, des projets et envoie le jeton.
- **Tests unitaires** : formules de priorisation, registre des stratégies, `JwtService`, règles des entités.
- **Scénario Postman** : `docs/postman/` (47 requêtes avec scripts de test, voir son `README.md`).
