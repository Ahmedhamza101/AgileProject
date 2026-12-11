# 02 — Product Backlog et User Stories

Jalon **M0b — Modélisation**. Chaque exigence fonctionnelle `FR-xx` du document [01](01-analyse-cahier-des-charges.md) devient une User Story `US-xx` (même numéro, pour la traçabilité).

- **Priorité** : MoSCoW (Must, Should, Could, Won't).
- **Estimation** : story points, échelle de Fibonacci (1, 2, 3, 5, 8, 13). Ce sont des estimations initiales, à revoir par l'équipe (SM et DEV, décision D25).
- **Jalon** : jalon du plan de travail (§10 du document 01) qui réalise la story.
- **Critères d'acceptation** : écrits sous la forme *Étant donné… quand… alors…*, ou en liste de règles.

---

## 1. Product Backlog (vue d'ensemble, trié par priorité puis par jalon)

| ID | User Story (résumé) | Epic | Priorité | Points | Jalon |
|---|---|---|---|:-:|:-:|
| US-01 | S'inscrire | Authentification | Must | 3 | M1 |
| US-02 | Se connecter et recevoir un JWT | Authentification | Must | 3 | M1 |
| US-03 | Endpoints protégés par JWT et rôle | Authentification | Must | 5 | M1 |
| US-04 | Consulter son profil | Authentification | Must | 1 | M1 |
| US-05 | Créer un projet (et son backlog) | Projets | Must | 3 | M2 |
| US-06 | Modifier ou supprimer un projet | Projets | Must | 3 | M2 |
| US-07 | Lister et consulter ses projets | Projets | Must | 2 | M2 |
| US-08 | Gérer les membres d'un projet | Projets | Must | 3 | M2 |
| US-10 | Gérer les Epics d'un backlog | Epics | Must | 3 | M3 |
| US-11 | Lister les Epics d'un backlog | Epics | Must | 1 | M3 |
| US-13 | Créer une US dans un backlog | User Stories | Must | 3 | M4 |
| US-14 | Modifier ou supprimer une US | User Stories | Must | 2 | M4 |
| US-16 | Définir les critères d'acceptation | User Stories | Must | 2 | M4 |
| US-17 | Changer le statut d'une US | User Stories | Must | 3 | M4 |
| US-18 | Consulter le détail d'une US et ses tâches | User Stories | Must | 2 | M4 |
| US-37 | Estimer une US en story points | User Stories | Must | 2 | M4 |
| US-22 | Créer un sprint | Sprints | Must | 5 | M6 |
| US-24 | Ajouter ou retirer des US d'un sprint | Sprints | Must | 3 | M6 |
| US-25 | Démarrer un sprint | Sprints | Must | 2 | M6 |
| US-26 | Clôturer un sprint | Sprints | Must | 5 | M6 |
| US-27 | Consulter le Sprint Backlog | Sprints | Must | 2 | M6 |
| US-28 | Créer une tâche pour une US | Tâches | Must | 2 | M7 |
| US-29 | Modifier, estimer ou supprimer une tâche | Tâches | Must | 2 | M7 |
| US-30 | Changer le statut d'une tâche | Tâches | Must | 3 | M7 |
| US-31 | Assigner une tâche | Tâches | Must | 3 | M7 |
| US-33 | Burndown chart d'un sprint | Reporting | Must | 5 | M8 |
| US-09 | Filtrer, trier et paginer les US d'un backlog | Projets | Should | 5 | M4 |
| US-12 | Consulter les US d'un Epic | Epics | Should | 1 | M3 |
| US-15 | Lier ou délier une US à un Epic | User Stories | Should | 2 | M4 |
| US-19 | Saisir les facteurs de valeur d'une US | Priorisation | Should | 2 | M5 |
| US-20 | Calculer la priorité (MoSCoW, Valeur/Effort, WSJF) | Priorisation | Should | 8 | M5 |
| US-21 | Trier le backlog par priorité | Priorisation | Should | 1 | M5 |
| US-23 | Modifier ou supprimer un sprint planifié | Sprints | Should | 2 | M6 |
| US-32 | Lister les tâches d'une US et « mes tâches » | Tâches | Should | 2 | M7 |
| US-34 | Progression d'un sprint | Reporting | Should | 3 | M8 |
| US-35 | Historique des sprints | Reporting | Could | 3 | M8 |
| US-36 | Tableau de bord personnel | Reporting | Could | 5 | M8 |

**Total : 37 stories, 107 points** (Must : 26 stories, 73 points ; Should : 9 stories, 26 points ; Could : 2 stories, 8 points ; Won't : aucune).

Hors périmètre (**Won't** en v1, voir les décisions du document 01) : dépendances entre US (D11), modèle de compétences pour l'assignation (D13), frontend (D17).

---

## 2. User Stories détaillées

### Epic 1 — Authentification et rôles

**US-01 — S'inscrire** · Must · 3 pts · FR-01
> En tant que **visiteur**, je veux **créer un compte avec mon nom, mon email et un mot de passe** afin de **pouvoir utiliser l'application**.
- Étant donné des données valides, quand je m'inscris, alors je reçois 201 et le mot de passe est stocké haché (BCrypt), jamais renvoyé.
- Étant donné un email déjà utilisé, quand je m'inscris, alors je reçois 409.
- Étant donné un email invalide ou un champ vide, alors je reçois 400 avec les erreurs par champ.

**US-02 — Se connecter** · Must · 3 pts · FR-02
> En tant que **visiteur**, je veux **me connecter avec mon email et mon mot de passe** afin de **recevoir un jeton JWT**.
- Étant donné des identifiants corrects, alors je reçois 200 et un JWT valable 24 h qui m'identifie (il ne contient pas de rôle : le rôle dépend du projet, D1).
- Étant donné un mauvais mot de passe ou un email inconnu, alors je reçois 401 (même message dans les deux cas).

**US-03 — Accès protégé** · Must · 5 pts · FR-03
> En tant qu'**utilisateur**, je veux **que l'API soit protégée par JWT et par rôle** afin de **que personne n'agisse à ma place ni hors de ses droits**.
- Sans jeton, ou avec un jeton invalide ou expiré, tout endpoint autre que l'inscription et la connexion répond 401.
- Si mon rôle **dans le projet visé** n'a pas le droit (matrice des droits, §1 du document 01), l'endpoint répond 403.

**US-04 — Consulter son profil** · Must · 1 pt · FR-04
> En tant qu'**utilisateur connecté**, je veux **consulter mon profil** afin de **vérifier mes informations**.
- `GET /api/me` renvoie mon nom et mon email, sans mot de passe.

### Epic 2 — Projets et Product Backlog

**US-05 — Créer un projet** · Must · 3 pts · FR-05
> En tant qu'**utilisateur connecté**, je veux **créer un projet avec un nom, une description et des dates** afin de **démarrer son Product Backlog**.
- Le projet créé a son Product Backlog (1-1) et j'en deviens le Product Owner (D1, D22).
- La date de fin est facultative ; si elle est donnée, elle est après la date de début (sinon 400).

**US-06 — Modifier ou supprimer un projet** · Must · 3 pts · FR-06
> En tant que **Product Owner du projet**, je veux **modifier ou supprimer mon projet** afin de **le tenir à jour**.
- Seul le PO du projet peut modifier ou supprimer (sinon 403).
- La suppression supprime le backlog, les Epics, les US, les sprints et les tâches (D18).

**US-07 — Lister et consulter ses projets** · Must · 2 pts · FR-07
> En tant qu'**utilisateur**, je veux **voir la liste des projets dont je suis membre, avec mon rôle dans chacun** afin de **accéder à mon travail**.
- La liste ne contient que mes projets, paginée (20 par défaut), et indique mon rôle dans chaque projet.
- Consulter un projet dont je ne suis pas membre renvoie 403 (D21).

**US-08 — Gérer les membres** · Must · 3 pts · FR-08
> En tant que **Product Owner du projet**, je veux **ajouter ou retirer des membres et leur donner le rôle Scrum Master ou développeur dans ce projet** afin de **constituer l'équipe**.
- Je choisis le rôle de chaque membre (SM ou DEV) ; ajouter un second PO renvoie 409 (D22).
- Je peux changer le rôle d'un membre ; ce rôle ne vaut que pour ce projet (D1).
- Un membre retiré n'a plus accès au projet ; le PO ne peut pas être retiré (409).

**US-09 — Filtrer, trier et paginer les US** · Should · 5 pts · FR-09
> En tant qu'**utilisateur membre**, je veux **filtrer les US du backlog par statut, Epic, sprint (ou « sans sprint ») et texte, puis les trier et les paginer** afin de **trouver rapidement une story**.
- Les filtres se combinent ; le tri par défaut est `scorePriorite` décroissant.
- Pagination : 20 par défaut, 100 au maximum.

### Epic 3 — Epics

**US-10 — Gérer les Epics** · Must · 3 pts · FR-10
> En tant que **Product Owner**, je veux **créer, modifier ou supprimer un Epic** afin de **regrouper les US par grande fonctionnalité**.
- Supprimer un Epic délie ses US (`epic = null`) sans les supprimer (D18).
- Un SM ou un DEV reçoit 403.

**US-11 — Lister les Epics** · Must · 1 pt · FR-11
> En tant qu'**utilisateur membre**, je veux **lister les Epics d'un backlog** afin de **voir le découpage du produit**.

**US-12 — Consulter les US d'un Epic** · Should · 1 pt · FR-12
> En tant qu'**utilisateur membre**, je veux **voir les US liées à un Epic** afin de **suivre l'avancement de cette fonctionnalité**.

### Epic 4 — User Stories

**US-13 — Créer une US** · Must · 3 pts · FR-13
> En tant que **Product Owner**, je veux **créer une US dans le backlog** afin de **décrire un besoin à réaliser**.
- La nouvelle US a le statut `TO_DO` et n'est dans aucun sprint.
- Un titre vide renvoie 400 ; un SM ou un DEV reçoit 403.

**US-14 — Modifier ou supprimer une US** · Must · 2 pts · FR-14
> En tant que **Product Owner**, je veux **modifier ou supprimer une US** afin de **garder le backlog à jour**.
- Supprimer une US supprime ses tâches (D18).

**US-15 — Lier une US à un Epic** · Should · 2 pts · FR-15
> En tant que **Product Owner**, je veux **lier ou délier une US à un Epic** afin de **la ranger dans la bonne fonctionnalité**.
- Lier une US à un Epic d'un autre backlog renvoie 409 (D19).

**US-16 — Définir les critères d'acceptation** · Must · 2 pts · FR-16
> En tant que **Product Owner**, je veux **écrire les critères d'acceptation d'une US** afin de **que l'équipe sache quand elle est terminée**.
- Une US peut avoir plusieurs critères, gardés dans l'ordre de saisie.

**US-17 — Changer le statut d'une US** · Must · 3 pts · FR-17
> En tant que **membre de l'équipe (PO, SM ou DEV)**, je veux **changer le statut d'une US** afin de **montrer son avancement**.
- Les 6 statuts sont autorisés, sans ordre imposé (D5).
- Passer à `DONE` est refusé (409) tant qu'une tâche de l'US n'est pas `DONE` (D24).
- Passer à `DONE` renseigne `termineeLe` ; tout autre statut le remet à vide (D14).

**US-18 — Consulter le détail d'une US** · Must · 2 pts · FR-18
> En tant qu'**utilisateur membre**, je veux **voir le détail d'une US avec ses tâches** afin de **connaître tout ce qu'il reste à faire**.

**US-37 — Estimer une US** · Must · 2 pts · FR-37
> En tant que **Scrum Master ou développeur**, je veux **estimer une US en story points** afin de **mesurer l'effort et calculer le burndown**.
- Seules les valeurs de Fibonacci (1, 2, 3, 5, 8, 13) sont acceptées (sinon 400).
- Le PO reçoit 403 (D25).

### Epic 5 — Priorisation

**US-19 — Saisir les facteurs de valeur** · Should · 2 pts · FR-19
> En tant que **Product Owner**, je veux **saisir la valeur métier, l'urgence, la réduction de risque et la catégorie MoSCoW d'une US** afin de **pouvoir la prioriser**.
- Les facteurs numériques vont de 1 à 10 (sinon 400).

**US-20 — Calculer la priorité** · Should · 8 pts · FR-20
> En tant que **Product Owner**, je veux **calculer la priorité de toutes les US du backlog avec MoSCoW, Valeur/Effort ou WSJF** afin de **savoir quoi réaliser en premier**.
- Les formules sont celles de D12 ; le score calculé est enregistré dans `scorePriorite`.
- Une US sans story points ne fait pas planter le calcul (score le plus bas).

**US-21 — Trier par priorité** · Should · 1 pt · FR-21
> En tant qu'**utilisateur membre**, je veux **voir le backlog trié par priorité** afin de **planifier les sprints**.

### Epic 6 — Sprints

**US-22 — Créer un sprint** · Must · 5 pts · FR-22
> En tant que **Scrum Master**, je veux **créer un sprint avec un nom, un objectif et des dates** afin de **planifier une itération**.
- Le sprint créé a le statut `PLANNED`.
- Des dates hors de celles du projet, ou qui chevauchent un autre sprint, renvoient 400 (D23).

**US-23 — Modifier ou supprimer un sprint** · Should · 2 pts · FR-23
> En tant que **Scrum Master**, je veux **modifier ou supprimer un sprint planifié** afin de **corriger la planification**.
- Seul un sprint `PLANNED` peut être modifié ou supprimé (sinon 409) ; à la suppression, ses US retournent au backlog.

**US-24 — Ajouter ou retirer des US** · Must · 3 pts · FR-24
> En tant que **Scrum Master**, je veux **ajouter des US du backlog à un sprint ou les en retirer** afin de **constituer le Sprint Backlog**.
- Possible seulement pour un sprint `PLANNED` ou `ACTIVE` (D8) ; sinon 409.
- Une US d'un autre projet est refusée (409, D19).

**US-25 — Démarrer un sprint** · Must · 2 pts · FR-25
> En tant que **Scrum Master**, je veux **démarrer un sprint** afin de **lancer l'itération**.
- Seul un sprint `PLANNED` peut démarrer ; il passe à `ACTIVE`.
- S'il y a déjà un sprint `ACTIVE` dans le projet, la demande renvoie 409 (D8).

**US-26 — Clôturer un sprint** · Must · 5 pts · FR-26
> En tant que **Scrum Master**, je veux **clôturer le sprint actif** afin de **terminer l'itération**.
- Le sprint passe à `CLOSED` ; les US non `DONE` retournent au backlog (`sprint = null`) (D9).
- L'opération est transactionnelle : en cas d'erreur, rien n'est modifié.

**US-27 — Consulter le Sprint Backlog** · Must · 2 pts · FR-27
> En tant qu'**utilisateur membre**, je veux **voir les US d'un sprint et l'état de leurs tâches** afin de **suivre l'itération**.

### Epic 7 — Tâches

**US-28 — Créer une tâche** · Must · 2 pts · FR-28
> En tant que **Scrum Master ou développeur**, je veux **créer une tâche pour une US** afin de **découper le travail**.
- La tâche créée a le statut `TO_DO`. Un PO reçoit 403.
- Ajouter une tâche à une US `DONE` la fait repasser à `IN_PROGRESS` (D24).

**US-29 — Modifier, estimer ou supprimer une tâche** · Must · 2 pts · FR-29
> En tant que **Scrum Master ou développeur**, je veux **modifier une tâche, l'estimer en heures ou la supprimer** afin de **tenir le travail à jour**.

**US-30 — Changer le statut d'une tâche** · Must · 3 pts · FR-30
> En tant que **Scrum Master ou développeur**, je veux **changer le statut d'une tâche** afin de **montrer où j'en suis**.
- Rouvrir une tâche d'une US `DONE` fait repasser l'US à `IN_PROGRESS` et vide `termineeLe` (D24).

**US-31 — Assigner une tâche** · Must · 3 pts · FR-31
> En tant que **Scrum Master** (ou **développeur**, pour lui-même), je veux **assigner une tâche à un développeur du projet** afin de **répartir le travail**.
- L'assigné doit être un DEV membre du projet (sinon 409) (D13).
- Un DEV ne peut assigner une tâche qu'à lui-même (sinon 403).

**US-32 — Lister les tâches** · Should · 2 pts · FR-32
> En tant qu'**utilisateur**, je veux **lister les tâches d'une US et « mes tâches »** afin de **savoir ce que j'ai à faire**.

### Epic 8 — Suivi et reporting

**US-33 — Burndown chart** · Must · 5 pts · FR-33
> En tant que **membre de l'équipe**, je veux **obtenir les données du burndown d'un sprint** afin de **voir si on finira à temps**.
- Une valeur par jour du sprint : points du sprint moins les points des US terminées à cette date (D14).

**US-34 — Progression d'un sprint** · Should · 3 pts · FR-34
> En tant que **membre de l'équipe**, je veux **voir le pourcentage de points terminés et le nombre de tâches par statut** afin de **suivre le sprint d'un coup d'œil**.

**US-35 — Historique des sprints** · Could · 3 pts · FR-35
> En tant que **membre de l'équipe**, je veux **voir l'historique des sprints (US terminées, en cours, à venir)** afin de **mesurer la vélocité**.

**US-36 — Tableau de bord personnel** · Could · 5 pts · FR-36
> En tant qu'**utilisateur**, je veux **un tableau de bord adapté à mon rôle** afin de **voir l'essentiel dès la connexion**.
- DEV : ses tâches par statut. SM : progression du sprint actif de ses projets. PO : nombre d'US par statut et par backlog (D15).
