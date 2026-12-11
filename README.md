# PakFinder

Application **collaborative** de signalement de places de stationnement libres à Brest : les utilisateurs signalent les places qu'ils voient, les autres les consultent sur une carte interactive et les confirment ou les déclarent occupées.

Projet IHM (M1 Ingénierie du Logiciel, UBO) en **Kotlin + Compose Multiplatform (Desktop)**, construit avec **Gradle**.

**Auteurs** : YAKOUBI Nassim, EL BOUYAHAOUI Oussama.
**Enseignant** : Jean-Charles Roger (Ellidiss).

---

## 1. Lancer le projet

**Prérequis** : JDK **21** (Gradle 8.14 ne fonctionne pas avec un JDK 25 ou plus), IntelliJ IDEA (Community suffit). Aucune clé d'API, aucune connexion Internet nécessaire pour utiliser l'application (Internet sert seulement à Gradle, la première fois, pour télécharger les dépendances).

```bash
# Linux / macOS
./gradlew run
# Windows
gradlew.bat run
```

Sous IntelliJ : ouvrir le dossier du projet, attendre l'import Gradle, vérifier que le **JDK du projet est le 21** (File > Project Structure > SDK), puis lancer `main` dans `Main.kt` (flèche verte).
`App()` possède aussi un `@Preview` pour voir l'écran sans lancer l'application.

Sur les machines de TP, ajouter d'abord dans `~/.bashrc` :
`export GRADLE_USER_HOME="/public/gradle-$(whoami)"`

---

## 2. Fonctionnalités

| Section du sujet | Ce qui est réalisé |
|---|---|
| 2.1 Carte | Carte centrée sur la position, marqueurs **vert / orange / rouge** selon la fraîcheur, clic sur un marqueur pour ouvrir sa fiche (adresse, type, heure, distance), bouton « Recentrer », glisser pour déplacer, molette et boutons +/- pour zoomer, recherche d'adresse avec suggestions |
| 2.2 Signalement | Bouton « Signaler une place » (à la position GPS), choix du type, de la catégorie, note facultative (80 caractères), boutons **Confirmer** et **Occupée** pour les autres utilisateurs, **expiration automatique après 30 min** |
| 2.3 Filtres | Type (Gratuit, Payant, Zone bleue), catégorie (Standard, PMR, Électrique, Moto, Livraison), distance (100 m, 250 m, 500 m, 1 km), fraîcheur (5, 15, 30 min), compteur de places en direct |
| 2.4 Historique | Enregistrement **local** (`~/.pakfinder/history.tsv`), relancer une recherche en un clic, supprimer une ligne ou tout effacer |
| 3 Maquettes | Écrans Carte, Signalement, Filtres, Historique, avec la barre du bas Carte / Historique / Réglages |

### Vocabulaire du stationnement

- **Gratuit** : aucune limite ni paiement.
- **Payant** : paiement à l'horodateur ou par application.
- **Zone bleue** : gratuit mais limité dans le temps (souvent 1 h 30 à 2 h), avec un **disque de stationnement** posé derrière le pare-brise.
- **Catégories** : Standard, PMR (personnes à mobilité réduite), Électrique (borne de recharge), Moto, Livraison.

---

## 3. Règles de fonctionnement

| Règle | Valeur | Où dans le code |
|---|---|---|
| Une place expire | 30 min après sa **dernière confirmation** | `EXPIRATION_MINUTES`, `ParkingSpot.isExpired` |
| Couleur verte | moins de 5 min | `FRESH_LIMIT_MINUTES`, `Freshness` |
| Couleur orange | de 5 à 15 min | `MEDIUM_LIMIT_MINUTES` |
| Couleur rouge | plus de 15 min (probablement prise) | `Freshness.OLD` |
| Place retirée | après **2 votes « occupée »** | `OCCUPIED_THRESHOLD`, `AppState.markOccupied` |
| Un seul vote | une confirmation ou un « occupée » par place | `ratedIds`, `AppState.hasRated` |
| Confirmer | +1 confirmation et la place repart pour 30 min | `AppState.confirm` |
| Distance par défaut | 500 m | `DEFAULT_DISTANCE` |
| Historique | 50 lignes maximum, sans doublon | `AppState.addHistory` |
| Mise à jour de l'heure | toutes les 5 s | `LaunchedEffect` dans `Main.kt` |

---

## 4. Choix de conception

- **Pas de vrai GPS ni de vraie carte** : un PC n'a pas de GPS et le sujet n'impose pas d'API externe. La carte est un **plan schématique dessiné avec `Canvas`** (grille de 9 × 9 rues portant des noms de rues de Brest, espacées de 250 m). La position est **simulée** dans l'écran *Réglages*. L'application fonctionne **sans Internet**.
- **Collaboratif simulé** : sans serveur, les signalements restent locaux et en mémoire. 12 signalements de démonstration sont chargés au démarrage (rechargeables dans *Réglages*).
- **Seul l'historique est persistant** : il est écrit dans un fichier texte (TSV) pour ne pas dépendre d'une base de données.
- **Coordonnées en mètres** sur un plan local (`GeoPoint(x, y)`), pas en latitude/longitude : les distances se calculent simplement avec Pythagore.
- **Brouillon local pour les formulaires** (signalement, filtres) : l'état global n'est modifié qu'au clic sur *Publier* ou *Appliquer*.

---

## 5. Architecture

Principe du cours : **`f(état) = UI`**. Tout l'état est dans une seule classe, `AppState`. Les écrans lisent cet état et appellent ses fonctions. Quand l'état change, Compose recompose automatiquement les parties de l'interface qui en dépendent.

```
Main.kt  (fenêtre, navigation, horloge 5 s, messages)
   └─ écran choisi selon state.screen
        MapScreen / ReportScreen / FiltersScreen / HistoryScreen / SettingsScreen
                 │ lisent et appellent
                 ▼
             AppState ──► Model.kt, Geo.kt, Filters.kt   (données et règles)
                 │
                 └──► HistoryStore.kt                    (fichier sur disque)
```

### Rôle de chaque fichier (`src/main/kotlin/pakfinder/`)

| Fichier | Rôle |
|---|---|
| `Main.kt` | Point d'entrée `main()`, fenêtre, `App()`, barre de navigation, horloge et Snackbar |
| `AppState.kt` | **L'état** (`mutableStateOf`, `mutableStateListOf`) et **toutes les actions** : signaler, confirmer, occupée, recherche, filtres, historique, carte |
| `Model.kt` | Constantes, enums `SpotType`, `SpotCategory`, `Freshness`, et `ParkingSpot` (data class immuable) |
| `Geo.kt` | `GeoPoint`, `Street`, `Place`, et `MapData` (rues, repères, recherche d'adresse, rue la plus proche) |
| `Filters.kt` | `SpotFilters` (types, catégories, distance, fraîcheur) avec `matches` et `summary` |
| `Format.kt` | Affichage des distances, heures, jours, et fonction d'extension `String.normalized()` |
| `Components.kt` | Palette, thème, `ScreenHeader`, `SelectChip`, `ChipRow<T>` générique, `DarkButton` |
| `MapScreen.kt` | Écran principal : `Canvas` de la carte, recherche, suggestions, fiche d'une place, zoom |
| `ReportScreen.kt` | Formulaire « Signaler une place » |
| `FiltersScreen.kt` | Écran des filtres (brouillon puis « Appliquer ») |
| `HistoryStore.kt` | `HistoryEntry` et lecture/écriture du fichier d'historique |
| `HistoryScreen.kt` | Liste de l'historique (`LazyColumn`) |
| `SettingsScreen.kt` | Position simulée et rechargement des données de démo |

### Fichiers du projet

| Fichier | Rôle |
|---|---|
| `build.gradle.kts` | Configuration Gradle : plugins Kotlin et Compose, dépendances, classe principale `pakfinder.MainKt` |
| `settings.gradle.kts` | Nom du projet |
| `gradlew`, `gradlew.bat`, `gradle/wrapper/` | Wrapper : télécharge la bonne version de Gradle (8.14.3) |
| `docs/PROMPTS.md` | Prompts utilisés avec l'IA, par étape et par fonction |
| `docs/GUIDE_GIT.md` | Organisation Git du binôme |

### Notions du cours utilisées

`@Composable`, recomposition, `remember`, `mutableStateOf` / `mutableStateListOf`, délégation `by`, `data class` + `copy()`, `enum class`, `object`, null-safety (`?.`, `?:`), lambdas, fonctions d'extension, génériques, `Modifier`, `Row` / `Column` / `Box`, `LazyColumn`, `Canvas`, `LaunchedEffect` et coroutines (`delay`), `Scaffold`, `@Preview`.

---

## 6. Tests manuels

1. **Couleurs** : au lancement, la carte affiche des marqueurs verts, orange et rouges.
2. **Fiche** : cliquer un marqueur ouvre sa fiche ; en cliquer un autre la change.
3. **Carte** : glisser déplace, la molette zoome, la cible recentre.
4. **Signalement** : *Signaler une place*, choisir un type, *Publier* : un marqueur vert apparaît à la position de l'utilisateur.
5. **Votes** : *Confirmer* est possible une seule fois par place ; deux *Occupée* retirent la place.
6. **Expiration** : une place de plus de 30 min disparaît (la démo contient des places proches de la limite).
7. **Filtres** : choisir « Zone bleue » et 250 m, *Appliquer* : seules les places correspondantes restent ; la pastille résume les filtres.
8. **Historique** : une recherche ou un filtre ajoute une ligne ; cliquer la relance ; la croix supprime ; *Tout effacer* vide la liste.
9. **Persistance** : fermer puis relancer l'application : l'historique est conservé.
10. **Réglages** : changer la position (Gare, Port), puis signaler : la place apparaît à cet endroit.

---

## 7. Organisation du travail

- Travail en **binôme**, avec une **branche et une pull request par fonctionnalité** (`feature/carte`, `feature/signalement`, `feature/filtres`, `feature/historique`, `feature/reglages`), relues par l'autre membre.
- Le développement a été assisté par une IA (Claude). **Tous les prompts sont dans `docs/PROMPTS.md`.** Les auteurs ont relu, testé et compris le code, et peuvent l'expliquer fichier par fichier.

## 8. Limites et pistes d'amélioration

- Pas de serveur : les signalements ne sont pas partagés entre utilisateurs (piste : API REST + base de données).
- Pas de vrai GPS ni de vraie carte (piste : coordonnées géographiques réelles et fond de carte OpenStreetMap).
- Pas de tests automatisés (piste : tests unitaires de `SpotFilters`, `ParkingSpot` et `AppState`).
- Seul l'historique est sauvegardé ; les signalements sont perdus à la fermeture.