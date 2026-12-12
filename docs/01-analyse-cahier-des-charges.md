# 01 — Analyse du cahier des charges

Projet : backend de gestion de projets Agile (Spring Boot, REST, JWT, base relationnelle).
Sources : `mini-projet_V1.docx` (cahier des charges) et les supports de cours *Principes*, *BeanLifeCycle*, *DTO* et *SpringDataJpa*.
Les références `§x.y` renvoient aux sections du cahier des charges.

---

## 1. Acteurs et permissions

| Acteur | Rôle (§3, §7) |
|---|---|
| **Visiteur** | Non authentifié. Peut seulement s'inscrire et se connecter. |
| **Product Owner (PO)** | Gère les projets et leur Product Backlog, les Epics et les User Stories, et fait la priorisation. |
| **Scrum Master (SM)** | Gère les sprints et suit l'avancement des tâches. |
| **Développeur (DEV)** | Met à jour les tâches et l'avancement des User Stories. |

### Matrice des droits (voir décisions D1, D6, D7, D21, D22, D25)

Les rôles PO, SM et DEV sont **attribués par projet** (D1) : chaque colonne se lit « l'utilisateur qui a ce rôle **dans le projet concerné** ». Un même utilisateur peut être PO d'un projet et DEV d'un autre.

| Action | PO | SM | DEV |
|---|:-:|:-:|:-:|
| Créer un projet : tout utilisateur connecté, qui en devient le PO | — | — | — |
| Modifier ou supprimer un projet (et son Product Backlog), gérer ses membres et leur rôle | ✅ | ❌ | ❌ |
| Créer, modifier ou supprimer des Epics | ✅ | ❌ | ❌ |
| Créer, modifier ou supprimer des US, définir les critères d'acceptation | ✅ | ❌ | ❌ |
| Prioriser le backlog (saisir les facteurs de valeur, lancer le calcul) | ✅ | ❌ | ❌ |
| Estimer une US en story points | ❌ | ✅ | ✅ |
| Changer le **statut** d'une US | ✅ | ✅ | ✅ |
| Créer, modifier, démarrer ou clôturer un sprint | ❌ | ✅ | ❌ |
| Ajouter ou retirer des US d'un sprint | ❌ | ✅ | ❌ |
| Créer, modifier, estimer ou supprimer des tâches | ❌ | ✅ | ✅ |
| Assigner une tâche | ❌ | ✅ | ✅ (à soi-même) |
| Changer le statut d'une tâche | ❌ | ✅ | ✅ |
| Consulter le backlog, les sprints, le reporting (projets dont il est membre) | ✅ | ✅ | ✅ |
| Tableau de bord personnel | ✅ | ✅ | ✅ |

---

## 2. Exigences fonctionnelles

### 2.1 Authentification et rôles
| ID | Exigence | Acteur | Source |
|---|---|---|---|
| FR-01 | S'inscrire (nom, email, mot de passe) | Visiteur | §7 |
| FR-02 | Se connecter avec email et mot de passe, et recevoir un JWT | Visiteur | §5.1, §7 |
| FR-03 | Protéger tous les endpoints (hors inscription et connexion) par JWT, puis par rôle dans le projet visé (D1) | Système | §5.1, §7 |
| FR-04 | Consulter son profil (`/me`) | Tous | §7 |

### 2.2 Projets et Product Backlog
| ID | Exigence | Acteur | Source |
|---|---|---|---|
| FR-05 | Créer un projet (nom, description, dates), ce qui crée son Product Backlog ; le créateur en devient le PO | Tous | §4.1 (D1, D2) |
| FR-06 | Modifier ou supprimer un projet et son Product Backlog | PO | §4.1 |
| FR-07 | Lister et consulter les projets dont on est membre | Tous | §4.1 |
| FR-08 | Ajouter ou retirer des membres d'un projet et choisir leur rôle (SM ou DEV) | PO | implicite (D1, D2, D22) |
| FR-09 | Lister les US d'un backlog avec **filtres** (statut, epic, sprint ou « sans sprint », texte), **tri** et **pagination** | Tous | §6.3 |

### 2.3 Epics
| ID | Exigence | Acteur | Source |
|---|---|---|---|
| FR-10 | Créer, modifier ou supprimer un Epic dans un backlog | PO | §4.3 |
| FR-11 | Lister les Epics d'un backlog | Tous | §4.3 |
| FR-12 | Consulter les US liées à un Epic | Tous | §4.3 |

### 2.4 User Stories
| ID | Exigence | Acteur | Source |
|---|---|---|---|
| FR-13 | Créer une US dans un backlog | PO | §4.1, §4.5 |
| FR-14 | Modifier ou supprimer une US | PO | §4.5 |
| FR-15 | Lier ou délier une US à un Epic (optionnel) | PO | §4.1, §4.3, §4.5 |
| FR-16 | Définir les critères d'acceptation d'une US | PO | §4.5 |
| FR-17 | Changer le statut d'une US | Tous | §3, §4.5 |
| FR-18 | Consulter le détail d'une US avec ses tâches | Tous | §6.5 |

### 2.5 Priorisation
| ID | Exigence | Acteur | Source |
|---|---|---|---|
| FR-19 | Saisir les facteurs de valeur d'une US : valeur métier, urgence, réduction de risque, catégorie MoSCoW | PO | §4.2 |
| FR-37 | Estimer une US en story points (échelle de Fibonacci) | SM, DEV | §4.2 (D25) |
| FR-20 | Calculer la priorité des US d'un backlog avec une technique au choix : **MoSCoW**, **Valeur/Effort** ou **WSJF** | PO | §4.2 |
| FR-21 | Trier le backlog par priorité | Tous | §4.1, §6.3 |

### 2.6 Sprints (Sprint Backlog)
| ID | Exigence | Acteur | Source |
|---|---|---|---|
| FR-22 | Créer un sprint (nom, objectif, dates comprises dans celles du projet, sans chevauchement avec un autre sprint) | SM | §4.4 (D23) |
| FR-23 | Modifier ou supprimer un sprint **PLANNED** | SM | §4.4 |
| FR-24 | Ajouter ou retirer des US du backlog dans un sprint | SM | §4.4, §6.2 |
| FR-25 | Démarrer un sprint (un seul sprint actif par projet) | SM | §4.4 (D8) |
| FR-26 | Clôturer un sprint : les US non terminées retournent au backlog | SM | D9 |
| FR-27 | Consulter le Sprint Backlog : ses US et l'état de leurs tâches | Tous | §6.4 |

### 2.7 Tâches
| ID | Exigence | Acteur | Source |
|---|---|---|---|
| FR-28 | Créer une tâche pour une US | SM, DEV | §4.4, §4.6 |
| FR-29 | Modifier, estimer (heures) ou supprimer une tâche | SM, DEV | §4.6 |
| FR-30 | Changer le statut d'une tâche | SM, DEV | §4.6 |
| FR-31 | Assigner une tâche à un développeur membre du projet | SM, DEV (soi-même) | §2 |
| FR-32 | Lister les tâches d'une US et « mes tâches » | Tous | §6.5 |

### 2.8 Suivi et reporting
| ID | Exigence | Acteur | Source |
|---|---|---|---|
| FR-33 | Données du **burndown chart** d'un sprint (story points restants par jour) | Tous | §8 |
| FR-34 | Progression d'un sprint (% de points terminés, tâches par statut) | Tous | §8 |
| FR-35 | Historique des sprints : US terminées, en cours, à venir | Tous | §8 |
| FR-36 | Tableau de bord personnel (indicateurs selon le rôle dans chaque projet) | Tous | §8 |

---

## 3. Exigences non fonctionnelles

| ID | Catégorie | Exigence | Mise en œuvre prévue |
|---|---|---|---|
| NFR-01 | Sécurité | Sessions sécurisées | JWT signé (HS256), expiration, API *stateless*, mots de passe hachés avec BCrypt, aucun mot de passe dans les DTO de réponse |
| NFR-02 | Sécurité | Transport chiffré | HTTPS en production (`server.ssl` ou proxy), HTTP accepté en développement |
| NFR-03 | Sécurité | Entrées validées | `@Valid` et Bean Validation sur tous les DTO d'entrée, erreurs 400 uniformes |
| NFR-04 | Performance | Réponses rapides même avec beaucoup d'US et de tâches | Pagination obligatoire des listes (20 éléments par défaut, 100 au maximum), index sur les clés étrangères et le statut, pas de N+1 (`@EntityGraph` ou *fetch join*), `open-in-view=false` |
| NFR-05 | Scalabilité | Beaucoup de projets et d'utilisateurs | API sans état (JWT), donc plusieurs instances possibles, et données cloisonnées par projet |
| NFR-06 | Accessibilité | « Interface claire et simple » | Backend uniquement, donc une **API claire** : conventions REST, format d'erreur unique, documentation OpenAPI (Swagger UI) |
| NFR-07 | Maintenabilité | Faible couplage (cours) | Couches controller, service et repository, injection par constructeur, OCP pour la priorisation |
| NFR-08 | Testabilité | Tests unitaires et d'intégration | JUnit 5 et Mockito (services, stratégies), `@DataJpaTest` (requêtes), `@SpringBootTest` et MockMvc (sécurité, endpoints) |

---

## 4. Contraintes techniques (§5.1)

| Domaine | Contrainte | Choix retenu |
|---|---|---|
| Framework | Spring Boot | Dernière version stable de Spring Boot 4.x, Java 25, Maven, Lombok (`@Getter`/`@Setter`, pas de `@Data` sur les entités) |
| API | REST (Spring MVC) | `@RestController`, codes HTTP standards, documentation Swagger UI (springdoc-openapi) avec authentification JWT |
| Base de données | MySQL, PostgreSQL ou autre base relationnelle | PostgreSQL 17 lancé par `docker compose` (dev), H2 en mode PostgreSQL (tests) |
| Schéma | — | Généré par Hibernate (`ddl-auto=update` en dev, `create-drop` en tests), sans Flyway |
| Persistance | Spring Data JPA (cours) | `JpaRepository`, *query methods*, `@Query`, `Pageable` |
| Transactions | Spring Transaction Management | `@Transactional` sur les services, `readOnly = true` pour les lectures |
| Sécurité | Spring Security, JWT, rôles | Filtre JWT pour l'authentification. Le rôle dépend du projet (D1) : il est vérifié dans les services avec `Projet.roleDe(utilisateur)` (ou `@PreAuthorize` appelant un bean dédié) |
| Mapping | DTO et MapStruct (cours) | Un DTO par cas d'utilisation, mappers `componentModel = "spring"` |
| Tests | JUnit, Mockito | Voir NFR-08 |

### Conventions de code et d'API

| Sujet | Convention |
|---|---|
| Packages | **Par fonctionnalité** (`auth/`, `projet/`, `epic/`, `userstory/`, `sprint/`, `task/`, `reporting/`, `common/`), chacun avec son controller, son service, son repository, ses DTO et son mapper |
| Services | Interface et implémentation (`ProjetService` / `ProjetServiceImpl`), injection par constructeur |
| Nommage | Noms du domaine en français, alignés sur le diagramme (`Projet`, `statut`, `demarrer()`). Suffixes techniques en anglais (`Repository`, `Mapper`, `Request`, `Response`) |
| URLs | `/api/auth`, `/api/me`, `/api/projets`, `/api/epics`, `/api/user-stories`, `/api/sprints`, `/api/tasks`. Création et liste sous le parent (`POST /api/projets/{id}/sprints`), action sur un élément par son propre chemin (`PATCH /api/sprints/{id}/demarrer`) |
| Pagination | 20 éléments par défaut, 100 au maximum. Tri par défaut : `scorePriorite` décroissant pour les US, date de création pour le reste |
| Erreurs | DTO `ErrorResponse` (horodatage, statut HTTP, message, erreurs par champ), produit par un `@RestControllerAdvice` |
| JWT | Un seul jeton d'accès valable 24 h, pas de jeton de rafraîchissement, déconnexion côté client. Secret lu dans une variable d'environnement (valeur par défaut seulement dans le profil `dev`) |
| Données de démo | `DataSeeder` avec `@PostConstruct`, profil `dev` seulement, sans effet si des utilisateurs existent déjà |
| Versionnement | Dépôt git local, un commit par jalon |

---

## 5. Livrables (§10)

| Livrable | Contenu attendu |
|---|---|
| Code source | Projet Spring Boot complet avec ses tests |
| Documentation technique | Architecture (couches, sécurité), API (OpenAPI et liste des endpoints), base de données (schéma, diagramme de classes) |
| Documentation utilisateur | Prise en main : comptes de démo, scénario type (créer un backlog, des US, un sprint, des tâches, consulter le burndown), collection Postman ou Swagger |
| Implicite | Ce document d'analyse, le diagramme de cas d'utilisation, le diagramme de classes et le jeu de données de démo |

---

## 6. Ambiguïtés, contradictions et décisions

| # | Ambiguïté ou contradiction | Décision |
|---|---|---|
| D1 | **Rôle global ou par projet ?** §7 associe le rôle à l'inscription, mais un utilisateur pourrait être PO d'un projet et DEV d'un autre. | **Rôle par projet.** Il n'est pas stocké dans `Utilisateur` mais dans la classe d'association **`ProjetMembre`** (table `projet_membre(id, projet_id, utilisateur_id, role, ajoute_le)`, couple projet/utilisateur unique), donc un seul rôle par utilisateur et par projet. Le JWT ne contient que l'identité : les droits se vérifient sur le projet concerné. |
| D2 | **Pas d'entité « Projet »**, alors que NFR-05 parle de « nombreux projets ». | Ajout d'une entité **`Projet`** (nom, description, dates, `membres` avec leur rôle). Elle possède **un** Product Backlog (1-1) et ses sprints. Les membres servent à cloisonner l'accès et l'assignation. |
| D3 | **SprintBacklog ou Sprint ?** §6.1 parle de *SprintBacklog*, §4.4 de « Sprints (Sprint 1, Sprint 2) ». | **Une seule entité `Sprint`**, qui *est* le sprint backlog. On ajoute des dates et un statut (PLANNED, ACTIVE, CLOSED), indispensables pour le burndown. |
| D4 | **Tâches rattachées au sprint et à l'US ?** §6.1 : « SprintBacklog : liste des Tasks » ; §6.2 : Task appartient à une UserStory. | Une tâche appartient **uniquement à une US**. Les tâches d'un sprint se déduisent par `sprint → US → tâches`, ce qui évite une double clé incohérente. |
| D5 | **Statuts contradictoires.** §2 en donne 6 (To Do, In Progress, Blocked, In Test, Tested, Done), §4.4 en donne 3. | **Un seul enum `Statut` à 6 valeurs**, partagé par les US et les tâches. Les 3 statuts de §4.4 en sont un sous-ensemble. Transitions libres, sauf la règle D24. |
| D6 | **Qui modifie les US ?** §7 : le PO crée et modifie ; §3 : le DEV « met à jour les US ». | Le PO a le CRUD complet. SM et DEV ne changent **que le statut** (endpoint `PATCH /api/user-stories/{id}/statut` avec un DTO dédié). |
| D7 | **Qui gère les tâches ?** §7 : les DEV ; §3 : le SM « gère l'avancement des tâches ». | DEV et SM ont tous deux le CRUD et le changement de statut. Le PO est en lecture seule. |
| D8 | Plusieurs sprints actifs en même temps ? | **Un seul sprint ACTIVE par projet.** On ne peut ajouter des US qu'aux sprints PLANNED ou ACTIVE. |
| D9 | Que deviennent les US non terminées en fin de sprint ? | À la clôture (opération transactionnelle), elles **retournent au backlog** (`sprint = null`). Le sprint clôturé ne garde que les US DONE, qui forment l'historique (FR-35). |
| D10 | **« Priorité »** est un seul attribut (§6.1), alors que §4.2 décrit 5 facteurs et 3 techniques. | L'US stocke les facteurs (`valeurMetier`, `urgence`, `reductionRisque`, `storyPoints`, `moscow`) et un `scorePriorite` calculé. La technique se choisit **au moment du calcul** (`POST /api/projets/{id}/backlog/prioriser?technique=WSJF`), puis le score est persisté. |
| D11 | Facteur **« Dépendances »** (§4.2) : faut-il une relation US → US ? | **Non modélisé en relation.** Il est intégré au facteur `reductionRisque` (WSJF utilise « Risk Reduction / Opportunity Enablement »). Ça évite un graphe de dépendances. |
| D12 | Formules des techniques : non précisées. | **MoSCoW** : MUST > SHOULD > COULD > WONT, départage par `valeurMetier`. **Valeur/Effort** : `valeurMetier / storyPoints`. **WSJF** : `(valeurMetier + urgence + reductionRisque) / storyPoints`. Échelle 1 à 10 (Fibonacci pour les points). |
| D13 | **« Affecter selon disponibilité et compétences »** (§2) : aucune donnée prévue. | **Assignation manuelle** (SM, ou DEV pour lui-même) à un DEV membre du projet. La « disponibilité » s'affiche comme le nombre de tâches ouvertes par DEV. Les compétences ne sont pas modélisées en v1. |
| D14 | Le **burndown** suppose un historique, absent du modèle. | Horodatage `termineeLe` sur l'US, renseigné quand elle passe à DONE (et remis à zéro sinon). Le burndown se **calcule en story points** : points du sprint moins les points terminés à chaque date. Pas de table d'instantanés ni d'entité `Rapport`. |
| D15 | « Tableau de bord pour chaque utilisateur » (§8) : vague. | `GET /me/dashboard`, avec un contenu selon le rôle dans chaque projet. Projets où il est DEV : ses tâches par statut. Où il est SM : progression du sprint actif. Où il est PO : nombre d'US par statut. |
| D16 | **Inscription avec choix libre du rôle** : n'importe qui peut devenir PO. | Sans objet depuis D1 : l'inscription ne demande plus de rôle. Tout utilisateur peut créer un projet et en devient le PO ; les autres rôles sont attribués par ce PO. |
| D17 | « Interface claire » (§9) et « documentation utilisateur » pour un backend. | Pas de frontend. L'« interface » est l'API documentée par Swagger UI (springdoc-openapi), avec une collection Postman. |
| D18 | **Suppressions en cascade** non précisées. | Supprimer une US supprime ses tâches. Supprimer un Epic délie ses US (`epic = null`). Supprimer un sprint n'est possible que s'il est PLANNED, et ses US retournent au backlog. Supprimer un projet supprime son backlog, ses sprints et tout leur contenu. |
| D19 | Intégrité : une US peut-elle être liée à un Epic ou un sprint d'**un autre** projet ? | **Non.** C'est vérifié dans le service (même projet), avec une erreur 409 sinon. |
| D20 | « Mockito pour les tests d'intégration » (§5.1) : inhabituel. | Mockito pour les tests **unitaires**. Les tests d'intégration utilisent Spring Boot Test, MockMvc et une vraie base (H2). |
| D21 | Qui voit quels projets ? | Un utilisateur ne voit un projet et son contenu (backlog, sprints, tâches, reporting) que s'il en est **membre**, quel que soit son rôle. Sinon : 403. |
| D22 | Qui peut être membre d'un projet ? | **Exactement un PRODUCT_OWNER** par projet : son créateur, qui ne peut ni être retiré ni changer de rôle. Les autres membres sont ajoutés par le PO comme **SM ou DEV**, en nombre libre. Ajouter un second PO renvoie 409. |
| D23 | Contraintes de dates des sprints ? | Les dates d'un sprint sont **comprises dans celles du projet**, et les sprints d'un même projet **ne se chevauchent pas** (sinon 400). La date de fin du projet est facultative. |
| D24 | Cohérence des statuts US et tâches ? | Une US ne passe à DONE que si **toutes ses tâches sont DONE**. Si une tâche est rouverte ou ajoutée à une US DONE, l'US **repasse automatiquement à IN_PROGRESS** et perd sa date de fin. |
| D25 | Qui estime les story points ? | **L'équipe (SM et DEV du projet)**, via une action « estimer » dédiée. Le PO ne saisit que les facteurs de valeur. |

---

## 7. Diagramme de cas d'utilisation

![Diagramme de cas d'utilisation](diagrams/img/usecase.png)

Source : [diagrams/code/usecase.puml](diagrams/code/usecase.puml)

**Justification**
- Les cas d'utilisation sont **regroupés par module** (Authentification, Projet et Product Backlog, Sprints, Travail quotidien, Reporting), dans le même ordre que les exigences de §2.
- L'acteur abstrait **Utilisateur** regroupe ce qui est commun aux trois rôles (consulter le backlog, changer un statut, reporting et tableau de bord, voir D6) : on évite de dupliquer les associations.
- Le **Visiteur** est distinct, car seuls l'inscription et la connexion sont publiques (FR-01 à FR-03).
- `<<include>>` : *Prioriser* inclut toujours le *choix de la technique* (FR-20), et *Planifier un sprint* inclut toujours la *consultation du backlog* (on y choisit les US).
- `<<extend>>` : *Définir les critères d'acceptation* étend *Gérer User Stories*, et *Estimer une tâche* étend *Gérer tâches*. Ce sont des étapes facultatives.
- *Suivre l'avancement du sprint* (SM) correspond à FR-27 et FR-34. Le SM en a la responsabilité (§3), même si tout membre peut consulter ces données.
- Écartés par rapport au brouillon initial : *Commenter tickets* (absent du cahier des charges) et un *Rapport* stocké (il est calculé, voir D14).
- L'authentification n'est pas modélisée en `<<include>>` partout : c'est une **précondition** de tous les cas d'utilisation de l'Utilisateur, ce qui allège le diagramme.

---

## 8. Diagramme de classes (modèle du domaine)

![Diagramme de classes](diagrams/img/class-v1.png)

Source UML : [diagrams/code/class-v1.puml](diagrams/code/class-v1.puml)

### Justification des entités

| Entité | Pourquoi |
|---|---|
| `Utilisateur` | Absente de §6, mais nécessaire pour §7 (inscription) et l'assignation. Elle ne porte **pas** de rôle : le rôle dépend du projet (D1). |
| `Projet` | Racine qui regroupe le backlog, les sprints et les membres **avec leur rôle** (liste de `ProjetMembre`, D1, D2), dont exactement un PO (D22). Elle répond au besoin « nombreux projets » (NFR-05). Les dates bornent les sprints. |
| `ProjetMembre` | Classe d'association entre `Projet` et `Utilisateur`. Elle porte le **rôle** de l'utilisateur dans ce projet et la date d'ajout (`ajouteLe`). Un utilisateur n'apparaît qu'une fois par projet. |
| `ProductBacklog` | Exigé par §4.1 et §6.1. Il contient les Epics et les US, et porte l'opération de priorisation. Relation 1-1 avec `Projet`, créé en même temps que lui. |
| `Epic` | §4.3 : regroupe des US. Il appartient au backlog, car §6.1 indique « ProductBacklog : liste des epics ». |
| `UserStory` | Entité centrale (§4.5). Elle porte les facteurs de priorisation et le score (D10), les critères d'acceptation (`@ElementCollection`) et `termineeLe` pour le burndown (D14). |
| `Sprint` | Fusion de Sprint et SprintBacklog (D3). Les dates et le statut servent au burndown et à la règle « un seul sprint actif » (D8). `demarrer()` et `cloturer()` portent les règles du cycle de vie. |
| `Task` | §4.6 : rattachée à une US (D4), avec un statut, une estimation en heures et un assigné optionnel (D13). |
| `PrioritizationStrategy` | Interface du patron **Strategy** (OCP, §9) : une implémentation par technique. Ce n'est pas une entité JPA. |
| Enums | `Statut` unique pour US et tâches (D5). `StatutSprint` pour le cycle de vie du sprint. `MoSCoW` pour la technique MoSCoW. `Role` pour le rôle d'un membre dans un projet (D1). |

### Justification des relations

| Relation | Cardinalité | Pourquoi |
|---|---|---|
| Projet — Utilisateur (classe d'association `ProjetMembre`) | N..N | Chaque lien `ProjetMembre` porte le rôle de l'utilisateur dans ce projet (D1). Il sert au cloisonnement (D21), aux droits (seul le PO du projet le modifie, ainsi que son backlog) et à la liste des DEV assignables (D13). |
| Projet ◆ ProductBacklog | composition 1..1 | Un projet a exactement un backlog (§6.2), qui n'existe pas sans lui. |
| Projet ◆ Sprint | composition 1..N | Les sprints rythment le projet. Supprimer le projet les supprime (D18). |
| ProductBacklog ◆ Epic / UserStory | composition 1..N | Ils n'existent pas hors du backlog. |
| Epic ◇ UserStory | agrégation 0..1..N | Le lien est « optionnel mais recommandé » (§4.3). Supprimer l'Epic délie les US sans les supprimer. |
| Sprint ◇ UserStory | agrégation 0..1..N | Une US « peut être déplacée » dans **un** sprint à la fois (§6.2). Elle retourne au backlog à la clôture (D9). |
| UserStory ◆ Task | composition 1..N | Une tâche n'a pas de sens sans son US (§6.1). |
| Task → assignée à | N..0..1 | Une tâche peut ne pas être assignée. L'assigné a le rôle DEVELOPER dans le projet. |
| ProductBacklog ⇢ PrioritizationStrategy | dépendance | Le backlog utilise la stratégie reçue, sans connaître son implémentation (DIP). |

---

## 9. Concepts du cours appliqués au projet

| Concept (support) | Où il sera appliqué |
|---|---|
| **Couplage faible** (*Principes*) | Controllers → interfaces de service → repositories. Aucune instanciation avec `new` d'une dépendance. |
| **OCP + Strategy** (*Principes*) | Interface `PrioritizationStrategy` avec trois implémentations : `MoscowStrategy`, `ValueEffortStrategy` et `WsjfStrategy`. Ajouter une technique revient à ajouter une classe `@Component`, sans modifier le service. C'est l'équivalent direct de l'exemple `StrategieRemise`. |
| **DI par constructeur** (*Principes*) | Tous les beans utilisent des champs `final` injectés par le constructeur (pas de `@Autowired` sur les champs). |
| **DIP** (*Principes*) | `ProductBacklogService` dépend de l'abstraction `PrioritizationStrategy`, jamais d'une implémentation. Les services sont exposés sous forme d'interface avec une implémentation (`UserStoryService` / `UserStoryServiceImpl`). |
| **IoC / conteneur Spring** (*Principes*) | Spring injecte `List<PrioritizationStrategy>` : le service ne sait pas combien de stratégies existent. Le filtre JWT et les mappers sont aussi des beans. |
| **Mockito et testabilité** (*Principes*) | Tests des services avec des repositories mockés (`when/thenReturn`, `verify`), dans le style de l'exemple `UserServiceTest`. |
| **@PostConstruct** (*BeanLifeCycle*) | (1) `PrioritizationRegistry` transforme la liste injectée en `Map<Technique, Strategy>` et échoue au démarrage en cas de doublon. (2) `JwtService` vérifie que le secret `@Value` fait au moins 256 bits (*fail fast*). (3) `DataSeeder` (profil `dev`) insère des utilisateurs, un projet, des US et un sprint de démonstration. |
| **@PreDestroy** (*BeanLifeCycle*) | Journalisation de l'arrêt du `DataSeeder` ou du registre. Usage démonstratif et léger. |
| **Scopes et BeanPostProcessor** (*BeanLifeCycle*) | Optionnel (bonus) : un `BeanPostProcessor` qui journalise les stratégies enregistrées. Les autres beans restent singleton par défaut. |
| **DTO par cas d'utilisation** (*DTO*) | Par exemple `StoryCreateRequest`, `StoryUpdateRequest`, `StoryStatusRequest`, `StoryResponse`, `StorySummary` (ligne de liste), `RegisterRequest`, `LoginRequest`, `AuthResponse`, `BurndownResponse` et `ErrorResponse`. Les entités ne sont jamais exposées et `motDePasseHash` ne sort jamais. |
| **MapStruct** (*DTO*) | Un mapper par agrégat (`componentModel = "spring"`). `@MappingTarget` et `NullValuePropertyMappingStrategy.IGNORE` pour les mises à jour partielles. Aplatissement avec `@Mapping(source = "epic.titre", target = "epicTitre")`. `ignore = true` pour les relations. |
| **@Valid et Bean Validation** (*DTO*) | `@NotBlank`, `@Email`, `@Size(min = 8)`, `@Min/@Max` (facteurs 1 à 10), `@FutureOrPresent` sur les dates de sprint, avec une erreur 400 uniforme renvoyée par `@RestControllerAdvice`. |
| **JpaRepository** (*SpringDataJpa*) | Un repository par entité. |
| **Query methods** (*SpringDataJpa*) | `existsByEmail`, `findByEmail`, `findByProductBacklogIdAndStatut`, `countByAssigneIdAndStatut`, `existsByProjetIdAndStatut(ACTIVE)` (règle D8). |
| **@Query JPQL** (*SpringDataJpa*) | Filtres combinés du backlog (`(:statut IS NULL OR us.statut = :statut)`, recherche `LIKE` sur le titre), agrégats du burndown (`SUM(storyPoints)` groupé par date `termineeLe`), *fetch join* du Sprint Backlog avec les tâches. |
| **Pageable et Sort** (*SpringDataJpa*) | `GET /api/projets/{id}/user-stories?statut=&epicId=&q=&page=0&size=20&sort=scorePriorite,desc`, qui renvoie une `Page<StorySummary>`. |
| **@Transactional** (§5.1) | Clôture de sprint (plusieurs US déplacées), recalcul des priorités, ajout d'US à un sprint, inscription. `readOnly = true` sur les lectures. |

---

## 10. Plan de travail (jalons)

Chaque jalon est **testable seul** et s'appuie sur le précédent.

| # | Jalon | Contenu | « Terminé » quand… |
|---|---|---|---|
| M0 | Socle | Dépôt git, projet Maven, dépendances (Web, JPA, Security, Validation, MapStruct, Lombok, springdoc, PostgreSQL, H2), `docker-compose.yml` (PostgreSQL 17), profils `dev` et `test`, gestion d'erreurs globale (`ErrorResponse`) | `mvn test` passe (test de chargement du contexte) et l'application démarre sur la base Docker |
| M0b | Modélisation | User Stories (« En tant que… je veux… afin de… ») avec critères d'acceptation, Product Backlog priorisé (MoSCoW) et estimé (story points), entités JPA (`Utilisateur`, `Projet`, `ProductBacklog`, `Epic`, `UserStory`, `Sprint`, `Task`) et enums (`Role`, `Statut`, `StatutSprint`, `MoSCoW`) conformes au diagramme de classes | L'application démarre et Hibernate crée toutes les tables, et le document du backlog est relu |
| M1 | Auth et rôles | `Utilisateur`, inscription et connexion, BCrypt, `JwtService` (avec `@PostConstruct`), filtre JWT, `/me`, seed de 3 utilisateurs | Tests : inscription (201, email en double → 409), connexion → token, endpoint protégé sans token → 401 |
| M2 | Projets et Product Backlog | CRUD du projet (avec création de son backlog, le créateur devient PO), membres et rôles par projet, contrôle d'accès « membre seulement » | Tests du service (Mockito) et MockMvc : un non-membre reçoit 403, seul le PO du projet peut modifier, un mauvais rôle dans le projet → 403 |
| M3 | Epics | CRUD des Epics dans un backlog, liste des US d'un Epic | Tests : un Epic d'un autre backlog est refusé, et la suppression délie les US |
| M4 | User Stories | CRUD, critères d'acceptation, `PATCH statut` (`termineeLe`, règle D24), estimation (D25), liste filtrée, triée et paginée | `@DataJpaTest` sur la requête de filtre, tests MockMvc sur la pagination et les règles D6, D19 et D24 |
| M5 | Priorisation | `PrioritizationStrategy` avec 3 implémentations, registre `@PostConstruct`, endpoint `prioritize` | Tests unitaires purs de chaque formule (cas limites : `storyPoints` nul, égalités) et test du service avec stratégie mockée |
| M6 | Sprints | CRUD (dates : D23), ajout et retrait d'US, démarrer (un seul actif), clôturer (transactionnel, D9), Sprint Backlog | Tests : un second sprint actif → 409, sprint hors des dates du projet ou chevauchant un autre → 400, clôture → US non terminées dans le backlog, rollback si erreur |
| M7 | Tâches | CRUD, statut, assignation (DEV membre), « mes tâches » | Tests : assigner quelqu'un qui n'est pas DEV du projet → 409, le PO du projet qui crée une tâche → 403 |
| M8 | Reporting | Burndown, progression du sprint, historique, `/me/dashboard` | Tests sur un jeu de données connu : valeurs du burndown jour par jour exactes |
| M9 | Seed et finitions | `DataSeeder` complet (profil `dev`), OpenAPI/Swagger UI, `@PreDestroy`, revue des performances (index, N+1) | Démo de bout en bout sur une base vide au démarrage, et Swagger qui liste tous les endpoints |
| M10 | Livrables | Documentation technique (architecture, API, schéma de base), documentation utilisateur, collection Postman | Documents relus et scénario de démo rejouable par un tiers |

---

## 11. Questions tranchées

Toutes les questions ouvertes ont été tranchées le 2026-12-04, en trois séances de questions-réponses. Les réponses sont intégrées dans le document :

| Sujet | Où |
|---|---|
| Rôle par projet (révisé), plus de rôle à l'inscription | D1, D16 |
| Visibilité des projets, membres | D21, D22 |
| Sprint = Sprint Backlog, reporting calculé (pas d'entité `Rapport`) | D3, D14 |
| Statuts libres, règle US DONE et réouverture | D5, D24 |
| Estimation par l'équipe, formules de priorisation | D12, D25 |
| Dates des sprints | D23 |
| Assignation manuelle, sans modèle de compétences | D13 |
| Backend seul, HTTPS documenté mais pas activé en dev | D17, NFR-02 |
| Stack, base de données, tests, schéma | §4 |
| Conventions de code, d'URL, d'erreurs, JWT, pagination, données de démo, git | §4, « Conventions de code et d'API » |
