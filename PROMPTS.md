# Prompts utilisés (IA : Claude)

**Auteurs** : YAKOUBI Nassim, EL BOUYAHAOUI Oussama — projet IHM, Kotlin + Compose Multiplatform.

## Comment lire ce document

- Nous avons construit PakFinder **avec l'aide de Claude (Anthropic)**, étape par étape, une fonctionnalité à la fois, un fichier à la fois.
- Chaque prompt ci-dessous est la **formulation propre** de ce que nous avons demandé à chaque étape, organisée **par étape et par fonction**. Le contenu et l'ordre suivent nos échanges réels ; le wording est reformulé pour être lisible.
- La section **« Corrections et questions réelles »** (en fin de document) reprend les problèmes que nous avons rencontrés et signalés pendant le travail.
- **Rôle de chacun** : l'IA a généré le code proposé ; nous l'avons copié fichier par fichier, compilé, testé à la main, corrigé quand il y avait des erreurs, et nous avons demandé des explications pour pouvoir le défendre à l'oral.

---

## Étape 0 : cadrage du projet

**P0.1 — Contexte et contraintes**
> J'ai un projet IHM à rendre en **Kotlin + Compose Multiplatform (Desktop)** avec **Gradle**. Le projet doit compiler et s'exécuter, nous devons pouvoir expliquer le code, et la présentation doit contenir une maquette et tous les prompts utilisés. Voici le sujet de notre idée, **PakFinder** : une application collaborative de places de parking à Brest, avec carte (marqueurs vert/orange/rouge), signalement, confirmations, expiration à 30 min, filtres et historique local. Propose un découpage en étapes simples.

**P0.2 — Choix techniques**
> Nous travaillons sur Windows avec IntelliJ IDEA. Donne-moi le `build.gradle.kts`, le `settings.gradle.kts` et une fenêtre de départ qui s'ouvre, pour vérifier que Gradle et le JDK fonctionnent avant de coder les fonctionnalités.


---

## Étape 1 : la carte (`feature/carte`)

**Modèle de données**
- **P1.1 — `Model.kt`** : « Écris les constantes (expiration 30 min, seuils 5 et 15 min, 2 votes « occupée »), les enums `SpotType` (Gratuit, Payant, Zone bleue), `SpotCategory` (Standard, PMR, Électrique, Moto, Livraison), `Freshness` (couleur et libellé), et la data class immuable `ParkingSpot` avec `ageMinutes`, `freshness(now)` et `isExpired(now)`. »

**Géographie sans GPS ni Internet**
- **P1.2 — `Geo.kt`** : « Il n'y a pas de GPS ni d'API autorisée. Fais une carte schématique en mètres : `GeoPoint` avec `distanceTo`, `Street`, `Place`, et un `object MapData` avec une grille de rues portant des noms de rues de Brest, 3 repères (Centre-ville, Gare, Port), `findPlace`, `suggest` et `nearestStreetName`. »

**Affichage**
- **P1.3 — `Format.kt`** : « Écris `formatDistance`, `formatTime`, `ageLabel` et une fonction d'extension `String.normalized()` qui enlève les accents et passe en minuscules pour la recherche d'adresse. »
- **P1.4 — `Components.kt`** : « Fais les composants réutilisables : palette, thème Material, en-tête d'écran, titre de section, pastille sélectionnable, `ChipRow<T>` générique et bouton sombre. »

**État de l'application**
- **P1.5 — `AppState.kt` (première version)** : « Applique le principe du cours f(état) = UI : une classe `AppState` avec `mutableStateOf` pour l'écran, la position, la caméra de la carte (centre, zoom), la sélection et la recherche, `mutableStateListOf` pour les places, et les fonctions `visibleSpots`, `tick` (met à jour l'heure et supprime les places expirées), `loadDemoSpots` (12 places d'exemple), `toScreen` (mètres vers pixels), `panBy`, `zoomIn/Out`, `onMapTap`, `recenter`, `search` et `goToPlace`. »

**Écran principal**
- **P1.6 — `MapScreen.kt`** : « Dessine la carte avec un `Canvas` : rues, repères, cercle de zone, marqueurs colorés selon la fraîcheur, position de l'utilisateur. Ajoute le glisser pour déplacer, la molette pour zoomer, le clic sur un marqueur pour ouvrir sa fiche, la barre de recherche avec suggestions, les boutons zoom et recentrer, la légende et le bouton « Signaler une place ». »
- **P1.7 — `Main.kt`** : « Écris `App()` avec `Scaffold`, une coroutine `LaunchedEffect` qui appelle `tick()` toutes les 5 s, un Snackbar piloté par `state.message`, la navigation par un `when` sur `state.screen`, un `@Preview` et le `main()` de la fenêtre. »

---

## Étape 2 : le signalement (`feature/signalement`)

- **P2.1 — `ReportScreen.kt`** : « Fais l'écran « Signaler une place » : position actuelle, choix du type et de la catégorie avec `ChipRow`, note facultative limitée à 80 caractères, bouton « Publier ». Utilise un brouillon local avec `remember`. »
- **P2.2 — `report()`** : « Dans `AppState`, écris `report(type, category, note)` : crée la place à la position de l'utilisateur, recentre la carte, sélectionne la place, et réinitialise les filtres si la place serait masquée. »
- **P2.3 — `confirm()`** : « Écris `confirm(id)` : +1 confirmation, la place est « revue » donc repart pour 30 min, un seul vote par place. »
- **P2.4 — `markOccupied()`** : « Écris `markOccupied(id)` : +1 vote « occupée » ; à 2 votes, la place est retirée de la carte. Empêche de voter deux fois avec `ratedIds`. »
- **P2.5 — Expiration** : « Explique comment l'expiration à 30 minutes est mesurée et comment la place disparaît toute seule de la carte. »

---

## Étape 3 : les filtres (`feature/filtres`)

- **P3.1 — `Filters.kt`** : « Écris la data class `SpotFilters` (types, catégories, distance max, âge max) avec `isActive`, `matches(spot, from, now)` et `summary()`. Ensemble vide = « tout accepter ». »
- **P3.2 — `FiltersScreen.kt`** : « Fais l'écran des filtres avec le pattern brouillon : on modifie une copie locale et on applique seulement avec « Appliquer ». Ajoute un `Slider` sur les distances (100 m, 250 m, 500 m, 1 km), les pastilles de fraîcheur, « Réinitialiser » et un compteur de places en direct. »
- **P3.3 — Branchement** : « Adapte `AppState.visibleSpots`, `applyFilters`, la barre de recherche (icône de filtres) et la pastille de zone dans `MapScreen`, et ajoute l'écran dans `Main.kt`. »

---

## Étape 4 : l'historique (`feature/historique`)

- **P4.1 — `HistoryStore.kt`** : « Sauvegarde l'historique en local dans `~/.pakfinder/history.tsv` (une ligne par recherche, champs séparés par des tabulations), avec `load`, `save`, `format` et `parse`. Une erreur d'écriture ne doit pas faire planter l'application. »
- **P4.2 — `HistoryScreen.kt`** : « Fais l'écran « Historique » avec une `LazyColumn` : relancer la recherche en un clic, supprimer une ligne, « Tout effacer », message si la liste est vide. »
- **P4.3 — `AppState`** : « Ajoute `addHistory` (sans doublon, 50 entrées maximum, sauvegarde), `replay`, `deleteHistory` et `clearHistory`. Ajoute `dayLabel` (aujourd'hui, hier, jour de la semaine) dans `Format.kt`. »
- **P4.4 — Navigation** : « Ajoute la barre du bas (Carte / Historique) avec `BottomNavigation`, visible seulement sur les écrans principaux. »

---

## Étape 5 : les réglages (`feature/reglages`)

- **P5.1 — `SettingsScreen.kt`** : « Fais l'écran « Réglages » : choisir la position GPS simulée parmi les repères, recharger les signalements de démonstration, et une section « À propos ». »
- **P5.2 — `changeUserPlace()`** : « Écris `changeUserPlace(place)` dans `AppState` : change la position simulée, recentre la carte et affiche un message. Ajoute l'onglet « Réglages » dans la barre du bas. »

---
## Ce que nous avons vérifié nous-mêmes

- Le projet **compile et s'exécute** avec `./gradlew run` (JDK 21).
- Chaque étape a été **testée à la main** (voir la section « Tests manuels » du README).
- Nous avons **relu le code fichier par fichier** et préparé les réponses aux questions probables.