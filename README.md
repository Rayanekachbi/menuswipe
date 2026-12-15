# MenuSwipe

[![CI](https://github.com/Rayanekachbi/menuswipe/actions/workflows/ci.yml/badge.svg?branch=main)](https://github.com/Rayanekachbi/menuswipe/actions/workflows/ci.yml)
[![Release](https://img.shields.io/github/v/release/Rayanekachbi/menuswipe?include_prereleases)](https://github.com/Rayanekachbi/menuswipe/releases)
[![License](https://img.shields.io/badge/license-Apache%202.0-blue.svg)](LICENSE)
[![codecov](https://codecov.io/gh/Rayanekachbi/menuswipe/graph/badge.svg)](https://codecov.io/gh/Rayanekachbi/menuswipe)
[![Quality Gate](https://sonarcloud.io/api/project_badges/measure?project=Rayanekachbi_menuswipe&metric=alert_status)](https://sonarcloud.io/summary/new_code?id=Rayanekachbi_menuswipe)

Projet M1 MIAGE Apprentissage. **Page de projet : https://rayanekachbi.github.io/menuswipe/** · Le dossier de projet est dans [`doc/dossier.md`](doc/dossier.md), les règles de travail avec l'IA dans [`CLAUDE.md`](CLAUDE.md).

## Le projet

MenuSwipe aide à choisir ses repas. L'utilisateur découvre des recettes une à une et répond « J'aime » ou « Passer » ; ses réponses alimentent un modèle personnel. À partir des recettes aimées, l'application compose un menu de 1 à 14 repas qui limite les restes de paquets, puis donne la liste de courses. Elle permet aussi de comparer des recettes aimées selon leur empreinte carbone ou leurs ingrédients de saison, et d'importer de vraies recettes depuis des sites de cuisine, étiquetées par prix et par santé.

Équipe : Hajar JELTHI ([@Hajar-JLT23](https://github.com/Hajar-JLT23)) et Rayane KACHBI ([@Rayanekachbi](https://github.com/Rayanekachbi)).

## Features

| Version | Feature | Responsable | Algorithmes | Fiche |
|---|---|---|---|---|
| v0.1.0 | F1 — Flux adaptatif de recettes | Hajar | LinUCB | [fiche](doc/features/v0.1.0-F1-flux-recettes.md) |
| v0.1.0 | F2 — Composition du menu | Rayane | branch-and-bound | [fiche](doc/features/v0.1.0-F2-composition-menu.md) |
| v0.2.0 | F3 — Alternatives selon le carbone ou la saison | Hajar | calcul des indicateurs, filtrage et tri selon une priorité | [fiche](doc/features/v0.2.0-F3-alternatives-carbone-saison.md) |
| v0.2.0 | F4 — Import et étiquetage des recettes | Rayane | distance de Levenshtein normalisée, règles d'étiquetage | [fiche](doc/features/v0.2.0-F4-import-recettes.md) |

## Architecture

Front → **API REST** → **Back** → **BD**

| Couche | Technologie |
|--------|-------------|
| Front | HTML/CSS/JavaScript natif, sans build, servi par nginx |
| API REST | Spring Boot 4 (Spring MVC), documentée par OpenAPI / Swagger UI |
| Back | Java 21, Spring Data JPA, Bean Validation, **architecture hexagonale** |
| BD | PostgreSQL 17, schéma versionné par Flyway (H2 pour les tests) |
| Qualité | JUnit 5, AssertJ, ArchUnit, JaCoCo, Codecov, SonarCloud, GitHub Actions |
| Conteneurs | Docker, Docker Compose |

```
src/main/java/fr/miage/menuswipe/
├── api/                             endpoint technique /api/v1/info
├── config/                          configuration transverse (CORS)
├── catalogue/                       recettes et ingrédients
├── utilisateur/                     utilisateurs
├── flux/                            F1 : propositions, réactions, apprentissage LinUCB
├── menu/                            F2 : composition du menu et liste de courses
├── comparaison/                     F3 : carbone, saison et alternatives
└── importation/                     F4 : import, rapprochement et étiquetage des recettes
    ├── domain/                      Java pur : modèle, règles métier, algorithmes
    ├── application/                 cas d'utilisation, sans framework
    │   ├── port/in/                 interfaces appelées par les adaptateurs entrants
    │   ├── port/out/                interfaces implémentées par les adaptateurs sortants
    │   └── service/
    ├── adapter/
    │   ├── in/web/                  contrôleurs REST, DTO, erreurs problem+json
    │   └── out/                     persistance, HTTP, ports des autres modules
    └── config/                      assemblage Spring de l'hexagone
src/main/resources/db/migration/     migrations Flyway V1__..., V2__...
src/main/resources/db/demo/          jeu de démonstration (profil demo)
front/                               client web, ne parle qu'à l'API
laya/                                service Laya, optionnel (étiquetage de F4)
doc/                                 dossier (Markdown → PDF), fiches de features, araignées part IA
site/                                page de projet (GitHub Pages)
```

Chaque module suit le même découpage. Les dépendances vont toujours vers le domaine : `ArchitectureHexagonaleTest` fait échouer le build sinon. Un module n'utilise un autre module que par ses ports.

## Lancer

Toute l'application, avec le jeu de démonstration :

```bash
docker compose up -d --build
```

- Front : http://localhost:8000
- API : http://localhost:8080/api/v1/info
- Swagger UI : http://localhost:8080/swagger-ui.html
- Santé : http://localhost:8080/actuator/health
- PostgreSQL : `localhost:5433`, base, utilisateur et mot de passe `menuswipe`

Par défaut, F4 étiquette les recettes importées par des règles. Pour l'étiquetage par le modèle Laya, optionnel, le service `laya` ne démarre qu'avec son profil ; son premier démarrage télécharge le modèle :

```bash
ETIQUETAGE_METHODE=laya docker compose --profile laya up -d --build
```

La clé de Laya, si elle est nécessaire, passe par la variable d'environnement `LAYA_API_KEY`, jamais par le dépôt.

Sans Docker, pour le développement :

```bash
./gradlew bootRun --args='--spring.profiles.active=h2,demo'       # H2 en mémoire + jeu de démonstration
python3 -m http.server 8000 -d front                              # front sur http://localhost:8000
```

## Tester

```bash
./gradlew build          # compile, tests unitaires + intégration + architecture, couverture
open build/reports/jacoco/test/html/index.html
```

Conventions : `*Test` pour les tests unitaires (sans Spring), `*IT` pour les tests d'intégration.

## Dossier PDF

```bash
make -C doc              # pandoc + WeasyPrint (pip install weasyprint) ; mise en page dans doc/style.css
```

Chaque feature a son araignée « part IA / part humaine », générée depuis `doc/part-ia/<feature>.json` à chaque compilation. L'araignée du projet, `doc/part-ia.json`, est prévue pour la fin du projet.

## Livrer une version

Pousser un tag suffit : la CI construit l'application et la documentation, puis publie la release avec le jar et `dossier.pdf`.

```bash
git tag -a v0.2.0 -m "Livraison v0.2.0" && git push origin v0.2.0
```

## Contribuer

Une branche et une pull request par feature, relue par l'autre membre. Voir [CLAUDE.md](CLAUDE.md) pour les règles de travail avec l'IA.

## Licence

[Apache 2.0](LICENSE)
