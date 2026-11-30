---
title: "MenuSwipe"
subtitle: "Dossier de projet — M1 MIAGE Apprentissage — v0.1.0"
author:
  - Hajar JELTHI, Rayane KACHBI
date: 30 novembre 2026
---

<!--
Dossier du projet, mis à jour à chaque livraison (R1 : lancement, R2 : v0.1.0).
Les choix qui ne sont pas encore implémentés restent prévisionnels et pourront évoluer.
Compilation : make -C doc
-->

# Lancement du projet {.partie .sans-saut}

# Équipe, comptes développeurs et dépôt

L'équipe est actuellement composée de deux membres. Ce binôme, en dessous de l'effectif de 3 à 5 personnes prévu par les consignes, a été validé par M. Poizat. Chaque membre prend en charge ses fonctionnalités de bout en bout, de la conception à l'interface utilisateur. Les pull requests font l'objet d'une relecture croisée.

| Membre | Compte GitHub | Email des commits |
|---|---|---|
| Hajar JELTHI | [@Hajar-JLT23](https://github.com/Hajar-JLT23) | jelthihajar@gmail.com |
| Rayane KACHBI | [@Rayanekachbi](https://github.com/Rayanekachbi) | kachbirayane27@gmail.com |

Les adresses indiquées correspondent aux emails utilisés pour les commits. L'association de chaque adresse à son compte GitHub devra être vérifiée par les membres.

- **Dépôt GitHub :** https://github.com/Rayanekachbi/menuswipe
- **Page du projet :** https://rayanekachbi.github.io/menuswipe/

La composition de l'équipe est celle retenue à ce stade. Toute évolution éventuelle sera répercutée dans le document.

# Projet et caractère innovant

**Problème et public visé.** MenuSwipe s'adresse principalement aux étudiants et aux actifs qui souhaitent organiser leurs repas en tenant compte de leurs goûts. Préparer ses repas, qu'il s'agisse d'un seul dîner ou de toute une semaine, implique plusieurs décisions liées : choisir des recettes, estimer les achats nécessaires et organiser la préparation.

Le projet cherche à faciliter ces décisions et à limiter les achats inutiles ainsi que les restes alimentaires. Il ne vise toutefois pas à garantir une absence totale de gaspillage.

**Proposition.** MenuSwipe proposera une découverte de recettes sous forme de cartes que l'utilisateur pourra apprécier ou rejeter. Ces réactions auront vocation à faire évoluer les recommandations. L'utilisateur pourra ensuite composer, à partir des recettes qu'il a aimées, un menu de 1 à 14 repas adapté à sa situation : repas du soir seulement, invités, colocation… Il peut à tout moment remplacer son menu par un nouveau, d'un seul repas comme de quatorze.

Un « j'aime » exprime une préférence, sans ajouter la recette au menu.

**Entité pivot : le menu hebdomadaire.** Le menu constitue le point de convergence des fonctionnalités envisagées. Les recettes qui le composent serviront de base aux calculs de quantités et à la liste de courses, et de point d'appui aux fonctionnalités suivantes. Une recette pourra notamment être favorisée parce qu'elle réutilise un ingrédient déjà nécessaire à un autre repas.

**Caractère innovant recherché.** L'intérêt du projet réside dans l'association entre découverte personnalisée et planification globale. MenuSwipe ne doit pas seulement enregistrer des recettes ou afficher des listes : l'application a vocation à calculer des recommandations et des sélections de repas à partir de règles explicites.

La comparaison détaillée avec les solutions existantes reste à réaliser. À ce stade, l'équipe ne revendique donc pas une nouveauté absolue, mais cherche à proposer une combinaison cohérente de fonctionnalités autour du menu hebdomadaire.

Les recettes utilisées pour les démonstrations sont des données de démonstration. Mais une prochaine feature s'occupera de récupérer les données de vrai sites de cuisine.

# Scénarios d'usage

Les scénarios suivants décrivent les usages couverts par les fonctionnalités de la v0.1.0.

1. **F1 — Découverte de recettes.** En tant qu'utilisateur, je souhaite apprécier ou rejeter des recettes afin d'obtenir progressivement un flux de suggestions adapté à mes goûts et aux recettes que j'ai aimées récemment.

2. **F2 — Composition du menu.** En tant qu'utilisateur, je souhaite choisir un nombre de repas (de 1 à 14) et un nombre de personnes afin d'obtenir un menu de recettes à mon goût qui limite le gaspillage des restes de paquets.

Les scénarios des fonctionnalités suivantes seront rédigés au moment où elles seront choisies (voir les pistes dans le plan des features).

# Plan des features

Le développement est organisé en trois itérations. Avec deux membres, le plan prévoit une fonctionnalité par membre et par itération, soit six fonctionnalités majeures. Les deux premières sont définies ; les quatre suivantes seront décidées au fur et à mesure.

Chaque fonctionnalité doit traverser les quatre dimensions du projet : base de données, back-end, API REST et front-end. Elle devra également comporter une migration Flyway, un traitement métier reposant sur un algorithme identifié, des endpoints et un scénario démontrable.

Chaque membre réalise ses fonctionnalités de bout en bout. Les choix de conception et les pull requests font l'objet d'une relecture croisée.

Les affectations et les dates ci-dessous constituent une première planification. Elles pourront être ajustées selon l'avancement, les difficultés techniques et les éventuelles consignes de l'équipe enseignante.

| Version prévisionnelle | Hajar JELTHI | Rayane KACHBI |
|---|---|---|
| **v0.1.0** — 24 novembre | **F1 — Flux adaptatif de recettes.** Proposition de recettes une à une, apprentissage à partir des réactions « J'aime » / « Je passe » et du contexte des recettes aimées sur les sept derniers jours. Algorithme : LinUCB, avec un modèle par utilisateur. | ✔ **F2 — Composition du menu hebdomadaire.** Sélection de 1 à 14 repas parmi les recettes aimées dans F1, afin de maximiser le plaisir de manger des repas à son goût tout en minimisant le gaspillage des restes, puis calcul de la liste de courses. Algorithme : branch-and-bound. |
| **v0.2.0** — 8 décembre | *À redéfinir.* | *À redéfinir.* |
| **v1.0.0** — 19 janvier | *À redéfinir.* | *À redéfinir.* |

✔ livrée en v0.1.0 (voir la section [F2](#f2)).

**Périmètre fonctionnel prévisionnel**

- **F1 — Découverte :** proposer des recettes en tenant compte des réactions de l'utilisateur et des recettes aimées sur les sept derniers jours. Le choix de LinUCB est précisé et évalué dans la fiche de fonctionnalité.
- **F2 — Composition :** sélectionner de 1 à 14 repas parmi les recettes aimées, en maximisant l'utilité estimée par F1 et en pénalisant les restes dus aux formats de vente des ingrédients, puis calculer la liste de courses adaptée au nombre de personnes.

**Pistes pour les versions v0.2.0 et v1.0.0**

Les fonctionnalités suivantes ne sont pas encore arrêtées. L'équipe préfère tester d'abord certaines idées (faisabilité, intérêt pour l'utilisateur, algorithme identifiable) avant de les retenir. Les pistes étudiées à ce stade :

- **Swipe d'ingrédients :** l'utilisateur aime ou rejette directement des ingrédients, ce qui affine ses préférences plus vite que recette par recette et peut enrichir le modèle de F1.
- **Catégorisation des recettes par IA :** un modèle de classification étiquette chaque recette, par exemple selon sa complexité de préparation ou son niveau de prix indicatif sur trois niveaux, d'abordable à cher. Les étiquettes s'affichent sur les cartes et peuvent servir de filtres dans le flux ou dans le menu.
- **Récupération de recettes depuis des sites de cuisine :** un adaptateur par site interroge la source à la demande. Seuls le nom, le lien et les ingrédients sont conservés, le contenu protégé restant sur le site d'origine.
- **Ajout direct au menu** depuis une carte du flux.
- **Plusieurs formats de vente par ingrédient**, avec le choix de la combinaison de paquets qui laisse le moins de restes.

**Cohérence entre les fonctionnalités**

Les fonctionnalités doivent s'appuyer sur un modèle métier commun, organisé autour du menu hebdomadaire, des repas, des recettes, des ingrédients et des quantités. Les modules devront échanger au moyen de ports définis afin de limiter leur couplage.

**Limites et validation**

Les algorithmes et leurs modalités d'utilisation restent prévisionnels. Chaque fiche de fonctionnalité devra préciser la complexité, les alternatives étudiées, les invariants et les limites de l'approche retenue.

Certaines recherches combinatoires pourront nécessiter des bornes afin de conserver des temps de calcul raisonnables. Les approches heuristiques envisagées ne garantissent pas nécessairement une solution optimale.

Les tests devront notamment couvrir les invariants métier, les cas limites des algorithmes et les exclusions de recettes. Des graines fixes et de petites instances de référence pourront être utilisées pour rendre les résultats reproductibles.

# Architecture

**Vue d'ensemble :**

```text
┌─────────────────────────────┐
│       Front-end             │
│       HTML / CSS / JS       │
└──────────────┬──────────────┘
               │ API REST
               ▼
┌─────────────────────────────┐
│       Adaptateur REST       │
│       Contrôleurs / DTO     │
└──────────────┬──────────────┘
               │
               ▼
┌─────────────────────────────┐
│       Application           │
│       Cas d'utilisation     │
│       Ports / Services      │
└──────────────┬──────────────┘
               │
               ▼
┌─────────────────────────────┐
│       Domaine métier        │
│       Règles / Algorithmes  │
└─────────────────────────────┘
               ▲
               │ Ports
┌──────────────┴──────────────┐
│       Adaptateur JPA        │
│       Persistance           │
└──────────────┬──────────────┘
               │
               ▼
┌─────────────────────────────┐
│       PostgreSQL            │
└─────────────────────────────┘
```

Chaque module fonctionnel du back reproduit cette architecture.

**Modules réalisés pour F2**

| Module | Rôle | Tables |
|---|---|---|
| `catalogue` | Lecture des recettes et des ingrédients, par le port `ConsulterCatalogue`. | `recette`, `ingredient`, `recette_ingredient` |
| `utilisateur` | Lecture des utilisateurs, par le port `ConsulterUtilisateurs`. | `utilisateur` |
| `menu` | Composition du menu, menu validé, liste de courses. | `menu`, `repas` |

**Technologies**

| Couche ou usage | Technologies | Rôle |
|---|---|---|
| Front-end | HTML, CSS, JavaScript natif | Interface utilisateur dans le dossier `front/`, consommant uniquement l'API REST. |
| API REST | Spring Boot 4, Spring MVC, OpenAPI | Exposition des fonctionnalités sous `/api/v1`, documentation avec Swagger UI et gestion des erreurs au format RFC 9457 (`application/problem+json`). |
| Back-end | Java 21, Spring Boot 4, Spring Data JPA, Bean Validation | Mise en œuvre des cas d'utilisation, règles métier et adaptateurs. |
| Base de données | PostgreSQL 17 ; H2 pour les tests | Stockage des données et migrations Flyway, avec une migration prévue par fonctionnalité. |
| Qualité et tests | JUnit 5, AssertJ, ArchUnit, JaCoCo, Codecov, SonarCloud | Tests automatisés, couverture, contrôle des règles d'architecture et analyse de qualité. |
| Intégration continue | GitHub Actions | Automatisation progressive du build, des tests et des contrôles. |
| Conteneurisation | Docker, Docker Compose | `docker compose up -d --build` lance trois conteneurs : PostgreSQL, le back (image construite par le `Dockerfile`, profil `demo`) et le front (nginx). |

Ces versions et outils pourront être adaptés en fonction des contraintes de compatibilité et des besoins rencontrés.

**Architecture hexagonale**

Chaque module distingue quatre responsabilités :

- `domain` : règles métier et objets du domaine, sans dépendance à Spring ;
- `application` : cas d'utilisation, ports et services applicatifs ;
- `adapter` : adaptateurs techniques, notamment REST et JPA ;
- `config` : assemblage et configuration des composants.

Les dépendances sont orientées vers le domaine. Quatre règles ArchUnit le vérifient à chaque build :

- le domaine ne dépend ni de Spring ni des autres couches ;
- l'application ne dépend ni des adaptateurs ni du framework ;
- les adaptateurs entrants et sortants s'ignorent.

Les modules communiquent par leurs ports : F2 lit par exemple le catalogue par `ConsulterCatalogue`, jamais par ses tables. Cette dernière règle n'est pas encore vérifiée par ArchUnit.

**Modèle métier commun**

Le socle de données envisagé comprend les menus, les repas, les recettes, les ingrédients et les quantités associées. Les quantités sont exprimées dans l'unité de base de chaque ingrédient (gramme, millilitre ou pièce), et un format de vente (taille de paquet) permet de calculer les achats et les restes.

Les achats sont comptés en paquets entiers. Les restes sont évalués par ingrédient, comme la part du dernier paquet entamé qui n'est pas utilisée.

**Initialisation et données de démonstration**

Le processus d'initialisation du dépôt fourni dans le cadre du projet a été suivi. Les éléments d'exemple issus du template ont été retirés afin de repartir d'une base propre pour MenuSwipe.

Le schéma du socle commun, de F1 et de F2 est créé par des migrations Flyway. Un jeu de démonstration est chargé par le profil `demo` : le script SQL répétable et idempotent `src/main/resources/db/demo/R__donnees_demo.sql` insère un utilisateur, 40 ingrédients (avec leur format de vente, sauf ceux qui s'achètent à l'unité) et 33 recettes. Avec ce jeu, le scénario de F2 se joue de bout en bout.

**Qualité du code et sécurité**

Les principes visés sont notamment :

- appliquer les principes Clean Code et SOLID ;
- privilégier des objets valeur immuables lorsque cela est pertinent ;
- protéger les invariants métier dès la construction des objets ;
- utiliser des patrons de conception tels que Strategy ou Adapter uniquement lorsqu'ils répondent à un besoin réel ;
- valider les données entrantes et utiliser des requêtes paramétrées ;
- éviter l'exposition de secrets et de données sensibles dans le dépôt.

Les contrôles automatisés et l'analyse SonarCloud seront intégrés au processus de développement. L'objectif est de maintenir une qualité vérifiable, avec un quality gate satisfaisant avant les livraisons concernées.

**Livraison et intégration continue**

La chaîne d'intégration continue a vocation à exécuter progressivement la compilation, les tests, les contrôles de couverture et la génération de la documentation. Les tags de version `v*` pourront être associés à la production des livrables, notamment le JAR et le PDF du dossier.

Le site du projet est publié à l'adresse suivante : https://rayanekachbi.github.io/menuswipe/.

Les tests automatisés tournent sur H2 en mode PostgreSQL. La compatibilité avec PostgreSQL 17 a été vérifiée manuellement pour la v0.1.0 : migrations V1 à V5, jeu de démonstration et scénario complet de F2, lancés avec Docker Compose.

# Démarche pour chaque feature

Chaque fonctionnalité suivra une démarche commune, découpée en étapes successives. Les étapes seront réalisées dans l'ordre : une étape ne sera considérée comme terminée qu'après vérification de ses critères et validation de la précédente.

| Étape | Travail prévu | Critère de fin envisagé |
|---|---|---|
| **1. Idéation et conception** | Définir le besoin et le scénario utilisateur, étudier l'algorithme, sa complexité et ses alternatives, identifier les impacts sur la base de données et l'API. Créer une issue et une fiche dans `doc/features/`. | La fiche est relue et validée par l'autre membre de l'équipe. |
| **2. Back-end** | Réaliser la migration de base de données, les objets du domaine, les ports, les services applicatifs, les adaptateurs de persistance et leur assemblage. | La compilation passe et les règles d'architecture prévues sont respectées. |
| **3. Tests** | Tester l'algorithme, les cas limites, les invariants et les propriétés attendues. Utiliser des graines fixes, des faux adaptateurs et des tests de persistance lorsque cela est nécessaire. | Le build passe et les critères fonctionnels et techniques identifiés sont couverts par des tests. |
| **4. API REST** | Exposer les cas d'utilisation par des endpoints, définir les DTO, valider les entrées, gérer les erreurs et documenter l'API avec OpenAPI. | Les tests API passent et les endpoints sont consultables dans Swagger UI. |
| **5. Front-end** | Développer les écrans qui consomment uniquement l'API REST et réaliser le scénario utilisateur de bout en bout. | Le scénario est vérifié, la pull request est relue et la fiche de fonctionnalité est complétée. |

La fiche de chaque fonctionnalité précisera également l'algorithme retenu, sa complexité, les choix alternatifs, les tests réalisés et les résultats obtenus. Un graphe araignée relatif à l'utilisation de l'IA pourra y être associé selon le protocole décrit ci-dessous.

# Protocole d'usage de l'IA

**Principe général : l'IA assiste, l'humain reste l'auteur.**

L'intelligence artificielle peut être utilisée comme outil d'aide à la compréhension, à la réflexion et à la production. Elle ne remplace pas les décisions des membres de l'équipe. Chaque étudiant doit être capable d'expliquer, de comprendre, de modifier et de reproduire sans assistance le travail réalisé dans le cadre de ses fonctionnalités.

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

Chaque pull request devra comporter une section « Usage de l'IA » lorsque celle-ci a été utilisée. Cette section précisera :

- l'outil utilisé ;
- l'objet des demandes adressées à l'IA ;
- les éléments repris, modifiés ou rejetés ;
- les vérifications et validations humaines effectuées.

L'objectif est de rendre l'utilisation de l'IA transparente et de permettre de distinguer l'assistance reçue du travail effectivement réalisé et vérifié par les membres de l'équipe.

**Suivi de la contribution de l'IA**

Chaque feature a son propre graphe de répartition entre contribution de l'IA et contribution humaine, généré depuis `doc/part-ia/<feature>.json` et présenté dans sa section. Le graphe du projet, moyenne des features, sera établi en fin de projet à partir de `doc/part-ia.json`. Les axes sont communs à toutes les équipes et ne doivent pas être modifiés. Les valeurs de contribution et les plafonds sont renseignés et discutés par l'équipe, à partir des usages réellement observés.

Les valeurs déclarées à la v0.1.0 de F2 portent sur le travail réalisé par Rayane Kachbi pour la F2. Elles sont mises à jour à chaque livraison pour chaque feature, à partir des usages réellement observés et des sections « Usage de l'IA » des pull requests.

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
| F2 Composition du menu | Rayane | branch-and-bound | `V5__menu_courant` | `…/menu`, `…/menu/apercus`, `…/menu/liste-courses` | 164 | 98 % |

L'application complète se lance par `docker compose up -d --build` (PostgreSQL, back et front). La fiche complète est dans `doc/features/v0.1.0-F2-composition-menu.md`.

# F2 — Composition du menu (Rayane) {#f2}

**Besoin.** Les ingrédients se vendent en paquets : une recette qui demande 400 g de pâtes oblige à acheter un paquet de 500 g. Choisir des recettes qui plaisent **et** qui finissent les paquets entamés est difficile, car le reste d'un ingrédient dépend de toutes les recettes du menu à la fois. F2 compose un menu de 1 à 14 repas parmi les recettes aimées, pour le nombre de personnes choisi, puis donne la liste de courses.

**Algorithme.**

1. *Candidates* : les recettes aimées, avec leur utilité dans [0 ; 1] estimée par F1. Au-delà de 20, on en tire 20 uniformément (mélange de Fisher-Yates partiel). En mode « aventure », 1 ou 2 recettes jamais swipées sont tirées et imposées au menu.
2. *Objectif* : maximiser `Σ utilité − μ × restes`, avec μ = 0,35. Les restes sont la somme, sur les ingrédients, de la fraction du dernier paquet non utilisée. Les quantités sont mises à l'échelle du nombre de personnes, sommées sur le menu, puis arrondies une seule fois, en arithmétique exacte (fractions 1/D, D étant le PPCM des portions).
3. *Règle de répétition* : un plat au plus deux fois, et au plus 0, 1, 2 ou 3 plats répétés selon k.
4. *Branch-and-bound* : candidates triées par utilité décroissante, choisies par rang croissant (chaque menu est visité une fois). La borne d'un menu partiel de j repas est `U_choisis + (k − j) × u_max_restante − μ × restes_définitifs`. Les restes définitifs sont ceux des ingrédients qu'aucune candidate restante n'utilise ; ils ne peuvent plus baisser. Une branche est coupée si sa borne ne dépasse pas le meilleur score trouvé.

Un tri par utilité ne suffit pas : l'objectif n'est pas séparable. Sur l'exemple de la fiche, le gratin, 3e par utilité, bat le curry, car il finit le paquet de pâtes de la carbonara.

**Complexité.** Le nombre de menus possibles est `Σ_r C(n, k − r) × C(k − r, r)`, soit environ 3,7 × 10⁷ pour 20 candidates et 14 repas. Au pire, le branch-and-bound les parcourt tous, comme la recherche exhaustive, en O(N × k × m). En pratique, le cas maximal se calcule en environ 60 ms. Mémoire : O(k + I).

**Couches.**

- **BD** : `V5__menu_courant`, un menu courant par utilisateur (`menu`, `repas`, `nb_personnes`) ; formats de vente dans `ingredient.taille_paquet`.
- **Back** : module `menu`. Le catalogue et les utilisateurs sont lus par les ports des modules `catalogue` et `utilisateur`. Les préférences de F1 passent par le port `PreferencesUtilisateur`.
- **API** : `POST …/menu/apercus` (proposition non enregistrée), `PUT …/menu` (201 ou 200), `GET …/menu`, `GET …/menu/liste-courses`, avec les erreurs 400, 404 et 409 en `problem+json`.
- **Front** : écran « Mon menu » : génération (avec ou sans aventure), validation, menu validé et liste de courses en paquets.

**Tests (164).**

- **Domaine** : règles, calcul exact des quantités, tirage uniforme, et l'exemple de la fiche.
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

L'IA a proposé les options et la borne du branch-and-bound. Elle a rédigé la fiche, et écrit le code, les tests et le front. Le responsable a relu, tranché chaque choix et testé l'application. Plusieurs axes dépassent leur plafond, en particulier l'Algorithmique (80 % pour un plafond de 40 %) et la Spécification (70 % pour 50 %), ettant donné le peu de temps disponible ainsi que l'utilisations d'outils et d'algorithmes qui me sont inconnu, les pilliers de cette première release comptent grandement sur l'IA.

![](part-ia/F2-composition-menu.svg){.araignee}

