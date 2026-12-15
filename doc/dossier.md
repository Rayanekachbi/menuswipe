
---
title: "MenuSwipe"
subtitle: "Dossier de projet — M1 MIAGE Apprentissage — v0.2.0 — préparation"
author:
  - Hajar JELTHI, Rayane KACHBI
date: "14 décembre 2026"
---

<!--
Nous mettons ce dossier à jour à chaque livraison (R1, lancement du projet, R2, v0.1.0, et R3, v0.2.0).
Les choix de conception peuvent encore évoluer au cours du développement.
Compilation avec make -C doc
-->

# Lancement du projet {.partie .sans-saut}

# Équipe, comptes développeurs et dépôt

Nous travaillons en binôme sur MenuSwipe. M. Poizat a validé cette organisation, bien que les consignes prévoient des équipes de trois à cinq personnes. Chacun prend en charge ses fonctionnalités depuis la conception jusqu’à l’interface utilisateur. Nous avons prévu de relire mutuellement nos choix de conception et nos pull requests.

| Membre | Compte GitHub | Email des commits |
|---|---|---|
| Hajar JELTHI | [@Hajar-JLT23](https://github.com/Hajar-JLT23) | jelthihajar@gmail.com |
| Rayane KACHBI | [@Rayanekachbi](https://github.com/Rayanekachbi) | kachbirayane27@gmail.com |

Nous utilisons les adresses indiquées dans le tableau pour nos commits. Il reste à chacun à vérifier que GitHub associe bien son adresse à son compte.

- **Dépôt GitHub** — <https://github.com/Rayanekachbi/menuswipe>
- **Page du projet** — <https://rayanekachbi.github.io/menuswipe/>

# Projet et caractère innovant

**Problème et public visé.** Lorsqu’on choisit une recette pour le dîner, on pense d’abord à ce qu’on a envie de manger. La question des quantités se pose souvent au moment des courses. Si la recette demande 400 g de pâtes et que le magasin vend des paquets de 500 g, que faire des 100 g restants ? Une deuxième recette peut permettre de les utiliser, à condition qu’elle plaise aussi aux personnes qui partageront le repas.

MenuSwipe s’adresse en particulier aux étudiants et aux actifs qui souhaitent organiser leurs repas en tenant compte de leurs goûts et des quantités qu’ils devront acheter. Nous cherchons à limiter les achats inutiles et les restes, sans pouvoir garantir que chaque paquet sera entièrement utilisé.

**Proposition.** L’application présente les recettes une à une. L’utilisateur peut choisir « J’aime » ou « Passer ». À mesure qu’il répond, les suggestions évoluent. Il peut ensuite composer un menu de 1 à 14 repas pour le nombre de personnes de son choix, puis consulter la liste de courses. Il peut aussi comparer deux recettes qu’il aime en fonction de leur empreinte carbone par portion ou de la saison des fruits et légumes qu’elles contiennent.

**Point de convergence : le menu courant.** Le menu rassemble les recettes que l’utilisateur a retenues. Il sert à calculer les quantités à acheter et les restes prévisibles. L’utilisateur choisit le nombre de repas sans avoir à les répartir sur une semaine précise. Lorsqu’il valide un nouveau menu, celui-ci remplace le précédent.

Le bouton « J’aime » permet d’exprimer une préférence sans s’engager à cuisiner le plat. Cette distinction permet à l’utilisateur de découvrir des recettes dans F1 et de les comparer dans F3 avant même d’avoir créé un menu. F2 tient ensuite compte des préférences apprises par F1 pour composer les repas.

**Caractère innovant recherché.** Pour un même ensemble de recettes, le choix dépend de la question que l’on se pose. Une recette peut être particulièrement appréciée, une autre peut permettre de finir un paquet déjà entamé et une troisième peut contenir davantage de légumes de saison. MenuSwipe utilise les mêmes données pour répondre à ces questions, tout en laissant à l’utilisateur le choix du critère qui compte pour lui.

La version v0.1.0 utilisait un catalogue de démonstration. Depuis la v0.2.0, F4 importe de vraies recettes depuis trois sites de cuisine et les étiquette selon leur prix et leur côté sain.

# Scénarios d'usage

Les deux premiers scénarios correspondent à la version v0.1.0. Les deux suivants, la comparaison des recettes et l'import de recettes, correspondent à la version v0.2.0.

1. **F1 — Découverte de recettes.** En tant qu’utilisateur, je souhaite indiquer les recettes qui me plaisent et celles que je préfère passer afin que les prochaines suggestions tiennent compte de mes goûts et de mes choix récents.

2. **F2 — Composition du menu.** En tant qu'utilisateur, je souhaite choisir un nombre de repas, de 1 à 14, et un nombre de personnes afin d'obtenir un menu de recettes à mon goût qui limite le gaspillage des restes de paquets.

3. **F3 — Comparaison des recettes aimées.** En tant qu’utilisateur, je souhaite savoir si une autre recette que j’aime présente une empreinte carbone plus faible par portion ou une plus grande proportion d’ingrédients de saison. Je veux comprendre les écarts entre les recettes avant de choisir, tout en conservant mon menu actuel.

4. **F4 — Import et étiquetage des recettes.** En tant qu'utilisateur, je souhaite importer en un clic de nouvelles recettes depuis un site de cuisine afin de découvrir de vrais plats dans le flux, avec leur photo et une indication de prix et de santé.

# Plan des features

Nous avons réparti le développement sur trois itérations. Comme chacun prend en charge une fonctionnalité par itération, nous prévoyons six fonctionnalités au total. Nous précisons progressivement leur contenu en fonction des besoins des utilisateurs, des possibilités techniques et des liens avec les fonctionnalités déjà développées.

Pour chaque fonctionnalité, nous faisons évoluer la base de données à l’aide d’une migration Flyway, nous développons le traitement métier dans le back-end et nous l’exposons par une API REST. Nous préparons ensuite un scénario qui permet de démontrer son fonctionnement depuis l’interface. Chacun doit pouvoir expliquer l’algorithme retenu et les raisons de son choix.

Le tableau reprend les dates du calendrier prévisionnel initial. Les bilans de chaque version précisent ce qui a effectivement été réalisé.

| Version prévisionnelle | Hajar JELTHI | Rayane KACHBI |
|---|---|---|
| **v0.1.0** — 24 novembre | **F1 — Flux adaptatif de recettes.** LinUCB s’appuie sur les réactions de chaque utilisateur et sur les recettes qu’il a aimées au cours des sept derniers jours pour choisir la prochaine suggestion. | **F2 — Composition du menu.** Sélection de 1 à 14 repas parmi les recettes aimées dans F1, afin de maximiser le plaisir de manger des repas à son goût tout en minimisant le gaspillage des restes, puis calcul de la liste de courses. Algorithme : branch-and-bound. |
| **v0.2.0** — 8 décembre | **F3 — Comparaison des recettes aimées selon une priorité carbone ou saison.** L’application calcule les deux indicateurs, retient les recettes qui améliorent le critère choisi et les classe dans un écran séparé. Le menu reste inchangé. | **F4 — Import et étiquetage des recettes.** Import de recettes depuis Marmiton, 750g ou Cuisine AZ, sans limite de nombre (mais se fait par tranches de 50 recettes par clic), rapprochement de leurs ingrédients avec le catalogue, puis étiquetage par prix et par santé. Algorithmes : distance de Levenshtein normalisée, règles d'étiquetage. |
| **v1.0.0** — 19 janvier | *À redéfinir.* | *À redéfinir.* |

Nous avons intégré [F1](#f1) et [F2](#f2) dans `develop` et vérifié leur fonctionnement ensemble dans l’application. Hajar a développé et testé [F3](#f3) sur une branche dédiée, puis proposé son intégration dans `develop` dans la [pull request nº 6](https://github.com/Rayanekachbi/menuswipe/pull/6).

Rayane a développé [F4](#f4) sur une branche dédiée, dans laquelle F3 a été fusionnée depuis `develop`.

**Périmètre fonctionnel de F1 à F4**

- **F1 — Découverte.** L’utilisateur réagit aux recettes proposées. L’application apprend de ses réponses et tient compte des ingrédients présents dans les recettes qu’il a aimées au cours des sept derniers jours.
- **F2 — Composition.** L’application sélectionne de 1 à 14 repas parmi les recettes aimées. Elle cherche à maximiser l’utilité estimée par F1 tout en pénalisant les restes liés aux formats de vente. Elle calcule ensuite la liste de courses pour le nombre de personnes indiqué.
- **F3 — Comparaison des recettes aimées.** L’utilisateur choisit une recette de départ et une priorité. L’application lui présente uniquement les recettes qui font strictement mieux sur ce critère. Elle affiche aussi les écarts sur l’autre critère lorsqu’elle peut les calculer.
- **F4 — Import et étiquetage.** L’utilisateur importe autant de recettes qu’il le souhaite depuis un site de cuisine. L’application rapproche leurs ingrédients de ceux du catalogue, leur attribue un niveau de prix et un niveau santé et garde l’adresse de leur photo. Deux boutons permettent de réinitialiser son profil ou de supprimer les recettes importées.

**Pistes pour les versions v0.2.0 et v1.0.0**

Nous évaluons chaque piste en fonction de son utilité, des données disponibles et de l’algorithme à développer.

- **Swipe d'ingrédients.** L’utilisateur pourrait indiquer directement s’il aime un ingrédient. Nous pourrions ainsi préciser ses préférences sans attendre qu’il ait réagi à plusieurs recettes qui contiennent cet ingrédient.
- **Catégorisation des recettes par IA.** Un modèle pourrait classer les recettes selon leur difficulté ou leur prix indicatif. Le prix pourrait, par exemple, prendre trois niveaux allant d’abordable à cher. L’utilisateur retrouverait ces indications sur les cartes et pourrait filtrer les propositions. *Réalisée en partie dans F4 : le modèle Laya s’est montré trop imprécis, et ce sont des règles qui étiquettent les recettes par défaut.*
- **Récupération de recettes depuis des sites de cuisine.** Un adaptateur propre à chaque site interrogerait la source à la demande. L’application conserverait le nom de la recette, son lien et ses ingrédients. Le contenu protégé resterait sur le site d’origine. *Réalisée dans F4.*
- **Ajout direct au menu.** L’utilisateur pourrait ajouter une recette à son menu depuis une carte du flux.
- **Plusieurs formats de vente par ingrédient.** Si un même produit existe en plusieurs tailles de paquet, l’application pourrait rechercher la combinaison qui laisse le moins de restes.

**Cohérence entre les fonctionnalités**

Les trois fonctionnalités s’appuient sur les mêmes recettes, ingrédients et quantités. Elles utilisent ces informations de façons différentes. Pour préparer les courses, F2 additionne les quantités nécessaires à tous les repas. Pour comparer deux plats, F3 ramène le calcul du carbone à une portion. Chaque module accède aux informations dont il a besoin par les interfaces que les autres modules mettent à sa disposition.

**Limites et validation**

Les bilans de [F1](#f1), [F2](#f2) et [F3](#f3) présentent les algorithmes et leurs limites. Les fiches détaillent les autres solutions envisagées, les règles qui doivent toujours être respectées et le coût des calculs.

Dans une recherche combinatoire, nous devons justifier pourquoi nous pouvons écarter certaines possibilités. Si la solution est optimale uniquement dans un échantillon, nous précisons les limites de cette garantie.

Pour F3, une quantité imprécise ou une référence absente peut changer le résultat d’une comparaison. Les tests vérifient les conversions, les calculs, le traitement des données manquantes et l’ordre des alternatives. Ils contrôlent aussi que la recette de départ ne figure jamais dans les résultats et que le menu reste intact.

Nous utilisons de petits exemples de référence et des graines fixes pour pouvoir reproduire les tests aléatoires.

# Architecture

**Vue d'ensemble**

Lorsque l’utilisateur clique sur « Comparer », le navigateur envoie une requête à l’API REST. Le contrôleur reçoit la demande et la transmet au service chargé de la comparaison. Ce service réunit les données nécessaires, puis confie les calculs aux classes du domaine. Le contrôleur renvoie les résultats au navigateur, qui les présente à l’utilisateur.

Les autres fonctionnalités suivent la même organisation. Les contrôleurs et les objets qui transportent les données constituent l’adaptateur entrant. Pour accéder à PostgreSQL, les services utilisent des interfaces appelées *ports*. Les adaptateurs de persistance implémentent ces interfaces avec JPA. Ainsi, on peut tester les règles métier sans lancer le serveur, ouvrir le navigateur ou se connecter à la base.

**Modules utilisés par F1 à F4**

| Module | Rôle | Tables |
|---|---|---|
| `catalogue` | Il fournit les recettes et leurs ingrédients par les ports `ConsulterCatalogue` et `ConsulterCatalogueFlux`. | `recette`, `ingredient`, `recette_ingredient` |
| `utilisateur` | Il permet de retrouver un utilisateur et de verrouiller sa ligne pendant une mise à jour de son apprentissage. | `utilisateur` |
| `flux` | Il propose des recettes, enregistre les réactions, met à jour le modèle et fournit les préférences apprises. | `proposition`, `reaction`, `etat_apprentissage` |
| `menu` | Il compose le menu, conserve le menu validé et calcule les achats nécessaires. | `menu`, `repas` |
| `comparaison` | Il calcule les deux indicateurs et classe les recettes qui améliorent le critère choisi. | `comparaison_reference`, `comparaison_mois_saison` |
| `importation` | Il importe les recettes des sites de cuisine, rapproche leurs ingrédients du catalogue et les étiquette. | `curseur_import`, `import_recettes` |

Pour connaître les préférences de l’utilisateur, F2 passe par l’adaptateur `PreferencesDepuisFlux`. Celui-ci appelle le port public `ConsulterPreferencesRecettes` de F1. Depuis que les deux modules sont reliés, F2 utilise les préférences apprises dans l’application à la place des préférences simulées qui ont servi pendant son développement.

F3 demande au module `flux` quelles recettes l’utilisateur a aimées. Elle consulte ensuite le `catalogue` pour retrouver les ingrédients, leurs quantités et le nombre de portions. Le module `comparaison` conserve dans ses propres tables les facteurs carbone, les conversions, les mois de saison et les sources correspondantes. Il peut ainsi comparer les plats sans modifier les préférences ni le menu.

F4 écrit les recettes importées par le port `AlimenterCatalogue` du `catalogue`, sans accéder à ses tables. Pour supprimer les recettes importées, elle efface d’abord les profils et les menus par les ports `ReinitialiserPreferences` du `flux` et `SupprimerMenu` du `menu`.

**Technologies**

| Couche ou usage | Technologies | Rôle |
|---|---|---|
| Front-end | HTML, CSS, JavaScript natif | L’interface se trouve dans `front/` et communique uniquement avec l’API REST. |
| API REST | Spring Boot 4, Spring MVC, OpenAPI | Les contrôleurs exposent les routes sous `/api/v1`. Swagger UI présente leur documentation. Les erreurs suivent le format de la RFC 9457 (`application/problem+json`). |
| Back-end | Java 21, Spring Boot 4, Spring Data JPA, Bean Validation | Le back-end exécute les cas d’utilisation, applique les règles métier et vérifie les données reçues. |
| Base de données | PostgreSQL 17 et H2 pour les tests | PostgreSQL conserve les données. Flyway fait évoluer le schéma au fil des versions. |
| Qualité et tests | JUnit 5, AssertJ, ArchUnit, JaCoCo, Codecov, SonarCloud | Ces outils servent à tester les fonctionnalités, à contrôler l’architecture, à mesurer la couverture et à analyser le code. |
| Intégration continue | GitHub Actions | Les workflows automatisent la compilation, les tests, les contrôles de qualité et la production du dossier. |
| Conteneurisation | Docker, Docker Compose | La commande `docker compose up -d --build` lance PostgreSQL, le back-end construit à partir du `Dockerfile` avec le profil `demo` et le front-end servi par nginx. |

Les bilans précisent les contrôles que nous avons effectivement réalisés pour chaque version.

**Architecture hexagonale**

Dans chaque module, nous séparons les règles métier des moyens techniques qui permettent de les appliquer.

- Le paquet `domain` contient les objets et les règles métier. Il reste indépendant de Spring.
- Le paquet `application` organise les cas d’utilisation et définit les ports dont les services ont besoin.
- Le paquet `adapter` relie ces services à l’API REST et à la base de données.
- Le paquet `config` assemble les composants et définit leur configuration.

Les tests ArchUnit vérifient que le domaine ne dépend ni de Spring ni des autres couches, que la couche application reste indépendante du framework et des adaptateurs, et que les adaptateurs entrants et sortants ne dépendent pas les uns des autres.

Nous utilisons aussi les ports pour faire communiquer les modules. Par exemple, F2 appelle `ConsulterCatalogue` pour lire les recettes au lieu d’interroger directement les tables du catalogue. ArchUnit ne contrôle pas encore cette dernière règle.

**Modèle métier commun**

Un menu contient des repas. Chaque repas renvoie à une recette qui précise les ingrédients et les quantités nécessaires pour un nombre donné de portions. Selon l’ingrédient, le catalogue exprime les quantités en grammes, en millilitres ou en pièces.

Pour établir la liste de courses, l’application adapte d’abord les quantités au nombre de personnes, puis regroupe les besoins par ingrédient. Lorsqu’un produit se vend en paquets, elle calcule le nombre de paquets entiers à acheter. Le reste correspond à la fraction inutilisée du dernier paquet. Dans l’exemple des pâtes, il reste 100 g sur 500 g, soit un cinquième du paquet.

**Initialisation et données de démonstration**

Nous avons suivi la procédure d’initialisation du dépôt fourni pour le projet, puis retiré les exemples du modèle de départ. Les migrations Flyway créent le schéma commun et ajoutent les tables nécessaires à F1, F2 et F3.

Avec le profil `demo`, le script `src/main/resources/db/demo/R__donnees_demo.sql` charge un utilisateur, 40 ingrédients et 33 recettes. Il précise le format de vente de chaque ingrédient, sauf pour les produits vendus à l’unité. Ce script est répétable et idempotent. On peut donc le réexécuter sans créer de doublons.

L’utilisateur de démonstration commence avec un historique vide. Pour générer un menu dans F2, il doit d’abord aimer au moins 15 recettes distinctes dans F1. Tant que ce seuil n’est pas atteint, l’API renvoie le code 409 et indique qu’il manque des recettes aimées. Si l’utilisateur choisit le mode aventure, il faut aussi qu’il reste une ou deux recettes que F1 ne lui a jamais présentées, selon sa demande.

La migration `V7__comparaison_recettes.sql` ajoute deux tables pour F3. La première, `comparaison_reference`, conserve les facteurs carbone, les conversions, le statut de chaque ingrédient pour le calcul de saison et les sources associées. La seconde, `comparaison_mois_saison`, précise les mois de saison documentés pour chaque fruit ou légume concerné.

Le profil `demo` exécute également le script `src/main/resources/db/demo/R__references_f3.sql`. Celui-ci associe aux ingrédients du catalogue les références issues d’AGRIBALYSE, du calendrier de l’ADEME et du Fichier canadien sur les éléments nutritifs (FCEN). Le [bilan F3](#f3) explique à quelle étape du calcul intervient chacune de ces sources.

Les migrations `V8__import_recettes.sql` et `V9__photo_recettes.sql` ajoutent ce dont F4 a besoin : les étiquettes, la durée et l’adresse de la photo des recettes, les trois unités pincée, c. à café et c. à soupe, et les tables `curseur_import` et `import_recettes`. Elles ajoutent aussi une colonne `active` à `recette` : les recettes de démonstration passent inactives, et F1 et F2 ne proposent plus que les recettes importées.

Il suffit d’aimer une recette pour consulter ses indicateurs. Pour voir apparaître une alternative, il faut en aimer au moins une autre qui améliore le critère choisi. On peut donc essayer la comparaison avant d’avoir suffisamment de recettes pour générer un menu.

**Qualité du code et sécurité**

Nous nous appuyons sur les principes de Clean Code et de SOLID pour organiser les responsabilités du code. Nous privilégions les objets valeur immuables lorsque cela facilite le contrôle des règles métier. Par exemple, un objet dont la construction exige un identifiant valide doit refuser dès sa création un identifiant qui ne respecte pas cette règle.

Nous utilisons des patrons de conception comme Strategy ou Adapter lorsqu’ils répondent à un besoin précis. Nous prévoyons également de valider les entrées, d’utiliser des requêtes paramétrées et de garder les secrets hors du dépôt.

Avant chaque livraison, nous devons vérifier le résultat des contrôles automatiques et de l’analyse SonarCloud sur le commit retenu.

**Livraison et intégration continue**

GitHub Actions exécute les contrôles du projet et génère le dossier PDF à partir de sa source Markdown. Le workflow de documentation met le PDF à disposition en téléchargement. Pour publier une version, le workflow de livraison utilise les tags de la forme `v*` et prépare notamment le fichier JAR et le PDF.

La page du projet est accessible à l’adresse <https://rayanekachbi.github.io/menuswipe/>.

Pour la v0.1.0, les tests de persistance et d’intégration concernés utilisent H2 en mode PostgreSQL. Nous avons aussi lancé l’application avec Docker Compose et PostgreSQL 17 pour vérifier le démarrage, les migrations jusqu’à V6 et le chargement du catalogue de démonstration.

Nous avons ensuite suivi le parcours de F1 à F2. Après avoir aimé 15 recettes distinctes, nous avons généré et validé un menu de 3 repas pour 2 personnes, puis consulté la liste de courses. Ce parcours complète les tests sur H2. Il reste à automatiser une vérification aussi complète sur PostgreSQL.

Pour F3, les [contrôles de la pull request nº 6](https://github.com/Rayanekachbi/menuswipe/pull/6/checks) et les vérifications manuelles sont détaillés dans le [bilan F3](#f3).

# Démarche pour chaque feature

Nous avons défini cinq étapes et les critères à vérifier avant de passer de l’une à l’autre.

| Étape | Travail prévu | Critère de fin envisagé |
|---|---|---|
| **1. Idéation et conception** | Le responsable décrit le besoin, le scénario, l’algorithme, sa complexité et les solutions envisagées. Il précise les conséquences pour la base et l’API, ouvre une issue et crée une fiche dans `doc/features/`. | L’autre membre de l’équipe relit et valide la fiche. |
| **2. Back-end** | Le responsable écrit la migration et développe les objets du domaine, les ports, les services et les adaptateurs de persistance. Il assemble ensuite ces composants. | Le code compile et respecte les règles d’architecture prévues. |
| **3. Tests** | Le responsable vérifie les propriétés de l’algorithme, les cas limites et les règles métier. Il utilise au besoin des graines fixes, des adaptateurs simulés et des tests de persistance. | Le build réussit et les tests couvrent les critères fonctionnels et techniques identifiés. |
| **4. API REST** | Le responsable expose les cas d’utilisation par des routes HTTP, définit les objets échangés, valide les entrées et documente les réponses et les erreurs avec OpenAPI. | Les tests de l’API réussissent et les routes sont consultables dans Swagger UI. |
| **5. Front-end** | Le responsable développe les écrans qui appellent l’API REST et suit le parcours complet dans l’application. | Le responsable vérifie le scénario et complète la fiche. Son binôme relit la pull request. |

Chaque fiche présente l’algorithme, sa complexité, les autres solutions envisagées et les résultats des tests. Un graphique en araignée accompagne le bilan.

# Protocole d'usage de l'IA

**Principe général : l'IA assiste, l'humain reste l'auteur.**

Nous pouvons solliciter l’IA pour comprendre une notion, examiner une piste ou préparer une première proposition. Chacun reste responsable des décisions qu’il prend et doit pouvoir expliquer, modifier et reproduire sans assistance le travail réalisé pour ses fonctionnalités.

Les étudiants doivent concevoir et écrire le cœur des algorithmes métier. Le protocole limite le rôle de l’IA à l’explication, à la comparaison des approches et à la relecture. Les bilans signalent les écarts à cette règle.

Nous demandons d’abord une explication, puis nous décidons quelles propositions retenir après les avoir comprises et vérifiées. Nous prévoyons de préciser ces règles dans le fichier `CLAUDE.md`.

**Répartition des rôles**

| Activité | Rôle possible de l'IA | Responsabilité humaine |
|---|---|---|
| Idéation et conception | L’IA peut examiner une idée et suggérer plusieurs pistes. | Nous définissons le besoin et justifions le choix retenu. |
| Algorithmique | Elle peut expliquer un algorithme, ses propriétés et les limites d’une première tentative. | Nous devons concevoir et écrire le cœur des algorithmes, en comprendre la complexité et en vérifier la pertinence. |
| Code technique | Elle peut proposer un exemple ou une première version du code. | Nous relisons le code, l’adaptons au projet et vérifions son comportement. |
| Tests | Elle peut suggérer des scénarios et attirer l’attention sur des cas limites. | Nous définissons les résultats attendus et vérifions que les tests détectent les défauts. |
| CI/CD et conteneurs | Elle peut expliquer ou proposer une configuration et un workflow. | Nous devons savoir exécuter et maintenir ces configurations, tout en protégeant les secrets. |
| Documentation | Elle peut proposer un plan ou reformuler un passage. | Nous vérifions les faits, les choix techniques et le respect des consignes avant validation. |

**Interdictions**

Nous nous interdisons de publier du code que nous ne comprenons pas, d’accepter une proposition sans la vérifier ou de présenter un travail produit par l’IA comme entièrement humain. Nous ne devons ni transmettre de secrets ou de données personnelles à un outil d’IA, ni effectuer de commit sous l’identité d’une autre personne.

**Traçabilité dans les pull requests**

Chaque pull request qui fait intervenir l’IA comporte une rubrique « Usage de l’IA ». Son auteur y indique l’outil et les demandes, les éléments repris, modifiés ou écartés ainsi que les vérifications menées personnellement.

**Suivi de la contribution de l'IA**

Nous générons le graphique en araignée de chaque fonctionnalité à partir de `doc/part-ia/<feature>.json`. Les axes sont communs à toutes les équipes. En fin de projet, nous calculerons une moyenne par compétence dans `doc/part-ia.json` pour établir le graphique du projet.

Hajar JELTHI déclare ses estimations dans les bilans de [F1](#f1) et de [F3](#f3), et Rayane KACHBI dans ceux de [F2](#f2) et de [F4](#f4). Chaque bilan précise les contributions personnelles et l’aide reçue, et explique les éventuels dépassements des plafonds.

**Documentation et rendu**

Depuis la racine du dépôt, nous générons le PDF à partir de `doc/dossier.md` avec la commande `make -C doc`. Nous actualisons le dossier à chaque itération. Chacun déposera individuellement la version commune demandée.

# Release v0.1.0 {.partie}

# Livraison v0.1.0

| Feature | Responsable | Algorithme | BD | API | Tests | Couverture |
|---|---|---|---|---|---|---|
| F1 Flux adaptatif de recettes | Hajar | LinUCB | `V3__flux_recettes`, `V6__sequence_propositions` | `…/propositions`, `…/propositions/{id}`, `…/propositions/{id}/reactions` | 157 tests du module flux | 95,81 % des lignes |
| F2 Composition du menu | Rayane | branch-and-bound | `V5__menu_courant` | `…/menu`, `…/menu/apercus`, `…/menu/liste-courses` | 164 | 98 % |

Pour lancer l’application, nous utilisons `docker compose up -d --build`. Docker Compose démarre PostgreSQL, le back-end et le front-end.

Les fiches [F1 — Flux adaptatif de recettes](https://github.com/Rayanekachbi/menuswipe/blob/feature/f3-alternatives-carbone-saison/doc/features/v0.1.0-F1-flux-recettes.md) et [F2 — Composition du menu](https://github.com/Rayanekachbi/menuswipe/blob/2dc88b938502d6b06a397840e1661656272a3ff3/doc/features/v0.1.0-F2-composition-menu.md) détaillent le travail réalisé pour cette première version.

Le bilan de F1 porte sur le commit `54e29fd`, intégré à `develop` par la [pull request nº 4](https://github.com/Rayanekachbi/menuswipe/pull/4). Après la fusion, le build sur `develop` a réussi. Les 328 tests exécutés à cette occasion concernent le projet dans son ensemble.

# F1 — Flux adaptatif de recettes (Hajar) {#f1}

**Besoin.** Faire défiler tout le catalogue pour trouver une idée de dîner peut prendre du temps. Dans l’écran « Découvrir », l’utilisateur voit une seule recette à la fois et peut répondre « J’aime » ou « Passer ». Chaque réponse enregistrée aide l’application à choisir la recette suivante. L’utilisateur peut ainsi préciser ses préférences avant de décider s’il souhaite composer un menu.

**Algorithme.** J’ai utilisé LinUCB pour tenir compte à la fois de ce que l’application a déjà appris et de ce qu’il lui reste à découvrir. Un utilisateur qui a aimé plusieurs plats de pâtes peut recevoir une suggestion proche de ses choix précédents, mais aussi une recette dont l’application connaît encore mal l’intérêt pour lui. Un même modèle sert à évaluer toutes les recettes d’un utilisateur.

1. **Candidates.** Le service consulte le catalogue et écarte les recettes sans ingrédient ainsi que celles auxquelles l’utilisateur a répondu au cours des trois derniers jours. Ce délai est configurable. Une recette que l’utilisateur a seulement regardée reste admissible.
2. **Caractéristiques.** Pour décrire chaque recette, le service construit un vecteur qui contient une constante égale à 1, un indicateur de présence pour chaque ingrédient et une valeur de contexte appelée `lienSemaine`.
3. **Contexte récent.** Le service réunit, sans doublons, les ingrédients des recettes que l’utilisateur a aimées au cours des sept derniers jours. La variable `lienSemaine` indique quelle proportion des ingrédients de la recette candidate figure dans cet ensemble.
4. **Sélection.** Pour chaque candidate, LinUCB additionne une estimation de la préférence et un bonus d’exploration. La recette qui obtient le meilleur score est proposée. En cas d’égalité exacte, le service départage les recettes selon l’ordre lexicographique de leurs identifiants.
5. **Apprentissage.** « J’aime » donne une récompense de 1 et « Passer » une récompense de 0. Le modèle se met à jour à partir des caractéristiques enregistrées au moment où la recette a été présentée. Même si l’utilisateur répond plus tard, le calcul conserve le contexte de la proposition initiale.

**Exemple de contexte.** Supposons que l’utilisateur ait aimé, au cours des sept derniers jours, une seule recette qui contient des pâtes, de la crème et des lardons. On envisage de lui proposer un plat de pâtes à la crème et au fromage. Les pâtes et la crème figurent déjà dans sa sélection récente. Deux des trois ingrédients sont donc communs, ce qui donne `lienSemaine = 2/3`. Cette fraction mesure la part d’ingrédients communs. Elle ne permet pas de dire que l’utilisateur a deux chances sur trois d’aimer le plat.

**Calcul du modèle.** Pour chaque utilisateur, l’application conserve une matrice `A` et un vecteur `b`. Au départ, `A = λI` et `b = 0`. Après apprentissage, les coefficients de préférence `θ` vérifient `Aθ = b`. Pour une recette représentée par le vecteur `x`, LinUCB calcule le score suivant.

`score = xᵀθ + α × √(xᵀA⁻¹x)`

Le premier terme estime à quel point la recette pourrait plaire. Le second augmente le score lorsque le modèle dispose de peu d’informations sur ce type de recette. Pour effectuer les calculs, le code résout les systèmes linéaires par factorisation de Cholesky sans construire explicitement l’inverse de `A`. Les paramètres par défaut sont `λ = 1` et `α = 1`.

Quand l’utilisateur répond, la récompense `r` intervient dans la mise à jour du modèle.

`A ← A + xxᵀ`

`b ← b + rx`

Les deux réponses modifient donc `A`. Si l’utilisateur choisit « Passer », la récompense vaut zéro et `b` reste inchangé. S’il choisit « J’aime », le modèle ajoute `x` à `b`. Tant qu’il ne répond pas, le simple affichage de la recette ne déclenche aucun apprentissage.

**Fiabilité de l'enregistrement.** Le service enregistre la réaction et le nouvel état du modèle dans une même transaction. Il verrouille la ligne de l’utilisateur pour éviter que deux mises à jour simultanées s’écrasent. Si le navigateur renvoie la même réaction à la suite d’un problème de connexion, le service retourne la réponse déjà enregistrée sans apprendre une seconde fois. Il refuse en revanche une réaction différente à cette même proposition.

**Liaison avec F2.** F1 fournit à F2 les recettes distinctes dont la dernière réaction est « J’aime », les recettes jamais présentées et les utilités estimées. Pour préparer le menu, F1 estime les préférences sans bonus d’exploration, fixe `lienSemaine = 0` et borne le résultat dans `[0 ; 1]`. Cette consultation laisse le modèle inchangé.

F2 exige au moins **15 recettes distinctes aimées**. Quinze réponses dont certaines sont des « Passer » ne suffisent donc pas. Le mode aventure tient compte d’une autre distinction. Dès que F1 a affiché une recette, celle-ci ne fait plus partie des recettes inédites, même si l’utilisateur n’a pas répondu.

**Complexité.** Pour `K` candidates et `d` caractéristiques, la factorisation coûte `O(d³)` et l’évaluation de l’ensemble des candidates coûte `O(Kd²)`. La sélection numérique demande donc `O(d³ + Kd²)` opérations, hors lectures en base, filtrage et construction des vecteurs. La mise à jour numérique coûte `O(d²)` et le modèle occupe `O(d²)` en mémoire. Lorsque l’application recharge un état sauvegardé, elle effectue aussi un contrôle de Cholesky en `O(d³)`. Ce coût s’ajoute à celui de la mise à jour.

**Couches.**

- **BD.** La migration `V3__flux_recettes` crée les tables des propositions, des réactions et des états d’apprentissage. La migration Java `V6__sequence_propositions` ajoute une séquence qui permet de réserver les identifiants tout en conservant les propositions existantes.
- **Back.** Le module `flux` contient les règles métier en Java, les services applicatifs, les ports et les adaptateurs. Le domaine reste indépendant de Spring. Le module consulte le catalogue et les utilisateurs par les ports des modules communs.
- **API.** La route `POST …/propositions` renvoie le code 201, la proposition et un en-tête `Location`. En l’absence de candidate, elle renvoie 204. La route `GET …/propositions/{id}` permet de retrouver une proposition. La route `POST …/propositions/{id}/reactions` renvoie 200 lors de la première réaction et en cas de répétition identique. Les erreurs 400, 404 et 409 suivent le format `problem+json`.
- **Front.** L’écran « Découvrir » affiche une recette et les boutons « J’aime » et « Passer ». Il signale les chargements et les erreurs et permet de reprendre un envoi dont la confirmation n’est pas arrivée. Le fichier `front/api.js` centralise les appels HTTP.

**Tests et vérification.**

- **Domaine.** Les tests comparent les vecteurs et les scores à des valeurs de référence. Ils vérifient les mises à jour du modèle, la sélection et le départage des égalités.
- **Services.** Ils couvrent la fenêtre de sept jours, le délai d’exclusion, la séparation entre utilisateurs, les réactions répétées ou contradictoires et le calcul des utilités destinées à F2.
- **Persistance.** Ils vérifient les contraintes de la base et la relecture des propositions, des réactions et des états. Ils contrôlent aussi que les scores restent identiques après restauration du modèle.
- **Transactions.** Les tests vérifient qu’un échec annule les écritures et que deux réactions simultanées sont bien prises en compte.
- **Migration et assemblage.** Ils contrôlent la conservation des propositions lors du passage à V6, la génération des identifiants et le raccordement des composants.
- **API.** Ils couvrent la création et la consultation des propositions, les réactions, les entrées invalides, l’appartenance d’une proposition à son utilisateur, l’absence de candidate et la présence des routes dans OpenAPI.
- **Liaison F1–F2.** Ils vérifient que F2 utilise les préférences réelles, applique le seuil de 15 recettes distinctes aimées et sélectionne une recette inédite pour un repas aventure.

Avant le commit `54e29fd`, la commande `.\gradlew.bat build` a donné **BUILD SUCCESSFUL**. Avec Docker et PostgreSQL, j’ai aimé 15 recettes distinctes, puis généré et validé un menu de 3 repas pour 2 personnes avant de consulter la liste de courses.

Les tests d’intégration utilisent H2 en mode PostgreSQL. Une nouvelle vérification locale de la version v0.1.0, réalisée avec Java 21, Maven et JaCoCo, a permis de confirmer la réussite des 328 tests du projet, dont 157 appartiennent au module `flux`. La suite complète couvre 778 des 812 lignes exécutables de ce module, soit une couverture de 95,81 %. La conservation du modèle après un redémarrage manuel du back-end reste à vérifier.

**Limites.** La démonstration utilise un seul utilisateur, sans authentification. Le modèle sait qu’un ingrédient figure dans une recette, mais il ignore sa quantité et la manière dont on le cuisine. Une réponse « Passer » peut simplement signifier que l’utilisateur n’a pas envie de ce plat aujourd’hui. Cette nuance importe car les anciennes réactions continuent d’influencer le modèle après leur sortie de la fenêtre de sept jours.

Le dictionnaire des ingrédients doit rester stable pour une version donnée. Nous n’avons pas comparé les réglages ni mesuré de gain de satisfaction ou de réduction du gaspillage.

**Part IA / part humaine.** J’ai proposé mes idées, précisé mes attentes et coordonné avec mon binôme le raccordement de F1 à F2. J’ai intégré les fichiers, exécuté les tests et les commandes Git, transmis les erreurs rencontrées et vérifié le parcours dans l’application.

L’IA m’a aidée à comprendre le modèle et à formaliser les règles. Elle a aussi participé à l’écriture des traitements algorithmiques, produit et corrigé une part importante du code et des tests, et contribué au débogage et à la documentation.

J’ai estimé sa contribution pour chacune des dix compétences de F1.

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

Pour F1, trois estimations dépassent les plafonds.

- **Spécification (+28 points, `78 − 50`).** J’ai sollicité l’IA pour préciser les règles temporelles, les erreurs possibles et les échanges entre composants.
- **Algorithmique (+37 points, `77 − 40`).** Après les explications sur LinUCB, l’IA a également participé à l’écriture et à la correction des calculs.
- **Code (+18 points, `88 − 70`).** L’IA a produit ou corrigé une grande partie du code que j’ai ensuite intégré et vérifié.

La fiche F1 distingue l’écriture des tests de leur exécution.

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

**État :** j’ai développé et testé F3 sur la branche `feature/f3-alternatives-carbone-saison`. J’ai ouvert la [pull request nº 6](https://github.com/Rayanekachbi/menuswipe/pull/6) pour proposer son intégration dans `develop`. Au moment de la rédaction, la fusion et les vérifications sur la version commune restent à faire.

## Besoin et scénario utilisateur

Si j’hésite entre un couscous de légumes et un taboulé, lequel a l’empreinte carbone la plus faible par portion ? Et si je veux cuisiner des légumes de saison, est-ce que je ferais le même choix ?

Pour répondre à ces questions à la main, il faudrait retrouver la quantité de chaque ingrédient, convertir les unités et tenir compte du nombre de portions. Il faudrait ensuite consulter un calendrier pour savoir quels fruits et légumes sont de saison au moment de préparer le repas.

*En tant qu’utilisateur, je souhaite comparer une recette que j’aime avec les autres recettes que j’ai aimées afin de choisir un plat en fonction du critère qui compte le plus pour moi.*

Dans l’écran « Comparer mes recettes », l’utilisateur sélectionne une recette de départ et choisit sa priorité. Lorsqu’il clique sur « Comparer », il voit les recettes qui améliorent le critère choisi. Pour chacune, l’écran présente les deux indicateurs et leurs écarts avec la recette de départ, dans la mesure où les données permettent de les calculer.

Prenons le couscous comme recette de départ. Avec les quantités et les références du catalogue de démonstration, on obtient les résultats suivants pour le mois de décembre.

| Recette | Carbone estimé par portion | Fruits et légumes de saison |
|---|---|---|
| Couscous de légumes | 0,408 kg CO₂e | 2 sur 3 (66,7 %) |
| Taboulé | 0,211 kg CO₂e | 1 sur 3 (33,3 %) |

Le taboulé est proposé si l’utilisateur souhaite réduire le carbone par portion. Il disparaît des résultats lorsque la saison devient prioritaire, car un seul des trois ingrédients concernés est de saison, contre deux pour le couscous. L’utilisateur peut alors décider de garder le couscous.

## Articulation avec F1 et F2

Pour constituer la liste des recettes à comparer, F3 consulte les préférences enregistrées dans F1. Si l’utilisateur a réagi plusieurs fois à une recette, seule sa dernière réaction détermine si elle figure dans cette liste. Elle doit être « J’aime ». F3 demande ensuite au catalogue les ingrédients, les quantités et le nombre de portions de chaque recette.

J’ai choisi de placer la comparaison dans un écran séparé pour que l’utilisateur puisse s’en servir dès ses premiers « J’aime ». Une seule recette suffit pour consulter ses indicateurs. Avec une deuxième recette, une comparaison devient possible, même si l’utilisateur n’a pas encore atteint le seuil de 15 recettes aimées exigé par F2.

Consulter les résultats laisse les réactions, le modèle d’apprentissage de F1 et le menu de F2 inchangés. Si l’utilisateur a déjà validé un menu, aucune des alternatives affichées ne remplace automatiquement un repas.

## Calculs et sélection des alternatives

### Carbone estimé par portion

Les recettes du catalogue ne sont pas toutes prévues pour le même nombre de personnes. Pour les comparer, je ramène donc l’estimation à une portion. Le calcul commence par convertir la quantité de chaque ingrédient en kilogrammes. Il multiplie ensuite cette masse par le facteur carbone correspondant à l’aliment, puis additionne les contributions de tous les ingrédients et divise le total par le nombre de portions.

    Carbone par portion =
    somme des masses en kg × facteurs correspondants
    ÷ nombre de portions

Dans cette formule, on effectue la multiplication pour chaque ingrédient avant de faire la somme. Le résultat s’exprime en kilogrammes d’équivalent CO₂ par portion (kg CO₂e). Il dépend des références utilisées et des hypothèses retenues pour les conversions.

### Proportion d’ingrédients de saison

Pour calculer cet indicateur, l’application prend en compte les fruits et légumes frais qui entrent dans le périmètre du calendrier retenu. Chaque ingrédient distinct compte une fois, quelle que soit sa quantité. Une recette qui demande trois tomates et un concombre contient ainsi deux ingrédients distincts pour ce calcul.

    Pourcentage de saison =
    nombre d’ingrédients concernés qui sont de saison
    ÷ nombre total d’ingrédients concernés
    × 100

Si deux des trois ingrédients concernés sont de saison, le résultat vaut environ 66,7 %. Les pâtes et le fromage, par exemple, sont exclus du calcul. Leur présence dans la recette ne fait donc pas baisser le pourcentage.

L’application détermine le mois courant dans le fuseau `Europe/Paris` et l’affiche avec les résultats. Une même recette peut ainsi obtenir un pourcentage différent selon le mois où on la consulte.

### Règles de sélection

La recette choisie par l’utilisateur sert de référence. L’application la retire des candidates, puis examine les autres recettes aimées pour lesquelles elle connaît la valeur du critère choisi.

- **Si l’utilisateur privilégie le carbone**, l’application conserve les recettes dont l’empreinte estimée par portion est strictement inférieure à celle de la référence. Elle affiche d’abord celle dont l’empreinte est la plus faible.
- **Si l’utilisateur privilégie la saison**, elle conserve les recettes dont la proportion d’ingrédients de saison est strictement supérieure à celle de la référence. Elle affiche d’abord celle dont la proportion est la plus élevée.

Une recette à égalité avec la référence sur le critère choisi est donc écartée. Si deux alternatives obtiennent la même valeur, l’application les classe par identifiant numérique croissant. Le classement reste ainsi stable d’une consultation à l’autre.

Les calculs et le tri utilisent les valeurs avant arrondi. L’écran arrondit ensuite les résultats pour faciliter la lecture. Il peut donc arriver que la différence entre deux valeurs affichées ne corresponde pas exactement à l’écart affiché, lui-même calculé avant arrondi.

J’avais envisagé une sélection par Pareto pour retenir des compromis entre les deux indicateurs. J’ai finalement choisi de laisser l’utilisateur fixer lui-même sa priorité. Le filtrage et le tri portent sur ce seul critère. L’autre indicateur reste visible pour que l’utilisateur puisse apprécier les conséquences de son choix, sans avoir à interpréter une note globale.

### Complexité

On note `R` le nombre de recettes aimées et `L` le nombre total de lignes d’ingrédients de ces recettes. Le calcul des indicateurs parcourt les lignes d’ingrédients en `O(L)`. Le filtrage examine les recettes en `O(R)`. Dans le cas où presque toutes les recettes améliorent la référence, le tri coûte jusqu’à `O(R log R)`.

Le temps de calcul du traitement métier est donc de l’ordre de `O(L + R log R)`. Les recettes, leurs lignes d’ingrédients et les résultats intermédiaires occupent une mémoire de l’ordre de `O(R + L)`.

Ces estimations supposent que les recherches par identifiant ont un coût moyen constant et que le coût des opérations numériques reste borné. Elles excluent le temps passé à interroger la base de données et à transmettre les résultats sur le réseau.

## Données, sources et informations manquantes

Lorsqu’une recette indique « deux tomates », il faut d’abord estimer leur masse avant de pouvoir calculer leur contribution carbone. Pour déterminer si elles sont de saison, il faut connaître le mois de préparation. Ces trois questions expliquent pourquoi la fonctionnalité utilise plusieurs sources.

| Source | Rôle dans F3 |
|---|---|
| AGRIBALYSE v3.2, ADEME | La base fournit les facteurs carbone en kg CO₂e par kilogramme d’aliment. |
| Calendrier de l’ADEME, référence 011910, septembre 2022 | Le calendrier indique les mois de saison des fruits et légumes retenus. |
| Fichier canadien sur les éléments nutritifs (FCEN 2015) | Les fiches donnent des masses de référence pour convertir certaines quantités exprimées en pièces ou en volume. |

Pour la tomate, la [fiche 2460 du FCEN](https://aliments-nutrition.canada.ca/cnf-fce/serving-portion?id=2460&lang=fre) associe une masse de 123 g à une tomate moyenne de 6,6 cm de diamètre. La [fiche française du CTIFL](https://argumentaire-vente.ctifl.fr/fiche/legumes/tomate) indique une portion de 100 à 120 g pour une tomate moyenne. J’ai retenu la valeur du FCEN pour cette conversion parce qu’elle permet de préciser le calibre utilisé dans le calcul.

Avec cette hypothèse, deux tomates représentent `2 × 123 g = 246 g`, soit `0,246 kg`. C’est cette masse que l’application multiplie par le facteur carbone d’AGRIBALYSE. Le recours à la référence canadienne concerne donc la conversion de la quantité. Une tomate achetée par l’utilisateur peut évidemment peser plus ou moins que la tomate de référence.

La base conserve les correspondances entre les ingrédients et les aliments de référence, ainsi que les versions et les liens vers les sources. L’application peut ainsi effectuer une comparaison sans interroger les sites externes à chaque demande.

### Traitement des informations manquantes

Si le facteur carbone d’un ingrédient ou une conversion indispensable manque, l’application signale que l’empreinte de la recette est indisponible. Additionner les seules contributions connues risquerait de faire apparaître la recette comme plus avantageuse simplement parce que ses données sont incomplètes.

Pour la saison, l’écran distingue trois situations.

- **0 %** signifie que les données sont connues et qu’aucun des fruits et légumes concernés n’est de saison.
- **Non applicable** signifie que la recette ne contient aucun ingrédient qui entre dans ce calcul. C’est le cas des crêpes du catalogue de démonstration.
- **Indisponible** signifie qu’une information nécessaire au calcul manque.

Chaque indicateur peut être calculé indépendamment de l’autre. En décembre, par exemple, l’omelette aux champignons peut apparaître parmi les alternatives proposées pour la saison même si le facteur carbone des champignons est absent. En revanche, l’application ne peut pas la classer sur le critère carbone.

## Réalisation dans les quatre couches

### Base de données

La migration `V7__comparaison_recettes.sql` crée les tables `comparaison_reference` et `comparaison_mois_saison`. Les contraintes empêchent notamment d’enregistrer un facteur carbone négatif, une conversion de masse nulle ou négative, un mois invalide ou un doublon pour un même ingrédient et un même mois. Elles vérifient également la présence des sources lorsque les valeurs renseignées l’exigent.

Avec le profil `demo`, le script `R__references_f3.sql` renseigne les références des ingrédients du catalogue de démonstration.

### Back Java

Dans le module `comparaison`, `ServiceComparaison` rassemble les préférences de l’utilisateur, les données du catalogue et les références environnementales. Il détermine aussi le mois à utiliser pour la comparaison.

`CalculateurCarbone` estime l’empreinte par portion et `CalculateurSaison` détermine si la proportion de saison peut être calculée et, le cas échéant, sa valeur. Une fois les recettes évaluées, `SelectionneurAlternatives` applique les règles de sélection et de classement.

Les adaptateurs se chargent des lectures en base et des échanges HTTP. Les calculs peuvent donc être testés indépendamment de Spring, de PostgreSQL et de l’interface.

### API REST

Le premier appel permet à l’interface de remplir la liste des recettes aimées par l’utilisateur.

    GET /api/v1/utilisateurs/{utilisateurId}/comparaisons/recettes

Le second appel compare la recette choisie aux autres recettes aimées. Dans cet exemple, l’utilisateur privilégie le carbone.

    GET /api/v1/utilisateurs/{utilisateurId}/comparaisons/recettes/{recetteId}/alternatives?priorite=CARBONE

Avec `priorite=SAISON`, le classement privilégie les ingrédients de saison. L’API distingue le cas où elle ne peut pas évaluer la référence de celui où elle a comparé les recettes sans trouver d’amélioration.

Une demande traitée renvoie `200` même si la liste est vide. Une demande invalide renvoie `400`. Le code `404` indique que l’utilisateur est inconnu ou que la recette ne figure pas dans ses recettes aimées disponibles. Les erreurs suivent le format `application/problem+json` et OpenAPI décrit les deux routes.

### Front

L’écran « Comparer mes recettes » reprend la présentation des écrans « Découvrir » et « Mon menu ». L’utilisateur peut actualiser ses recettes aimées après un passage dans le flux. Il retrouve ensuite sa recette de départ en haut des résultats et les alternatives classées en dessous.

Chaque fiche présente les indicateurs disponibles et les écarts par rapport à la recette de départ. La rubrique « Comprendre les indicateurs » explique les unités, les hypothèses et le sens des messages. L’écran indique aussi si les données sont encore en cours de chargement, si l’utilisateur n’a aimé aucune recette, si aucune alternative ne convient ou si la demande a échoué.

Les données affichées proviennent de l’API REST.

## Tests et vérification

### Tests automatisés

Les sept classes de tests de F3 regroupent 74 tests. Le tableau précise ce que chaque catégorie permet de vérifier.

| Catégorie | Nombre | Principaux éléments vérifiés |
|---|---:|---|
| Domaine | 36 | Les tests couvrent les calculs, les conversions, le tri, les égalités et les données manquantes. |
| Service | 10 | Ils vérifient les préférences de chaque utilisateur et le mois à Paris. |
| Persistance | 10 | Ils contrôlent la lecture des références et les contraintes en base. |
| Données de démonstration | 7 | Ils vérifient le chargement, les calculs attendus et l’absence de doublons. |
| API REST | 11 | Ils couvrent les réponses, les erreurs, OpenAPI et la conservation du menu et des réactions. |
| **Total F3** | **74** | **46 tests unitaires et 28 tests d’intégration** |

Les rapports que j’ai consultés ne signalent aucun échec, aucune erreur et aucun test ignoré sur ces 74 tests. Ce décompte exclut les tests d’architecture et ceux des autres fonctionnalités. J’ai également obtenu le message `BUILD SUCCESSFUL` en exécutant `.\gradlew.bat build`.

Pour le commit `2dc88b9`, les [contrôles de la pull request nº 6](https://github.com/Rayanekachbi/menuswipe/pull/6/checks) ont confirmé la réussite du build et de la génération du PDF. SonarCloud a validé le *Quality Gate*. Sur le nouveau code, il indique **93,5 % de couverture**, **0 % de duplication**, aucun nouveau problème et aucun point de sécurité à examiner (*Security Hotspot*).

La couverture de l’ensemble du module `comparaison` reste à relever dans le rapport de la version livrée. Le taux de 93,5 % concerne le nouveau code de la pull request.

### Vérifications manuelles

J’ai lancé l’application avec Docker et essayé les deux priorités. Pour chacune, j’ai vérifié que l’écran indiquait les valeurs disponibles et les écarts par rapport à la recette de départ. Pour le couscous de légumes, j’ai relevé 0,408 kg CO₂e par portion et deux ingrédients de saison sur trois.

J’ai ensuite contrôlé deux cas particuliers. Pour l’omelette aux champignons, l’écran signalait que l’estimation carbone était indisponible. Pour les crêpes, il précisait que le calcul de saison ne s’appliquait pas. Enfin, je suis retournée dans « Mon menu » et j’ai vérifié après actualisation que les repas validés étaient toujours les mêmes.

Ces vérifications portent sur la branche de F3. Il restera à refaire le parcours après l’intégration des changements de mon binôme.

## Limites

Deux tomates d’un même calibre peuvent avoir des masses différentes. De même, l’application ne connaît ni l’origine exacte des aliments achetés ni leurs conditions de production. Elle utilise donc des valeurs de référence et ne calcule pas séparément l’énergie nécessaire à la cuisson de chaque recette.

L’indicateur de saison accorde le même poids à chaque fruit ou légume distinct. Quelques grammes d’un légume comptent autant qu’une quantité importante d’un autre. Il faut donc lire le résultat comme une proportion d’ingrédients distincts, et non comme la part du poids total du plat.

Les alternatives ont en commun d’avoir plu à l’utilisateur. Elles peuvent pourtant correspondre à des plats très différents, car la sélection ne tient compte ni du prix ni des calories ni du temps de préparation.

Il manque encore des facteurs carbone pour les champignons et la ricotta, certaines conversions de quantité et le calendrier de la pomme de terre. Pour étendre le catalogue, il faudra associer aux nouveaux ingrédients les références nécessaires aux calculs. L’écran utilise toujours le compte de démonstration et F3 n’ajoute pas de système d’authentification.

## Part IA / part humaine

### Ma contribution

Avec mon binôme, j’ai discuté de la manière de proposer une alternative sans imposer de changement de menu. J’ai choisi de partir des recettes aimées, de réserver un écran à la comparaison et de laisser l’utilisateur fixer sa priorité.

Avant d’intégrer chaque fichier proposé par ChatGPT, je lui demandais à quoi il servait, pourquoi il était nécessaire et comment il communiquait avec le reste de l’application. J’ai notamment cherché à comprendre pourquoi une source canadienne intervenait dans une estimation carbone et à quel moment le calcul utilisait cette référence.

J’ai intégré les fichiers, apporté des modifications ponctuelles et exécuté les commandes et les tests. J’ai ensuite essayé les deux priorités et vérifié que la consultation ne modifiait pas le menu.

### Assistance de ChatGPT

ChatGPT m’a aidée à préciser les règles et à comprendre les sources. Il a rédigé une part importante des calculs, du code technique et des tests. 
J’ai également utilisé ChatGPT pour interpréter les erreurs et les résultats de GitHub Actions, puis pour rédiger et reformuler le dossier.

### Estimations déclarées

J’ai estimé la part de l’IA dans chaque activité. Ces chiffres décrivent la répartition du travail et ne mesurent pas mon niveau de compréhension. J’ai repris les plafonds du modèle fourni pour F3. F1 et F2 gardent leurs plafonds d’origine.

| Compétence | Part IA | Plafond |
|---|---|---|
| Idéation | 10 % | 30 % |
| Conception | 30 % | 30 % |
| Spécification | 79 % | 40 % |
| Algorithmique | 65 % | 30 % |
| Validation | 30 % | 20 % |
| Code | 89 % | 70 % |
| Tests | 89 % | 60 % |
| CI/CD | 89 % | 80 % |
| Rédaction | 68 % | 70 % |
| Débogage | 60 % | 70 % |

### Dépassements et explications

Six estimations dépassent le plafond prévu pour F3.

- **Spécification (+39 points, 79 − 40).** ChatGPT m’a aidée à préciser les règles de traitement des données manquantes et les réponses de l’API.
- **Algorithmique (+35 points, 65 − 30).** J’ai retenu le principe d’une priorité. ChatGPT a contribué à définir et écrire les calculs, le filtrage et le tri.
- **Validation (+10 points, 30 − 20).** J’ai effectué les vérifications dans l’application. ChatGPT m’a aidée à choisir les points à contrôler et à interpréter certains résultats.
- **Code (+19 points, 89 − 70).** J’ai étudié, intégré et parfois modifié les fichiers dont ChatGPT avait proposé la première version.
- **Tests (+29 points, 89 − 60).** ChatGPT a proposé de nombreux scénarios et rédigé une grande partie des tests. Je les ai exécutés et j’ai vérifié les résultats.
- **CI/CD (+9 points, 89 − 80).** J’ai utilisé les workflows existants. ChatGPT m’a guidée pour suivre les exécutions, interpréter les messages et retrouver le PDF généré.

J’ai renseigné ces estimations dans `doc/part-ia/F3-alternatives-carbone-saison.json` pour générer le graphique ci-dessous.

![Part IA par compétence pour F3](part-ia/F3-alternatives-carbone-saison.svg){.araignee}

## Fiche détaillée

La [fiche F3 — Choisir une recette alternative](https://github.com/Rayanekachbi/menuswipe/blob/feature/f3-alternatives-carbone-saison/doc/features/v0.2.0-F3-alternatives-carbone-saison.md) présente les calculs pas à pas, les références par ingrédient, les règles de sélection et les tests associés.

# F4 — Import et étiquetage des recettes (Rayane) {#f4}

**Responsable :** Rayane KACHBI (`@Rayanekachbi`).

**État :** F4 est développée sur la branche `feature/4-import-recettes`, dans laquelle F3 a été fusionnée depuis `develop` pour adapter F4 à son arrivée. Au moment de la rédaction, l’intégration de F4 dans `develop` reste à faire.

**Besoin.** Le catalogue de démonstration ne compte que 33 recettes inventées. F1 a besoin de beaucoup de recettes pour apprendre des goûts variés, et F2 de vraies quantités pour des courses crédibles. Les sites de cuisine publient leurs recettes sous une forme structurée, le JSON-LD schema.org `Recipe`, mais leurs ingrédients restent du texte libre : « 2 c. à soupe d’huile d’olive vierge », « 200 g de tomates fraîches ». Il faut les **rapprocher** des ingrédients du catalogue. Sinon, chaque variante d’écriture devient un ingrédient différent : F2 ne peut plus cumuler les quantités, et F1 ne peut plus généraliser les goûts. F4 ajoute aussi à chaque recette sa **photo** et deux **étiquettes** : un niveau de prix (`$`, `$$` ou `$$$`) et un niveau santé (« gourmand », « équilibré » ou « healthy »).

**Scénario.** En bas de la page du flux, l’utilisateur clique sur le bouton de "Marmiton", de "750g" ou de "Cuisine AZ". L’application importe en une minute environ les 50 recettes suivantes de ce site (cherche les recettes tendances); chaque clic importe un nouveau lot, sans limite de nombre. Les recettes apparaissent dans le flux avec leur photo et leurs pastilles. Une section « Repartir de zéro » propose deux boutons : « Réinitialiser mon profil », qui efface les réactions, l’apprentissage et le menu de l’utilisateur, et « Supprimer les recettes importées ».

**Algorithme.** À chaque clic :

1. *Listing* : un adaptateur par site (pattern Strategy) lit les pages de liste des plats. Un curseur par site retient le rang de la prochaine recette, pour ne jamais reprendre une recette déjà importée. Le robot respecte `robots.txt` et attend une seconde entre deux requêtes.
2. *Doublon d’URL* : une URL déjà en base est comptée comme doublon.
3. *Extraction* du bloc JSON-LD `Recipe` : nom, ingrédients, portions, durée et adresse de la photo. Sans bloc ou sans portions lisibles, la recette est rejetée, sans bloquer les autres.
4. *Analyse de chaque ligne* : la quantité (fractions, borne basse d’une fourchette), l’unité, puis le nom. Aux unités du catalogue (g, ml, pièce), F4 ajoute la pincée, la c. à café et la c. à soupe. Des mesures usuelles d’une liste fermée sont converties : un verre vaut 200 ml, une noix de beurre 10 g. Une ligne sans quantité, comme « sel », vaut 1 pincée.
5. *Normalisation du nom* : minuscules, sans accents ni ponctuation, sans les mots vides et les qualificatifs d’une liste fermée (« frais », « haché », « AOP »…), chaque mot au singulier.
6. *Rapprochement* : si le nom normalisé est celui d’un ingrédient du catalogue, le rapprochement est exact, trouvé en O(1) dans une table de hachage. Sinon, on calcule la similarité `1 − levenshtein(a, b) / max(|a|, |b|)` avec chaque ingrédient. À partir de 0,85, on retient le plus proche ; si le deuxième est à moins de 0,05 du premier, le rapprochement est noté « à vérifier » dans le journal. En dessous de 0,85, l’ingrédient est créé. Si la ligne n’utilise pas l’unité de l’ingrédient, la quantité est convertie par une table d’équivalences.
7. *Doublon de contenu* : une recette au même nom normalisé et aux mêmes ingrédients qu’une recette active est refusée.
8. *Étiquetage*, puis enregistrement de la recette dans sa propre transaction : un échec n’annule pas les autres.

| Ligne brute | Nom normalisé | Rapprochement |
|---|---|---|
| « 2 c. à soupe d’huile d’olive vierge » | « huile olive » | exact, si le catalogue connaît « huile d’olive » ; en ml, la ligne vaut 30 ml |
| « 1 oignon rouge » | « oignon rouge » | similarité avec « oignon » : 1 − 6/12 = 0,5 → nouvel ingrédient |
| « 3 tomates cerises » | « tomate cerise » | similarité avec « tomate » : 1 − 7/13 ≈ 0,46 → nouvel ingrédient, ce qui est voulu |

**Étiquetage par règles.** Chaque ingrédient est comparé à des listes fermées, tirées de 250 recettes importées : viande rouge ou charcuterie, poisson ou volaille, produit de luxe, ingrédient gras, assaisonnement. Les ingrédients qui ne sont pas des assaisonnements sont les *principaux*, et la *variété* compte les principaux qui ne sont pas gras. Deux arbres de décision donnent ensuite les niveaux :

- **prix** : `$$$` pour un produit de luxe, ou pour de la viande, du poisson ou de la volaille avec plus de 12 ingrédients principaux ; sinon `$$` pour de la viande, du poisson ou de la volaille ; sinon `$` ;
- **santé** : « gourmand » dès 3 ingrédients gras ou pour un nom de plat gourmand (burger, tartiflette, gratin…) ; sinon « healthy » sans viande rouge ni charcuterie et avec une variété d’au moins 6 ; sinon « équilibré ».

Par exemple, le hachis Parmentier contient de la viande, 7 ingrédients principaux et 3 ingrédients gras : le beurre, le fromage râpé et le parmesan. Il est donc `$$` et « gourmand ». Un ingrédient gras ne compte jamais dans la variété : ajouter du fromage ne rend pas un plat plus sain.

**Pourquoi des règles plutôt que Laya.** L’idée de départ était de confier les étiquettes à Laya, un modèle de classification qui répond par une option typée, avec une probabilité, et qui peut s’abstenir. Mesuré sur nos recettes, il s’est montré trop imprécis :

- aucune pastille `$$$` sur 200 recettes, même pour une terrine de foie gras ou une côte de bœuf ;
- des « healthy » faux, comme des tagliatelles au poulet et à la crème ou un suprême de chapon aux morilles ;
- 56 % d’accord seulement sur 250 recettes à la simple question « contient-elle de la viande ? », car il répond « oui » pour un burger végétarien, du saumon ou des moules.

Les règles sont donc devenues la méthode par défaut. Laya reste branchable sans changer le code, par la variable `ETIQUETAGE_METHODE=laya` et un service Docker optionnel. S’il s’abstient ou hésite, aucune pastille n’est affichée.

**Complexité.** Pour une recette de n lignes, un catalogue de I ingrédients et des noms d’au plus L caractères, le rapprochement coûte O(1) par ligne dans le cas exact et O(I × L²) sinon, soit O(n × I × L²) au pire : environ 7 × 10⁶ opérations pour n = 15, I = 500 et L = 30. L’étiquetage coûte O(n × M) pour M mots-clés. Le temps d’un import est dominé par le réseau, avec 50 pages et une seconde de pause entre deux requêtes. L’import s’exécute donc en tâche de fond, et l’API répond `202 Accepted`.

**Couches.**

- **BD** : `V8__import_recettes` ajoute à `recette` les niveaux de prix et de santé, la durée, la méthode d’étiquetage et la colonne `active` ; elle élargit les unités de `ingredient` et crée `curseur_import` et `import_recettes`. `V9__photo_recettes` ajoute l’adresse de la photo.
- **Back** : module `importation`, dont le domaine contient l’analyse des lignes, la normalisation, Levenshtein, le rapprochement, la détection des doublons et les règles d’étiquetage. Il écrit dans le catalogue par le port `AlimenterCatalogue` et efface les profils par les ports des modules `flux` et `menu`.
- **API** : `POST /api/v1/imports` (202, 400 pour un site inconnu, 409 si un import est en cours) ; `GET /api/v1/imports/{id}` ; `DELETE /api/v1/imports` (204, 409 pendant un import) ; `GET /api/v1/recettes/{id}/etiquettes` ; `DELETE …/utilisateurs/{id}/propositions` et `DELETE …/utilisateurs/{id}/menu` pour réinitialiser un profil. Les erreurs sont au format `problem+json`.
- **Front** : les boutons d’import avec le logo de chaque site, la photo et les pastilles sur la carte du flux, et la section « Repartir de zéro », dont chaque bouton demande confirmation.

**Impact sur F1, F2 et F3.**

- **F1** : chaque ingrédient créé agrandit le vecteur des recettes dans LinUCB. Sans adaptation, le premier import aurait cassé le flux. F4 agrandit donc l’état enregistré de chaque utilisateur à son chargement : λ sur la diagonale de A et 0 dans b pour chaque nouvel ingrédient. C’est mathématiquement neutre, ce que vérifie un test de propriété.
- **F2** : les unités de F4 donnaient des lignes illisibles dans la liste de courses, jusqu’à « 100 c. à café ». Une ligne passe en g, ou en ml pour un liquide, dès 25 g ou 25 ml.
- **F3** : le calcul carbone accepte les trois unités de F4, avec 1 c. à soupe = 15 ml, 1 c. à café = 5 ml et 1 pincée = 0,5 g. Cette modification touche le code de Hajar et reste à faire relire par elle.

**Tests.** `./gradlew build` se termine par `BUILD SUCCESSFUL` : 825 tests pour tout le projet, sans échec ni test ignoré. F4 en compte 421, en comptant chaque cas d’un test paramétré.

- **Domaine** : analyse des lignes, normalisation, conversions, Levenshtein, rapprochement, doublons et règles d’étiquetage (234 tests).
- **Propriétés, avec des graines fixes** : Levenshtein est comparé à sa définition récursive ; le statut du rapprochement est comparé à un calcul naïf ; un état LinUCB agrandi est égal à celui qu’on aurait obtenu en connaissant l’ingrédient dès le départ ; sur 500 recettes tirées au hasard, l’ordre des ingrédients ne change rien, un produit de luxe donne toujours `$$$` et ajouter un ingrédient gras ne rend jamais une recette plus saine.
- **Service**, avec de faux adaptateurs en mémoire : notamment, importer, supprimer puis réimporter les mêmes recettes ne crée aucun ingrédient en double.
- **Persistance** sur le schéma Flyway, et **API** avec MockMvc, cas d’erreur compris.
- **Mutations volontaires** : des règles ont été cassées exprès (seuil de gras, luxe ignoré, conversion d’une pièce, ordre de la suppression…), et chaque mutation a été détectée par au moins un test.

Couverture JaCoCo du module `importation` : 94,0 % des lignes et 83,3 % des branches ; pour tout le projet : 96,0 % et 86,0 %.

**Vérifications en conditions réelles**, sur la pile Docker :

- quatre imports de 50 recettes, en 55 à 66 secondes chacun, sans doublon, rejet ni erreur ; un deuxième clic sur Marmiton importe 50 nouvelles recettes ;
- la suppression des recettes importées efface 250 recettes, avec les propositions, réactions et menus qui les désignaient, et garde les recettes de démonstration et les ingrédients ; pendant un import, elle répond 409 ;
- sur 150 recettes réimportées, toutes ont une photo et deux étiquettes : `$` 53, `$$` 88 et `$$$` 9 ; gourmand 42, équilibré 103 et healthy 5 ;
- après 25 « J’aime », F1 et F2 fonctionnent sur les recettes importées, et la liste de courses n’affiche plus de quantité au-delà de 4 c. à café ;
- dans le navigateur, j’ai vérifié la photo et les pastilles sur les cartes, les boutons d’import et les deux réinitialisations, avec leur confirmation. Ces essais ont aussi révélé les deux premières limites ci-dessous.

**Limites.**

- **Liste de courses « au détail ».** F2 ne calcule paquets et restes que pour un ingrédient qui a un format de vente. Or les ingrédients créés par F4 n’en ont pas. Dans un menu de 7 repas tirés des recettes importées, 1 ligne sur 45 seulement est en paquets (« Œuf : 2 × 6, reste 1 »). Piste : des formats de vente par famille d’ingrédients (fromage 200 g, beurre 250 g, huile 1 L…), avec une unité choisie selon la famille.
- **F3 n’évalue pas les recettes importées.** J'admets que F4 aurait dû être la première feature à programmer car toutes les autres dépendent fortement des recettes que l'on récupère, F3 est fonctionnelle avec la data de démo mais pas encore avec celles importées par F4. F3 n’estime le carbone et la part de saison que si **chaque** ingrédient a une référence environnementale, et ces références n’existent que pour 40 ingrédients de la démonstration. Sur 50 recettes importées, aucune n’est donc évaluée : l’écran affiche « Indisponible ». Une simple équivalence de noms (« Poivrons verts » → poivron) ne suffirait pas : le sel, le poivre, le vin blanc ou le thym n’ont aucune référence. Les pistes sont un lien d’équivalence entre ingrédients, une estimation sur les seuls ingrédients connus avec son taux de couverture, et davantage de références AGRIBALYSE. Elles touchent la règle « aucun résultat partiel » de F3 et sont donc à décider avec Hajar.
- **« Healthy » est rare.** Les recettes que les sites mettent en tête sont surtout des plats traditionnels, riches en viande et en matières grasses. Sur les 50 premières recettes Marmiton, 35 contiennent de la viande rouge ou de la charcuterie, ce qui exclut « healthy », et 33 contiennent au moins un ingrédient gras. Seules 2 recettes sont « healthy ».
- **Erreurs de classement.** Les règles comptent les ingrédients gras sans mesurer leur part dans le plat : « Mont d’Or au four », un fromage entier, sort « équilibré ». Un ingrédient mal nommé échappe aux listes : « Foie » dans une terrine de foie gras, ou un fromage désigné par sa seule marque dans une quiche. Le prix ignore les quantités, et un produit de luxe absent des listes n’est pas reconnu.
- **Laya, en option, reste imprécis**, comme décrit plus haut.
- **Quantités approchées.** Une ligne sans quantité vaut 1 pincée, et l’ingrédient qu’elle crée reste en pincées : l’huile d’olive en est l’exemple principal. Entre unités sans équivalence exacte, 1 pièce vaut environ 100 g, ce qui se trompe sur un poulet entier. Les lignes composées (« sel et poivre ») et les marques (« Jambon … HERTA® ») restent dans le nom des ingrédients.
- **Droit des sites.** Seuls le nom, le lien, les ingrédients, la durée et l’adresse de la photo sont conservés ; l’image reste servie par le site d’origine. Les conditions d’utilisation de chaque site restent à vérifier.

**Part IA / part humaine.** À ma demande, l’IA (Claude Code) a écrit la grande majorité du code. Je le déclare ici, et les estimations le reflètent.

| Compétence | Part IA | Plafond |
|---|---|---|
| Idéation | 35 % | 30 % |
| Conception | 65 % | 30 % |
| Spécification | 80 % | 50 % |
| Algorithmique | 90 % | 40 % |
| Validation | 45 % | 20 % |
| Code | 95 % | 70 % |
| Tests | 100 % | 100 % |
| CI/CD | 95 % | 80 % |
| Rédaction | 90 % | 70 % |
| Débogage | 70 % | 70 % |

Ma part tient surtout aux décisions et à la validation :

- l’idée de la feature : importer des recettes depuis des sites et les étiqueter ;
- un choix à chaque question de conception : les sites, le lot de 50 et le curseur, les unités, le seuil de similarité, les pastilles, la colonne `active`, l’agrandissement de l’état de F1 ;
- les règles d’étiquetage de départ, puis le choix de leurs ajustements, et l’abandon de Laya comme méthode par défaut ;
- l’idée des photos, des deux réinitialisations et de la conversion de la liste de courses, avec son seuil ;
- la relecture de chaque étape, et les essais dans l’application, qui ont révélé les pastilles rares, les « 100 c. à café », la liste de courses sans paquets et les recettes non évaluées par F3.

![Part IA par compétence pour F4](part-ia/F4-import-recettes.svg){.araignee}

**Fiche détaillée.** La [fiche F4 — Import et étiquetage des recettes](https://github.com/Rayanekachbi/menuswipe/blob/feature/4-import-recettes/doc/features/v0.2.0-F4-import-recettes.md) détaille l’algorithme pas à pas, les questions posées à Laya, les alternatives écartées, les décisions prises en cours de développement et l’ensemble des tests.



