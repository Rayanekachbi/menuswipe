---
title: "MenuSwipe"
subtitle: "Dossier de projet — M1 MIAGE Apprentissage — v0.2.0 — préparation"
author:
  - Hajar JELTHI, Rayane KACHBI
date: "7 décembre 2026"
---

<!--
Dossier du projet, mis à jour à chaque livraison (R1 : lancement, R2 : v0.1.0).
Les choix qui ne sont pas encore implémentés restent prévisionnels et pourront évoluer.
Compilation : make -C doc
-->

# Lancement du projet {.partie .sans-saut}

# Équipe, comptes développeurs et dépôt

L'équipe est actuellement composée de deux membres. Ce binôme, en dessous de l'effectif de 3 à 5 personnes prévu par les consignes, a été validé par M. Poizat. Chaque membre prend en charge ses fonctionnalités de bout en bout, de la conception à l'interface utilisateur. La démarche de travail prévoit une relecture croisée des pull requests.

| Membre | Compte GitHub | Email des commits |
|---|---|---|
| Hajar JELTHI | [@Hajar-JLT23](https://github.com/Hajar-JLT23) | jelthihajar@gmail.com |
| Rayane KACHBI | [@Rayanekachbi](https://github.com/Rayanekachbi) | kachbirayane27@gmail.com |

Les adresses indiquées correspondent aux emails utilisés pour les commits. L'association de chaque adresse à son compte GitHub devra être vérifiée par les membres.

- **Dépôt GitHub :** <https://github.com/Rayanekachbi/menuswipe>
- **Page du projet :** <https://rayanekachbi.github.io/menuswipe/>

La composition de l'équipe est celle retenue à ce stade. Toute évolution éventuelle sera répercutée dans le document.

# Projet et caractère innovant

**Problème et public visé.** MenuSwipe s'adresse principalement aux étudiants et aux actifs qui souhaitent organiser leurs repas en tenant compte de leurs goûts. Préparer ses repas, qu'il s'agisse d'un seul dîner ou de toute une semaine, implique plusieurs décisions liées : choisir des recettes, estimer les achats nécessaires et organiser la préparation.

Le projet cherche à faciliter ces décisions et à limiter les achats inutiles ainsi que les restes alimentaires. Il ne vise toutefois pas à garantir une absence totale de gaspillage.

**Proposition.** MenuSwipe propose une découverte de recettes sous forme de cartes. L'utilisateur répond « J'aime » ou « Passer », et ces réactions alimentent un modèle personnel qui intervient dans les propositions suivantes. Il peut ensuite composer, à partir de ses recettes aimées, un menu de 1 à 14 repas adapté au nombre de personnes choisi. Il peut remplacer son menu courant par un nouveau. Un « J'aime » exprime une préférence : il n'ajoute pas automatiquement la recette au menu.

**Point de convergence : le menu courant.** Le menu rassemble les recettes retenues pour les repas choisis. Il sert de base au calcul des quantités, des achats et des restes. Il n'est pas obligatoirement associé à une semaine : l'utilisateur choisit de 1 à 14 repas. F1 fonctionne en amont et reste utilisable sans menu ; ses propositions sont reliées à un utilisateur et à une recette. F2 consulte ensuite les préférences apprises par F1 pour composer le menu.

**Caractère innovant recherché.** L'intérêt du projet réside dans l'association entre découverte personnalisée et planification globale. MenuSwipe ne doit pas seulement enregistrer des recettes ou afficher des listes : l'application a vocation à calculer des recommandations et des sélections de repas à partir de règles explicites.

Les recettes utilisées actuellement sont des données de démonstration. La récupération de recettes depuis des sites de cuisine fait partie des pistes étudiées pour les prochaines fonctionnalités.

# Scénarios d'usage

Les scénarios suivants décrivent les usages couverts par les fonctionnalités de la v0.1.0.

1. **F1 — Découverte de recettes.** En tant qu'utilisateur, je souhaite apprécier ou passer des recettes afin d'obtenir progressivement un flux de suggestions adapté à mes goûts et aux recettes que j'ai aimées récemment.

2. **F2 — Composition du menu.** En tant qu'utilisateur, je souhaite choisir un nombre de repas, de 1 à 14, et un nombre de personnes afin d'obtenir un menu de recettes à mon goût qui limite le gaspillage des restes de paquets.

Les scénarios des fonctionnalités suivantes seront rédigés au moment où elles seront choisies, à partir des pistes du plan des features.

# Plan des features

Le développement est organisé en trois itérations. Avec deux membres, le plan prévoit une fonctionnalité par membre et par itération, soit six fonctionnalités majeures. Les deux premières sont définies ; les quatre suivantes seront décidées au fur et à mesure.

Chaque fonctionnalité doit traverser les quatre dimensions du projet : base de données, back-end, API REST et front-end. Elle doit également comporter une migration Flyway, un traitement métier reposant sur un algorithme identifié, des endpoints et un scénario démontrable.

Chaque membre réalise ses fonctionnalités de bout en bout. La démarche prévoit une relecture croisée des choix de conception et des pull requests.

Les affectations et les dates ci-dessous correspondent au calendrier prévisionnel initial. Elles ne constituent pas une confirmation des dates effectives de livraison. L'état de réalisation est présenté dans le bilan de la version.

| Version prévisionnelle | Hajar JELTHI | Rayane KACHBI |
|---|---|---|
| **v0.1.0** — 24 novembre | **F1 — Flux adaptatif de recettes.** Proposition de recettes une à une, apprentissage à partir des réactions « J'aime » / « Passer » et du contexte des recettes aimées sur les sept derniers jours. Algorithme : LinUCB, avec un modèle par utilisateur. | **F2 — Composition du menu.** Sélection de 1 à 14 repas parmi les recettes aimées dans F1, afin de maximiser le plaisir de manger des repas à son goût tout en minimisant le gaspillage des restes, puis calcul de la liste de courses. Algorithme : branch-and-bound. |
| **v0.2.0** — 8 décembre | **F3 — Comparaison des recettes aimées selon une priorité carbone ou saison.** Écran séparé ; calcul des indicateurs, sélection et classement des alternatives ; menu inchangé.| *À redéfinir.* |
| **v1.0.0** — 19 janvier | *À redéfinir.* | *À redéfinir.* |

Les bilans de réalisation figurent dans les sections [F1](#f1) et [F2](#f2). F1 et F2 sont intégrées dans `develop`, et leur liaison a été vérifiée dans l'application lancée.

**Périmètre fonctionnel de F1 et F2**

- **F1 — Découverte :** proposer des recettes en tenant compte des réactions de l'utilisateur et des recettes aimées sur les sept derniers jours. Le fonctionnement de LinUCB, les choix retenus et les limites sont décrits dans la fiche de fonctionnalité.
- **F2 — Composition :** sélectionner de 1 à 14 repas parmi les recettes aimées, en maximisant l'utilité estimée par F1 et en pénalisant les restes dus aux formats de vente des ingrédients, puis calculer la liste de courses adaptée au nombre de personnes.

**Pistes pour les versions v0.2.0 et v1.0.0**

Les fonctionnalités suivantes ne sont pas encore arrêtées. L'équipe préfère tester d'abord certaines idées, selon leur faisabilité, leur intérêt pour l'utilisateur et la présence d'un algorithme identifiable, avant de les retenir.

Les pistes étudiées à ce stade sont :

- **Swipe d'ingrédients :** l'utilisateur aime ou rejette directement des ingrédients, ce qui pourrait affiner ses préférences plus vite que recette par recette et enrichir le modèle de F1.
- **Catégorisation des recettes par IA :** un modèle de classification étiquette chaque recette, par exemple selon sa complexité de préparation ou son niveau de prix indicatif sur trois niveaux, d'abordable à cher. Les étiquettes s'afficheraient sur les cartes et pourraient servir de filtres dans le flux ou dans le menu.
- **Récupération de recettes depuis des sites de cuisine :** un adaptateur par site interroge la source à la demande. Seuls le nom, le lien et les ingrédients seraient conservés, le contenu protégé restant sur le site d'origine.
- **Ajout direct au menu** depuis une carte du flux.
- **Plusieurs formats de vente par ingrédient**, avec le choix de la combinaison de paquets qui laisse le moins de restes.

**Cohérence entre les fonctionnalités**

Les fonctionnalités s'appuient sur un modèle métier commun, organisé autour du menu courant, des repas, des recettes, des ingrédients et des quantités. Les modules échangent au moyen de ports définis afin de limiter leur couplage.

**Limites et validation**

Les algorithmes retenus pour F1 et F2 sont décrits dans leurs bilans et leurs fiches détaillées. Les choix des fonctionnalités suivantes restent prévisionnels. Chaque fiche doit préciser la complexité, les alternatives étudiées, les invariants et les limites de l'approche retenue.

Certaines recherches combinatoires peuvent nécessiter des bornes afin de conserver des temps de calcul raisonnables. Une approche heuristique ne garantit pas nécessairement une solution optimale ; les garanties doivent être précisées pour chaque algorithme.

Les tests doivent notamment couvrir les invariants métier, les cas limites des algorithmes et les exclusions de recettes. Des graines fixes et de petites instances de référence permettent de rendre les vérifications reproductibles.

# Architecture

**Vue d'ensemble**

Le front-end HTML, CSS et JavaScript communique avec le back-end par l'API REST. Les contrôleurs et les objets de transfert de données constituent l'adaptateur entrant. Ils appellent les cas d'utilisation de la couche application, qui s'appuient sur les règles et les algorithmes du domaine.

Les accès à PostgreSQL passent par des adaptateurs de persistance JPA, raccordés aux ports applicatifs. Le domaine reste indépendant des contrôleurs, de la base de données et de Spring.

Chaque module fonctionnel du back suit cette organisation.

**Modules utilisés par F1 et F2**

| Module | Rôle | Tables |
|---|---|---|
| `catalogue` | Lecture des recettes et des ingrédients par les ports `ConsulterCatalogue` et `ConsulterCatalogueFlux`. | `recette`, `ingredient`, `recette_ingredient` |
| `utilisateur` | Lecture des utilisateurs et gestion du verrou nécessaire aux transactions d'apprentissage. | `utilisateur` |
| `flux` | Proposition de recettes, enregistrement des réactions, apprentissage et consultation des préférences. | `proposition`, `reaction`, `etat_apprentissage` |
| `menu` | Composition du menu, conservation du menu validé et calcul de la liste de courses. | `menu`, `repas` |

F2 accède aux préférences réelles par l'adaptateur `PreferencesDepuisFlux`, qui appelle le port public `ConsulterPreferencesRecettes` de F1. Les anciennes préférences simulées ont été remplacées. Cette communication passe par les interfaces Java des modules, sans lecture directe des tables de F1 par F2.

**Technologies**

| Couche ou usage | Technologies | Rôle |
|---|---|---|
| Front-end | HTML, CSS, JavaScript natif | Interface utilisateur dans le dossier `front/`, consommant uniquement l'API REST. |
| API REST | Spring Boot 4, Spring MVC, OpenAPI | Exposition des fonctionnalités sous `/api/v1`, documentation avec Swagger UI et gestion des erreurs au format RFC 9457 (`application/problem+json`). |
| Back-end | Java 21, Spring Boot 4, Spring Data JPA, Bean Validation | Mise en œuvre des cas d'utilisation, règles métier et adaptateurs. |
| Base de données | PostgreSQL 17 ; H2 pour les tests | Stockage des données et migrations Flyway associées aux évolutions fonctionnelles. |
| Qualité et tests | JUnit 5, AssertJ, ArchUnit, JaCoCo, Codecov, SonarCloud | Tests automatisés, couverture, contrôle des règles d'architecture et analyse de qualité. |
| Intégration continue | GitHub Actions | Automatisation progressive du build, des tests et des contrôles. |
| Conteneurisation | Docker, Docker Compose | `docker compose up -d --build` lance trois conteneurs : PostgreSQL, le back, construit par le `Dockerfile` avec le profil `demo`, et le front servi par nginx. |

Ces versions et outils pourront être adaptés en fonction des contraintes de compatibilité et des besoins rencontrés. La présence d'un outil dans cette liste ne constitue pas, à elle seule, une confirmation de la réussite de ses contrôles pour une livraison donnée.

**Architecture hexagonale**

Chaque module distingue quatre responsabilités :

- `domain` : règles métier et objets du domaine, sans dépendance à Spring ;
- `application` : cas d'utilisation, ports et services applicatifs ;
- `adapter` : adaptateurs techniques, notamment REST et JPA ;
- `config` : assemblage et configuration des composants.

Les dépendances sont orientées vers le domaine. Les règles ArchUnit vérifient notamment que :

- le domaine ne dépend ni de Spring ni des autres couches ;
- l'application ne dépend ni des adaptateurs ni du framework ;
- les adaptateurs entrants et sortants s'ignorent.

Les modules communiquent par leurs ports : F2 lit par exemple le catalogue par `ConsulterCatalogue`, jamais directement par ses tables. Cette dernière règle n'est pas encore vérifiée par ArchUnit.

**Modèle métier commun**

Le socle de données comprend les menus, les repas, les recettes, les ingrédients et les quantités associées. Les quantités sont exprimées dans l'unité de base de chaque ingrédient, en grammes, millilitres ou pièces. Un format de vente, correspondant à une taille de paquet, permet de calculer les achats et les restes.

Les achats sont comptés en paquets entiers. Les restes sont évalués par ingrédient, comme la part du dernier paquet entamé qui n'est pas utilisée.

**Initialisation et données de démonstration**

Le processus d'initialisation du dépôt fourni dans le cadre du projet a été suivi. Les éléments d'exemple issus du template ont été retirés afin de repartir d'une base propre pour MenuSwipe.

Le schéma du socle commun, de F1 et de F2 est créé par des migrations Flyway. Un jeu de démonstration est chargé par le profil `demo` : le script SQL répétable et idempotent `src/main/resources/db/demo/R__donnees_demo.sql` insère un utilisateur, 40 ingrédients, avec leur format de vente sauf ceux qui s'achètent à l'unité, et 33 recettes.

Ce jeu ne contient aucune réaction : l'utilisateur de démonstration part d'un historique vide. Pour jouer le scénario de F2, il faut donc d'abord aimer au moins 15 recettes distinctes dans F1. Avant, la génération d'un menu renvoie 409 (« pas assez de recettes aimées »). Pour le mode aventure, il faut aussi qu'il reste au moins une ou deux recettes jamais présentées par F1.

**Qualité du code et sécurité**

Les principes visés sont notamment :

- appliquer les principes Clean Code et SOLID ;
- privilégier des objets valeur immuables lorsque cela est pertinent ;
- protéger les invariants métier dès la construction des objets ;
- utiliser des patrons de conception tels que Strategy ou Adapter uniquement lorsqu'ils répondent à un besoin réel ;
- valider les données entrantes et utiliser des requêtes paramétrées ;
- éviter l'exposition de secrets et de données sensibles dans le dépôt.

Les contrôles automatisés et l'analyse SonarCloud font partie du processus de qualité prévu. L'objectif est de maintenir une qualité vérifiable, avec un quality gate satisfaisant avant les livraisons concernées. L'état effectif de ces contrôles doit être vérifié sur le commit livré.

**Livraison et intégration continue**

La chaîne d'intégration continue a vocation à exécuter progressivement la compilation, les tests, les contrôles de couverture et la génération de la documentation. Les tags de version `v*` pourront être associés à la production des livrables, notamment le JAR et le PDF du dossier.

L'adresse du site du projet est : <https://rayanekachbi.github.io/menuswipe/>.

Les tests de persistance et d'intégration concernés utilisent H2 en mode PostgreSQL. Le fonctionnement avec PostgreSQL 17 a également été vérifié manuellement dans l'application lancée avec Docker Compose : démarrage avec les migrations jusqu'à V6, chargement des données de démonstration, proposition de recettes, enregistrement des réactions et parcours de composition du menu.

Le parcours F1–F2 a été vérifié avec 15 recettes distinctes aimées, puis la génération de 3 repas pour 2 personnes, la validation du menu et l'affichage de la liste de courses. Cette vérification manuelle ne remplace pas une suite automatisée complète sur PostgreSQL.

# Démarche pour chaque feature

La démarche prévue pour chaque fonctionnalité est découpée en étapes successives. Une étape doit être considérée comme terminée après vérification de ses critères et validation de la précédente.

| Étape | Travail prévu | Critère de fin envisagé |
|---|---|---|
| **1. Idéation et conception** | Définir le besoin et le scénario utilisateur, étudier l'algorithme, sa complexité et ses alternatives, identifier les impacts sur la base de données et l'API. Créer une issue et une fiche dans `doc/features/`. | La fiche est relue et validée par l'autre membre de l'équipe. |
| **2. Back-end** | Réaliser la migration de base de données, les objets du domaine, les ports, les services applicatifs, les adaptateurs de persistance et leur assemblage. | La compilation passe et les règles d'architecture prévues sont respectées. |
| **3. Tests** | Tester l'algorithme, les cas limites, les invariants et les propriétés attendues. Utiliser des graines fixes, des faux adaptateurs et des tests de persistance lorsque cela est nécessaire. | Le build passe et les critères fonctionnels et techniques identifiés sont couverts par des tests. |
| **4. API REST** | Exposer les cas d'utilisation par des endpoints, définir les DTO, valider les entrées, gérer les erreurs et documenter l'API avec OpenAPI. | Les tests API passent et les endpoints sont consultables dans Swagger UI. |
| **5. Front-end** | Développer les écrans qui consomment uniquement l'API REST et réaliser le scénario utilisateur de bout en bout. | Le scénario est vérifié, la pull request est relue et la fiche de fonctionnalité est complétée. |

La fiche de chaque fonctionnalité précise également l'algorithme retenu, sa complexité, les choix alternatifs, les tests réalisés et les résultats obtenus. Un graphe araignée relatif à l'utilisation de l'IA lui est associé selon le protocole décrit ci-dessous.

# Protocole d'usage de l'IA

**Principe général : l'IA assiste, l'humain reste l'auteur.**

L'intelligence artificielle peut être utilisée comme outil d'aide à la compréhension, à la réflexion et à la production. Elle ne remplace pas les décisions de l'équipe. Chaqun de nous doit être capable d'expliquer, de comprendre, de modifier et de reproduire sans assistance le travail réalisé dans le cadre de ses fonctionnalités.

Le cœur des algorithmes métier doit être conçu et écrit par les étudiants. L'IA peut aider à comprendre une approche, à examiner des alternatives ou à relire une proposition, mais elle ne doit pas se substituer à l'apprentissage et à la maîtrise des choix algorithmiques.

L'assistance doit progresser étape par étape : demander une explication avant une production, examiner les propositions, décider humainement de leur utilisation et vérifier que le résultat est compris.

Les règles d'utilisation retenues par l'équipe ont vocation à être précisées et versionnées dans un fichier `CLAUDE.md`.

**Répartition des rôles**

| Activité | Rôle possible de l'IA | Responsabilité humaine |
|---|---|---|
| Idéation et conception | Critiquer une proposition, suggérer des pistes ou comparer des options. | Définir le besoin, choisir les orientations et justifier les décisions. |
| Algorithmique | Expliquer des algorithmes, présenter leurs propriétés et relire une tentative. | Concevoir et écrire le cœur des algorithmes, comprendre leur complexité et valider leur pertinence. |
| Code technique | Proposer un exemple ou un premier jet de code. | Comprendre le code, le relire, l'adapter et vérifier son comportement. |
| Tests | Suggérer des cas de test et des cas limites. | Définir les propriétés attendues, choisir les scénarios et vérifier que les tests détectent les défauts. |
| CI/CD et conteneurs | Aider à comprendre ou à proposer des configurations et workflows. | Comprendre, exécuter et maintenir les configurations, ainsi que protéger les secrets. |
| Documentation | Proposer une structure ou reformuler des passages. | Vérifier les faits, les choix techniques et la conformité du contenu avant validation. |

**Interdictions**

- Commiter du code que l'on ne comprend pas.
- Transmettre des secrets ou des données personnelles à un outil d'IA.
- Commiter sous l'identité d'une autre personne.
- Présenter comme entièrement humain un travail produit par une IA.
- Accepter une proposition de l'IA sans vérification ni compréhension.

**Traçabilité dans les pull requests**

Chaque pull request doit comporter une section « Usage de l'IA » lorsque celle-ci a été utilisée. Cette section précise :

- l'outil utilisé ;
- l'objet des demandes adressées à l'IA ;
- les éléments repris, modifiés ou rejetés ;
- les vérifications et validations humaines effectuées.

L'objectif est de rendre l'utilisation de l'IA transparente et de permettre de distinguer l'assistance reçue du travail effectivement réalisé et vérifié par les membres de l'équipe.

**Suivi de la contribution de l'IA**

Chaque feature a son propre graphe de répartition entre contribution de l'IA et contribution humaine, généré depuis `doc/part-ia/<feature>.json` et présenté dans sa section. Le graphe du projet, moyenne des features, sera établi en fin de projet à partir de `doc/part-ia.json`.

Les axes sont communs à toutes les équipes et ne doivent pas être modifiés. Les valeurs de contribution et les plafonds sont renseignés et discutés par l'équipe, à partir des usages réellement observés.

Les déclarations sont propres à chaque fonctionnalité : celle de F1 porte sur le travail de Hajar JELTHI et celle de F2 sur celui de Rayane KACHBI. Elles distinguent les contributions personnelles de l'assistance reçue. Les dépassements des plafonds sont expliqués dans les bilans correspondants.

Le protocole décrit les règles visées par l'équipe. Les bilans déclarent les pratiques effectivement suivies et les écarts constatés, notamment lorsque la contribution de l'IA au développement algorithmique a dépassé le rôle d'explication ou de relecture initialement prévu.

**Documentation et rendu**

Le présent document a pour source `doc/dossier.md`. La commande suivante permet de produire le PDF associé :

```bash
make -C doc
```

Le dossier est versionné dans le dépôt et doit être actualisé au fil des itérations. Chaque membre de l'équipe déposera individuellement le rendu collectif demandé.

# Release v0.1.0 {.partie}

# Livraison v0.1.0

| Feature | Responsable | Algorithme | BD | API | Tests | Couverture |
|---|---|---|---|---|---|---|
| F1 Flux adaptatif de recettes | Hajar | LinUCB | `V3__flux_recettes`, `V6__sequence_propositions` | `…/propositions`, `…/propositions/{id}`, `…/propositions/{id}/reactions` | Voir le bilan F1 ; build local réussi | À relever dans le rapport |
| F2 Composition du menu | Rayane | branch-and-bound | `V5__menu_courant` | `…/menu`, `…/menu/apercus`, `…/menu/liste-courses` | 164 | 98 % |

L'application se lance avec `docker compose up -d --build`, qui démarre PostgreSQL, le back et le front.

Les fiches détaillées se trouvent dans :

- [F1 — Flux adaptatif de recettes](features/v0.1.0-F1-flux-recettes.md) ;
- [F2 — Composition du menu](features/v0.1.0-F2-composition-menu.md).

Le bilan F1 décrit le code du commit `54e29fd`, fusionné dans `develop` par la PR n° 4. Après la fusion, le build passe sur `develop` (328 tests, aucun échec).

# F1 — Flux adaptatif de recettes (Hajar) {#f1}

**Besoin.** L'utilisateur souhaite découvrir des recettes adaptées à ses goûts sans parcourir tout le catalogue. F1 lui présente une recette à la fois, avec les boutons « J'aime » et « Passer ». Chaque réponse acceptée alimente son modèle personnel. F1 fonctionne sans menu : aimer une recette ne l'ajoute pas automatiquement aux repas.

**Algorithme.** F1 utilise LinUCB, avec un modèle par utilisateur partagé entre ses recettes. Le choix combine une estimation de préférence et un bonus d'exploration.

1. **Candidates.** Le service charge les recettes du catalogue. Il écarte celles sans ingrédient et celles auxquelles l'utilisateur a répondu pendant les trois derniers jours. Ce délai est configurable. Une recette seulement affichée, sans réponse, n'est pas exclue par cette règle.
2. **Caractéristiques.** Chaque recette devient un vecteur contenant une constante égale à 1, un indicateur de présence par ingrédient et une valeur de contexte appelée `lienSemaine`.
3. **Contexte récent.** `lienSemaine` est la proportion d'ingrédients de la candidate présents dans les recettes associées à des réactions « J'aime » pendant les sept derniers jours. Les ingrédients sont réunis sans doublons.
4. **Sélection.** Le modèle calcule une estimation et un bonus d'exploration. La candidate au score total le plus élevé est retenue. En cas d'égalité exacte, les identifiants sont comparés dans leur ordre lexicographique.
5. **Apprentissage.** « J'aime » correspond à une récompense de 1 et « Passer » à une récompense de 0. Le modèle est mis à jour avec les caractéristiques enregistrées lors de la présentation, sans les recalculer au moment de la réponse.

**Exemple de contexte.** Une recette récemment aimée contient des pâtes, de la crème et des lardons. La candidate contient des pâtes, de la crème et du fromage. Deux de ses trois ingrédients sont communs, donc `lienSemaine = 2/3`. Cela décrit un recouvrement d'ingrédients, pas une probabilité d'aimer la candidate.

**Calcul du modèle.** L'état conserve une matrice `A` et un vecteur `b`. Au départ, `A = λI` et `b = 0`. Les coefficients appris vérifient `Aθ = b`. Pour une candidate de vecteur `x`, le score est :

`score = xᵀθ + α × √(xᵀA⁻¹x)`

Le premier terme estime la préférence. Le second permet l'exploration. Le code utilise une factorisation de Cholesky pour résoudre les systèmes nécessaires, sans construire explicitement l'inverse de `A`. Les paramètres par défaut sont `λ = 1` et `α = 1`.

Après une réaction de récompense `r`, la mise à jour est :

`A ← A + xxᵀ`

`b ← b + rx`

Ainsi, « J'aime » modifie `A` et `b`, tandis que « Passer » modifie `A` mais laisse `b` inchangé. Afficher une recette sans répondre ne produit aucun apprentissage.

**Fiabilité de l'enregistrement.** La réaction et le nouvel état sont sauvegardés dans une même transaction. Un verrou sur la ligne de l'utilisateur évite que ses mises à jour concurrentes écrasent leurs résultats. Répéter la même réaction à la même proposition renvoie la réponse existante sans apprendre une deuxième fois. Une réponse différente sur cette proposition est refusée.

**Liaison avec F2.** F1 fournit les recettes distinctes dont la dernière réaction est « J'aime », les recettes jamais présentées et les utilités estimées. Pour F2, l'estimation est calculée sans bonus d'exploration, avec `lienSemaine = 0`, puis bornée dans `[0 ; 1]`. Cette consultation ne modifie pas le modèle.

F2 exige au moins **15 recettes distinctes aimées**. Quinze réactions comprenant des « Passer » ne suffisent donc pas. Les repas aventure utilisent des recettes jamais présentées : une recette affichée sans réponse ne fait plus partie de cet ensemble.

**Complexité.** Pour `K` candidates et `d` caractéristiques, la factorisation coûte `O(d³)` et l'évaluation des candidates `O(Kd²)`. La sélection numérique coûte donc `O(d³ + Kd²)`, hors lectures en base, filtrage et construction des vecteurs. La mise à jour numérique coûte `O(d²)` et l'état occupe `O(d²)` en mémoire. La restauration d'un état sauvegardé réalise également un contrôle de Cholesky en `O(d³)` : ce coût s'ajoute à celui de la mise à jour lorsqu'un modèle existant est rechargé.

**Couches.**

- **BD :** `V3__flux_recettes` crée les propositions, les réactions et les états d'apprentissage. La migration Java `V6__sequence_propositions` ajoute la séquence de réservation des identifiants sans supprimer les propositions existantes.
- **Back :** module `flux`, avec un domaine Java indépendant de Spring, des services applicatifs, des ports et des adaptateurs. Les accès au catalogue et aux utilisateurs passent par les ports des modules communs.
- **API :** `POST …/propositions` renvoie 201 avec une proposition et un en-tête `Location`, ou 204 sans candidate ; `GET …/propositions/{id}` permet la relecture ; `POST …/propositions/{id}/reactions` renvoie 200 pour une nouvelle réaction ou sa répétition identique. Les erreurs prévues sont 400, 404 et 409, au format `problem+json`.
- **Front :** écran « Découvrir », avec affichage d'une recette, boutons « J'aime » et « Passer », états de chargement, messages d'erreur et reprise d'un envoi non confirmé. Les appels HTTP sont centralisés dans `front/api.js`.

**Tests et vérification.**

- **Domaine :** construction des vecteurs, calculs de référence, mises à jour, sélection et départage des égalités.
- **Services :** fenêtre de sept jours, délai d'exclusion, utilisateurs distincts, réactions répétées ou contradictoires et utilités destinées à F2.
- **Persistance :** sauvegarde et relecture des propositions, réactions et états, contraintes de la base et conservation des scores après restauration.
- **Transactions :** annulation des écritures après un échec et traitement de réactions concurrentes.
- **Migration et assemblage :** conservation des propositions existantes lors de V6, génération des identifiants et raccordement des composants.
- **API :** création, relecture, réactions, entrées invalides, propriété de la proposition, absence de candidate et présence des routes dans OpenAPI.
- **Liaison F1–F2 :** préférences réelles, seuil de 15 recettes distinctes aimées et sélection d'une recette jamais présentée pour l'aventure.

La commande `.\gradlew.bat build` a terminé avec **BUILD SUCCESSFUL** avant le commit `54e29fd`.

Le parcours manuel a été vérifié dans l'application Docker avec PostgreSQL : découverte d'une recette, enregistrement d'une réaction, puis génération de 3 repas pour 2 personnes après 15 recettes distinctes aimées, validation du menu et affichage de la liste de courses.

Les tests d'intégration concernés utilisent H2 en mode PostgreSQL. Le nombre exact de tests et le taux de couverture de F1 restent à relever dans les rapports ; le nombre de tâches Gradle ne permet pas de les déduire. La conservation du modèle après redémarrage manuel du backend reste à consigner.

**Limites.** Le front utilise un utilisateur de démonstration fixe, sans authentification. Le modèle utilise la présence des ingrédients, pas leurs quantités ni les techniques de préparation. « Passer » peut traduire une préférence ponctuelle plutôt qu'un rejet durable. Les anciennes réactions restent dans l'apprentissage, même lorsqu'elles sortent du contexte de sept jours. Le dictionnaire est supposé stable pour une version du modèle. Les paramètres n'ont pas été établis comme optimaux par une comparaison expérimentale, et aucun gain chiffré de satisfaction ou de réduction du gaspillage n'est annoncé.

**Part IA / part humaine.** J'ai apporté mes idées, précisé mes attentes, intégré les fichiers, exécuté les tests et les commandes Git, transmis les erreurs rencontrées et vérifié le parcours dans l'application. J'ai également coordonné le raccordement avec le travail de mon binôme.

L'IA a contribué aux explications, à la formalisation des règles, aux traitements algorithmiques, à la production et à la correction du code et des tests, ainsi qu'à la documentation et au débogage.

Les estimations déclarées pour F1 sont :

| Compétence | Part IA estimée | Plafond |
|---|---:|---:|
| Idéation | 17 % | 30 % |
| Conception | 30 % | 30 % |
| Spécification | 78 % | 50 % |
| Algorithmique | 77 % | 40 % |
| Validation | 19 % | 20 % |
| Code | 88 % | 70 % |
| Tests | 98 % | 100 % |
| CI/CD | 80 % | 80 % |
| Rédaction | 58 % | 70 % |
| Débogage | 60 % | 60 % |

Ces valeurs sont des estimations personnelles, pas des mesures automatiques. Trois dépassements sont déclarés :

- **Spécification : 28 points** (`78 − 50`), en raison de l'assistance importante à la formalisation des règles temporelles, des cas d'erreur et des contrats entre composants.
- **Algorithmique : 37 points** (`77 − 40`), l'aide ayant porté sur les traitements et leurs corrections, au-delà de la seule explication de LinUCB.
- **Code : 18 points** (`88 − 70`), une grande partie du code ayant été produite ou corrigée avec assistance, puis intégrée et vérifiée dans le projet.

L'exécution personnelle des commandes et des tests est distinguée de la production du code. Les justifications détaillées figurent dans la fiche F1.

![Part IA par compétence pour F1](part-ia/F1-flux-recettes.svg){.araignee}

# F2 — Composition du menu (Rayane) {#f2}

**Besoin.** Les ingrédients se vendent en paquets : une recette qui demande 400 g de pâtes oblige à acheter un paquet de 500 g. Choisir des recettes qui plaisent **et** qui finissent les paquets entamés est difficile, car le reste d'un ingrédient dépend de toutes les recettes du menu à la fois. F2 compose un menu de 1 à 14 repas parmi les recettes aimées, pour le nombre de personnes choisi, puis donne la liste de courses.

**Algorithme.**

1. *Candidates* : les recettes aimées, avec leur utilité dans [0 ; 1] estimée par F1. Au-delà de 20, on en tire 20 uniformément, par un mélange de Fisher-Yates partiel. En mode « aventure », 1 ou 2 recettes jamais présentées sont tirées et imposées au menu.
2. *Objectif* : maximiser `Σ utilité − μ × restes`, avec μ = 0,35. Les restes sont la somme, sur les ingrédients, de la fraction du dernier paquet non utilisée. Les quantités sont mises à l'échelle du nombre de personnes, sommées sur le menu, puis arrondies une seule fois, en arithmétique exacte : fractions 1/D, D étant le PPCM des portions.
3. *Règle de répétition* : un plat au plus deux fois, et au plus 0, 1, 2 ou 3 plats répétés selon k.
4. *Branch-and-bound* : candidates triées par utilité décroissante, choisies par rang croissant ; chaque menu est visité une fois. La borne d'un menu partiel de j repas est `U_choisis + (k − j) × u_max_restante − μ × restes_définitifs`. Les restes définitifs sont ceux des ingrédients qu'aucune candidate restante n'utilise ; ils ne peuvent plus baisser. Une branche est coupée si sa borne ne dépasse pas le meilleur score trouvé.

Un tri par utilité ne suffit pas : l'objectif n'est pas séparable. Sur l'exemple de la fiche, le gratin, troisième par utilité, bat le curry, car il finit le paquet de pâtes de la carbonara.

**Complexité.** Le nombre de menus possibles est `Σ_r C(n, k − r) × C(k − r, r)`, soit environ 3,7 × 10⁷ pour 20 candidates et 14 repas. Au pire, le branch-and-bound les parcourt tous, comme la recherche exhaustive, en O(N × k × m). Le bilan de F2 rapporte un temps d'environ 60 ms pour le cas maximal dans les conditions de mesure utilisées. Ce résultat ne constitue pas une garantie de durée sur toutes les machines. Mémoire : O(k + I).

**Couches.**

- **BD** : `V5__menu_courant`, un menu courant par utilisateur (`menu`, `repas`, `nb_personnes`) ; formats de vente dans `ingredient.taille_paquet`.
- **Back** : module `menu`. Le catalogue et les utilisateurs sont lus par les ports des modules `catalogue` et `utilisateur`. Les préférences de F1 passent par le port `PreferencesUtilisateur`.
- **API** : `POST …/menu/apercus`, proposition non enregistrée ; `PUT …/menu`, avec une réponse 201 ou 200 ; `GET …/menu` ; `GET …/menu/liste-courses`. Les erreurs 400, 404 et 409 sont au format `problem+json`.
- **Front** : écran « Mon menu » : génération, avec ou sans aventure, validation, menu validé et liste de courses en paquets.

**Liaison avec F1.** F2 a d'abord été développée sur les données de démonstration, sans attendre F1. Un adaptateur provisoire branché sur le port `PreferencesUtilisateur` simulait les préférences à partir du catalogue : toutes les recettes comptaient comme aimées sauf les huit dernières, réservées à l'aventure, et chaque utilité était une valeur pseudo-aléatoire fixée par l'identifiant de la recette. F2 pouvait ainsi être codée, testée et démontrée seule.

Une fois sa feature terminée, Hajar a reliée les sorties de F1 aux entrées de F2. Elle a remplacée l'adaptateur provisoire par `PreferencesDepuisFlux`, qui appelle le port `ConsulterPreferencesRecettes` de F1 et convertit les identifiants. Le port de F2 et son code métier n'ont pas changé. Seule la définition des recettes « aventure » a été précisée : ce sont les recettes jamais **présentées** par F1.

La liaison a été vérifiée dans l'application lancée sous Docker. Après 33 réactions, dont 18 « J'aime », les menus proposés ne contenaient que des recettes aimées, avec les utilités estimées par LinUCB. Le mode aventure renvoyait 409, puisque toutes les recettes avaient été présentées.

**Tests (164).**

- **Domaine** : règles, calcul exact des quantités, tirage uniforme et exemple de la fiche.
- **Contrat commun** : une classe abstraite est héritée par le branch-and-bound et par la recherche exhaustive. Le branch-and-bound trouve **le même score que l'exhaustif sur 500 problèmes aléatoires** à graine fixe, et les invariants sont vérifiés sur des problèmes de taille réelle.
- **Services** : faux adaptateurs en mémoire.
- **Persistance** : sur le vrai schéma Flyway, dont le remplacement d'un menu et les contraintes de la BD.
- **API** : de bout en bout, cas d'erreur compris.
- **Vérification en vrai** : scénario complet sur PostgreSQL. Elle a révélé un défaut, corrigé : le tri non français de la liste de courses.

**Limites.** Un seul format de vente par ingrédient. Ni stock ni prix. μ est fixé arbitrairement. Le menu est optimal dans l'échantillon tiré, pas sur toutes les recettes aimées. Un seul menu est conservé, sans historique.

**Part IA / part humaine.** Les décisions de la feature ont été prises par le responsable au fil d'un échange de questions avec l'IA :

- périmètre ;
- règles de répétition et d'aventure ;
- seuils ;
- arrondi ;
- choix d'un menu courant sans semaine.

L'IA a proposé les options et la borne du branch-and-bound. Elle a rédigé la fiche et écrit le code, les tests et le front. Le responsable a relu, tranché chaque choix et testé l'application.

Plusieurs axes dépassent leur plafond, en particulier l'algorithmique, avec 80 % pour un plafond de 40 %, et la spécification, avec 70 % pour un plafond de 50 %. Le responsable explique cette assistance importante par le peu de temps disponible et par l'utilisation d'outils et d'algorithmes qui lui étaient encore peu familiers. Cette première version repose donc largement sur l'assistance de l'IA pour ces tâches.

![Part IA par compétence pour F2](part-ia/F2-composition-menu.svg){.araignee}


# Préparation de la livraison v0.2.0 {.partie}

# F3 — Choisir une recette alternative : priorité à l’empreinte carbone ou aux ingrédients de saison (Hajar) {#f3}

**Responsable :** Hajar JELTHI (`@Hajar-JLT23`).

**État :** fonctionnalité développée sur la branche
`feature/f3-alternatives-carbone-saison`.
Les tests et le parcours manuel décrits ci-dessous ont été exécutés.
L’intégration à la version commune et la préparation de la livraison
restent à finaliser.

## Besoin et scénario utilisateur

L’utilisateur souhaite comparer des recettes qu’il aime déjà
pour décider quoi cuisiner en tenant compte du carbone
ou des ingrédients de saison.

Effectuer cette comparaison à la main demande de retrouver
les ingrédients, de convertir leurs quantités, de calculer
leurs contributions carbone et de consulter un calendrier de saison.

F3 réalise ces traitements et explique les résultats.

*En tant qu’utilisateur, je souhaite comparer une recette aimée
avec mes autres recettes aimées, selon le carbone ou la saison,
afin de choisir quoi cuisiner en comprenant les différences.*

Dans l’écran « Comparer mes recettes », l’utilisateur :

1. sélectionne une recette de départ ;
2. choisit une priorité ;
3. clique sur « Comparer » ;
4. consulte les alternatives et leurs différences
   avec la recette de départ.

La priorité est soit « moins de carbone par portion »,
soit « davantage d’ingrédients de saison ».

Les deux indicateurs restent affichés lorsqu’ils sont disponibles.
Une alternative peut améliorer la priorité choisie tout en étant
moins favorable sur l’autre indicateur.

L’utilisateur reste libre de conserver sa recette initiale.

## Articulation avec F1 et F2

La recette de départ et les alternatives proviennent
des recettes aimées dans F1. Une recette est considérée
comme aimée lorsque sa dernière réaction est « J’aime ».

F3 consulte les préférences et le catalogue par les interfaces
des modules existants.

Elle fonctionne dans un écran séparé, sans nécessiter
la création d’un menu.

Consulter une alternative ne modifie ni les réactions de F1,
ni son apprentissage, ni le menu de F2.
Cette version ne propose pas de remplacement automatique
d’une recette dans le menu.

Contrairement à la génération du menu dans F2,
F3 n’exige pas quinze recettes aimées.
Avec une seule recette aimée, ses indicateurs sont consultables,
mais aucune autre recette ne peut être proposée.

## Calculs et sélection des alternatives

### Carbone estimé par portion

Les quantités sont converties en kilogrammes.
Pour chaque ingrédient, la masse est multipliée
par son facteur carbone.

Les contributions sont additionnées, puis divisées
par le nombre de portions de la recette :

    Carbone par portion =
    somme des masses en kg × facteurs correspondants
    ÷ nombre de portions

Dans cette formule, chaque masse est multipliée
par le facteur de son propre ingrédient avant la somme.

Le résultat est exprimé en kg CO2e par portion.
Il s’agit d’une estimation liée aux références retenues,
pas d’une mesure exacte du plat réellement préparé.

### Proportion d’ingrédients de saison

Le calcul concerne les fruits et légumes frais
du périmètre retenu.

Chaque ingrédient distinct concerné compte une fois,
sans pondération par son poids :

    Pourcentage de saison =
    nombre d’ingrédients concernés qui sont de saison
    ÷ nombre total d’ingrédients concernés
    × 100

Par exemple, deux ingrédients de saison sur trois
correspondent à environ 66,7 %.

Les ingrédients explicitement hors du périmètre,
comme les pâtes ou le fromage, ne sont pas comptés
comme des ingrédients hors saison.

Le mois courant est déterminé dans le fuseau `Europe/Paris`
et affiché dans l’interface.

### Règles de sélection

Pour la priorité carbone, une alternative doit avoir
une estimation strictement inférieure à celle de la référence.
Les résultats sont classés par carbone croissant.

Pour la priorité saison, une alternative doit avoir
une proportion strictement supérieure à celle de la référence.
Les résultats sont classés par proportion décroissante.

La référence est toujours exclue des alternatives.
En cas d’égalité entre alternatives, leur identifiant numérique
croissant détermine un ordre stable.

La sélection utilise les valeurs avant les arrondis d’affichage.

Le traitement repose sur des calculs, un filtrage et un tri.
Il n’utilise pas d’algorithme de Pareto et ne combine pas
les deux indicateurs dans une note globale.

### Complexité

Pour R recettes aimées et L lignes d’ingrédients,
le traitement métier demande un temps de l’ordre de :

    O(L + R log R)

La mémoire utilisée est de l’ordre de :

    O(R + L)

Ces estimations supposent des recherches par identifiant
de coût moyen constant et des opérations numériques de coût borné.
Elles ne constituent pas une mesure de durée et n’estiment
pas les temps réseau ou les accès SQL.

## Données, sources et informations manquantes

Les sources ont des rôles distincts.

| Source | Rôle dans F3 |
|---|---|
| AGRIBALYSE v3.2, ADEME | Facteurs carbone en kg CO2e par kg d’aliment |
| Calendrier ADEME, référence 011910, septembre 2022 | Mois de saison |
| Fichier canadien sur les éléments nutritifs, références FCEN 2015 utilisées | Conversion de certaines pièces et de certains volumes en masses |

Le FCEN ne fournit donc pas les facteurs carbone.
Il permet, par exemple, d’associer une masse de référence
à une tomate comptée à l’unité.

Les conversions restent des hypothèses de calibre.
Elles ne représentent pas nécessairement les produits réellement
achetés par l’utilisateur.

Les correspondances, les versions et les liens des sources
sont conservés avec les références.
La fiche F3 explique également le choix du FCEN
et la référence française CTIFL examinée pour la tomate.

Les références sont enregistrées dans la base.
Aucun appel à un site externe n’est nécessaire
pendant une comparaison.

### Traitement des informations manquantes

Si un facteur ou une conversion indispensable manque,
le carbone de toute la recette est indiqué comme indisponible.
Une somme partielle n’est pas présentée comme un résultat complet.

Pour la saison, trois situations sont distinguées :

- **0 % :** les données sont connues, mais aucun ingrédient
  concerné n’est de saison ;
- **non applicable :** aucun ingrédient n’entre dans le périmètre ;
- **indisponible :** une information nécessaire manque.

Une absence de données n’est jamais transformée en zéro.

L’absence du second indicateur ne bloque pas une comparaison
possible sur la priorité choisie. Par exemple, une recette
peut être proposée pour sa saison même si son carbone
est indisponible.

## Réalisation dans les quatre couches

### Base de données

La migration `V7__comparaison_recettes.sql` ajoute :

- `comparaison_reference`, pour les facteurs, les conversions,
  les statuts et les sources ;
- `comparaison_mois_saison`, pour les mois documentés.

Les contraintes contrôlent notamment les valeurs numériques,
les sources exigées, les mois autorisés et l’absence de doublons.

Le script `R__references_f3.sql` renseigne les références
du catalogue de démonstration avec le profil `demo`.

### Back Java

Le module `comparaison` sépare les responsabilités :

- `CalculateurCarbone` calcule le carbone par portion ;
- `CalculateurSaison` calcule le statut et la proportion de saison ;
- `SelectionneurAlternatives` filtre et classe les recettes ;
- `ServiceComparaison` rassemble les préférences, le catalogue
  et les références ;
- les adaptateurs assurent les lectures en base et les échanges HTTP.

Les calculs du domaine restent indépendants de Spring,
de la base et de l’écran.

### API REST

Les deux points d’accès sont :

    GET /api/v1/utilisateurs/{utilisateurId}/comparaisons/recettes

    GET /api/v1/utilisateurs/{utilisateurId}/comparaisons/recettes/{recetteId}/alternatives?priorite=CARBONE

La priorité peut être `CARBONE` ou `SAISON`.

Les réponses distinguent un critère indisponible
d’une comparaison possible sans alternative trouvée.

Les codes prévus sont :

- 200 pour une consultation traitée ;
- 400 pour une demande invalide ;
- 404 pour un utilisateur inconnu ou une référence absente
  des recettes aimées disponibles.

Les erreurs utilisent le format `application/problem+json`.
Les routes sont documentées dans OpenAPI.

### Front

L’écran « Comparer mes recettes » reprend la présentation
du front existant.

Il propose la sélection de la référence et de la priorité,
le lancement de la comparaison, les résultats,
les différences et les explications des indicateurs.

Il gère aussi le chargement, l’absence de recettes,
les résultats vides et les erreurs.

Le front consomme l’API sans accès direct à la base.

## Tests et vérification

### Tests automatisés

La version examinée comprend 74 tests propres à F3 :

| Catégorie | Nombre | Principaux éléments vérifiés |
|---|---:|---|
| Domaine | 36 | Calculs, conversions, saison, sélection, égalités et données manquantes |
| Service | 10 | Assemblage des données, recettes aimées par utilisateur et mois de Paris |
| Persistance | 10 | Lecture des références, sources, mois et contraintes |
| Données de démonstration | 7 | Chargement, calculs attendus et absence de doublons |
| API REST | 11 | Réponses, erreurs, OpenAPI et conservation du menu et des réactions |
| **Total F3** | **74** | **46 tests unitaires et 28 tests d’intégration** |

Les rapports des tests F3 vérifiés indiquent zéro échec,
zéro erreur et zéro test ignoré.

Ce total n’inclut pas les tests d’architecture
ni les tests des autres fonctionnalités.

La commande `.\gradlew.bat build` a également terminé
avec `BUILD SUCCESSFUL` pendant le développement.

Le pourcentage de couverture F3 reste à relever dans le rapport
correspondant à la version livrée. Il n’est pas déduit
du nombre de tests ou du succès du build.

### Vérifications manuelles

Le parcours a été essayé dans l’application lancée avec Docker :

- comparaison selon le carbone ;
- comparaison selon la saison ;
- affichage des deux indicateurs et de leurs différences ;
- affichage d’un carbone indisponible ;
- affichage d’une saison non applicable ;
- conservation du menu après comparaison et actualisation.

Ces résultats concernent les états testés.
La version commune devra être vérifiée après intégration.

## Limites

Les résultats dépendent des références, des correspondances
entre aliments et des conversions.

L’origine réelle, le calibre et le mode de production
des produits achetés ne sont pas connus.
La cuisson propre à chaque recette n’est pas calculée séparément.

La saison compte les ingrédients distincts concernés,
sans pondération par leur poids.

Les alternatives sont des recettes aimées,
mais pas nécessairement des plats similaires.
La comparaison ne tient pas compte des calories,
du prix ou du temps de préparation.

Certaines données restent absentes :
facteurs carbone des champignons et de la ricotta,
certaines conversions de quantité et calendrier
de la pomme de terre.

Un nouvel ingrédient nécessite une référence adaptée.
L’application signale les informations manquantes.

Le front utilise l’utilisateur de démonstration.
F3 n’ajoute pas de système d’authentification.

## Part IA / part humaine

### Ma contribution

J’ai choisi et précisé le fonctionnement de F3,
notamment l’utilisation des recettes aimées,
le choix d’une priorité et l’écran séparé du menu.

Avant d’intégrer les fichiers proposés, je demandais
des explications sur leur rôle, leur fonctionnement
et les choix effectués.

Mon travail ne se limitait donc pas à copier les fichiers :
je cherchais à comprendre comment ils fonctionnaient ensemble
dans l’application et j’apportais des modifications ponctuelles.

J’ai également échangé avec mon binôme, intégré les fichiers,
exécuté les commandes et les tests, puis vérifié
le parcours dans l’application.

Je distingue mon travail de compréhension, d’adaptation
et de vérification de la rédaction initiale des fichiers,
largement assistée par l’IA.

### Assistance de ChatGPT

ChatGPT a contribué à la formalisation des règles,
à la recherche et à l’explication des références,
à la production d’une part importante du code et des tests,
au débogage et à la rédaction de la documentation.

L’assistance algorithmique concerne les calculs des indicateurs,
le filtrage et le classement. L’absence de Pareto ne signifie
pas une absence de traitement algorithmique.

La configuration CI/CD existante est réutilisée.
L’estimation sur cet axe concerne l’assistance déclarée
pour le travail lié à F3 ; elle ne signifie pas qu’une nouvelle
chaîne CI/CD a été entièrement développée pour cette fonctionnalité.

### Estimations déclarées

Les valeurs suivantes sont mes estimations personnelles.
Elles ne résultent pas d’une mesure automatique.

Elles décrivent la contribution estimée à chaque activité,
pas une note de compréhension ou de maîtrise.

Pour F3, les plafonds reprennent ceux du modèle de fiche fourni.
Les déclarations historiques de F1 et F2 conservent
leurs plafonds propres, indiqués dans leurs bilans.

| Compétence | Part IA | Plafond |
|---|---|---|
| Idéation | 10 % | 30 % |
| Conception | 30 % | 30 % |
| Spécification | 79 % | 40 % |
| Algorithmique | 65 % | 30 % |
| Validation | 15 % | 20 % |
| Code | 89 % | 70 % |
| Tests | 89 % | 60 % |
| CI/CD | 89 % | 80 % |
| Rédaction | 68 % | 70 % |
| Débogage | 60 % | 70 % |

### Dépassements et explications

Cinq estimations dépassent les plafonds retenus pour F3 :

- **Spécification : 39 points, soit 79 − 40.**
  L’assistance a été importante pour formaliser les règles,
  les cas particuliers et les réponses API.

- **Algorithmique : 35 points, soit 65 − 30.**
  ChatGPT a contribué à définir et écrire les calculs,
  le filtrage, les comparaisons et le classement.

- **Code : 19 points, soit 89 − 70.**
  Une grande partie des fichiers a été proposée avec assistance,
  puis étudiée, intégrée et ponctuellement modifiée.

- **Tests : 29 points, soit 89 − 60.**
  L’assistance a porté sur les cas à couvrir et la rédaction
  d’une grande partie des tests.

- **CI/CD : 9 points, soit 89 − 80.**
  L’estimation déclarée traduit une forte assistance
  pour les opérations concernées, dans le cadre
  de la configuration existante.

Mes demandes d’explication et mes vérifications personnelles
sont prises en compte sans masquer cette assistance.

L’exécution des tests et la vérification de l’application
sont distinguées de la production des fichiers de tests.

![Part IA par compétence pour F3](part-ia/F3-alternatives-carbone-saison.svg){.araignee}

## Fiche détaillée

Les règles, les exemples de calcul, les références précises,
les invariants et les tests sont détaillés dans la fiche :

[F3 — Choisir une recette alternative : priorité carbone ou saison](features/v0.2.0-F3-alternatives-carbone-saison.md).