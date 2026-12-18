# SeriesTrack

Application Android en **Kotlin / Jetpack Compose / Material 3** qui permet de parcourir les séries TV de
l'API publique [EpisoDate](https://www.episodate.com/api) : une liste paginée avec barre de recherche, puis la
fiche détaillée de chaque série. Aucune donnée n'est enregistrée sur l'appareil : tout est chargé depuis l'API.

| Liste des séries | Recherche | Fiche détaillée | Épisodes par saison | Tablette / paysage |
|:---:|:---:|:---:|:---:|:---:|
| ![Liste](docs/screenshots/01-liste.png) | ![Recherche](docs/screenshots/02-recherche.png) | ![Fiche](docs/screenshots/03-fiche.png) | ![Épisodes](docs/screenshots/04-episodes.png) | ![Deux volets](docs/screenshots/05-paysage.png) |

**▶ Vidéo de démonstration** (2 min 29, sans son, une légende par étape) :
[SeriesTrack-demo.mp4](https://github.com/ilan8chd/SeriesTrack/releases/download/v1.0/SeriesTrack-demo.mp4)
· **APK de debug** : [SeriesTrack-v1.0.apk](https://github.com/ilan8chd/SeriesTrack/releases/download/v1.0/SeriesTrack-v1.0.apk)
— tous deux joints à la release [v1.0](https://github.com/ilan8chd/SeriesTrack/releases/tag/v1.0) du dépôt.

---

## Sommaire

1. [Membres du binôme](#membres-du-binôme)
2. [Fonctionnalités](#fonctionnalités)
3. [Étape 0 – Structure JSON relevée](#étape-0--structure-json-relevée)
4. [Architecture du projet](#architecture-du-projet)
5. [Bonus réalisés](#bonus-réalisés)
6. [Règles de code et qualité](#règles-de-code-et-qualité)
7. [Lancer le projet](#lancer-le-projet)
8. [Répartition du travail](#répartition-du-travail)
9. [Crédits](#crédits)

---

## Membres du binôme

| Nom | Prénom | Compte GitHub |
|---|---|---|
| **CHAHDI** | Ilan | [ilan8chd](https://github.com/ilan8chd) |
| **EL IDRISSI** | Ziad | _à compléter_ |

---

## Fonctionnalités

### Écran 1 – Liste des séries (écran principal)

- Barre de recherche Material 3 (`OutlinedTextField`) en haut de l'écran, avec une icône pour effacer la saisie.
- Sans recherche : les séries populaires (`most-popular`). Recherche validée au clavier : les résultats (`search`).
- Effacer la recherche (icône ✕ ou champ vidé) ramène aux séries populaires.
- `LazyVerticalGrid` adaptative (`GridCells.Adaptive(112.dp)` : 3 colonnes sur téléphone, davantage sur tablette ;
  96 dp sur un écran bas, pour garder 3 colonnes dans le volet de la liste en paysage) :
  l'affiche remplit la carte, avec en surimpression le nom, la chaîne, le pays (drapeau + nom en français) et le
  statut (pastille à point coloré : en cours, terminée, annulée, à confirmer, en développement).
- Pagination : la page suivante se charge en approchant du bas de la grille, pour les populaires comme pour la
  recherche, sans jamais dépasser `pages` et sans doublon.
- États gérés : chargement initial (grille d'affiches « squelette » animée), chargement de la page suivante (indicateur
  en bas de liste), erreur avec bouton « Réessayer » (y compris sur une page suivante), aucun résultat (avec bouton
  pour effacer la recherche).
- En-tête « Séries populaires · 30 411 séries » ou « Résultats pour « arrow » · 7 séries », bouton de retour en haut.
- La barre du titre se replie quand on descend dans la grille et revient dès qu'on remonte
  (`enterAlwaysScrollBehavior`) : les affiches gagnent sa hauteur, ce qui compte surtout en paysage.
- Un clic sur une série ouvre sa fiche.

### Interface : thème « cinéma »

Le sujet impose la disposition (recherche en haut, grille en dessous ; fiche dans une seule `LazyColumn`) et laisse
le style libre. SeriesTrack utilise un thème **Material 3** sombre façon plateforme de streaming : noir profond, accent
rouge pour les actions, affiches mises en valeur, logo texte « SERIES**TRACK** » et icône assortie. Toutes les
couleurs passent par le `colorScheme` du thème (`ui/theme`), les composants restent ceux de Material 3. Les dates,
nombres et pays sont toujours écrits en français, même sur un téléphone réglé dans une autre langue.

### Écran 2 – Fiche détaillée

- Chargée par `show-details` avec le `permalink` reçu en argument de navigation (route typée).
- Image principale (affiche sur fond flouté qui se fond dans le noir), nom, chaîne, pays, statut ; le nom passe dans la
  barre du haut quand on fait défiler.
- Note (★ 9,1/10 et nombre de votes), durée d'un épisode, période de diffusion, dates exactes de début et de fin
  (« en cours », ou date du dernier épisode quand l'API ne donne pas de fin).
- Genres en puces dans une `LazyRow`.
- Description **sans balises HTML** (`AnnotatedString.fromHtml` : gras, italique et liens conservés), repliable.
- Encart « Prochain épisode » si `countdown` n'est pas `null` : saison, numéro, titre, date et heure locales,
  « Dans 3 jours ».
- Galerie des images (`pictures`) dans une `LazyRow`.
- Épisodes groupés par saison avec un `stickyHeader` par saison ; épisodes à venir signalés.
- Bouton « Voir la bande-annonce » quand l'API fournit `youtube_link`.
- Bouton retour dans la barre du haut ; états chargement et erreur gérés comme sur l'écran 1.

---

## Étape 0 – Structure JSON relevée

Les trois endpoints ont été ouverts et analysés le 18/12/2026 avant d'écrire les `data class`
(réponses enregistrées dans [`app/src/test/resources/json`](app/src/test/resources/json), réutilisées par les tests).
URL de base : `https://www.episodate.com/api/`.

### `GET most-popular?page=1` et `GET search?q=arrow&page=1`

```json
{
  "total": 30411,
  "page": 1,
  "pages": 1521,
  "tv_shows": [
    {
      "id": 35624,
      "name": "The Flash",
      "permalink": "the-flash",
      "start_date": "2014-10-07",
      "end_date": null,
      "country": "US",
      "network": "The CW",
      "status": "Ended",
      "image_thumbnail_path": "https://static.episodate.com/images/tv-show/thumbnail/35624.jpg"
    }
  ]
}
```

| Champ | Type relevé | Peut être `null` / vide | Classe Kotlin |
|---|---|---|---|
| `total`, `page`, `pages` | nombre | non | `ShowListResponse` |
| `tv_shows` | tableau (20 éléments max) | vide si aucun résultat | `List<TvShow>` |
| `id` | nombre | non | `TvShow.id: Int` |
| `name`, `permalink` | texte | non | `String` |
| `start_date` | texte | **oui, et formats variés** | `String?` |
| `end_date` | texte | **souvent `null`** | `String?` |
| `country` | texte (code ISO à 2 lettres : US, GB, FR, JP, KR…) | rarement | `String?` |
| `network` | texte | **oui** | `String?` |
| `status` | texte : `Running`, `Ended`, `Canceled/Ended`, `To Be Determined`, `In Development` | non | `String?` |
| `image_thumbnail_path` | texte (URL jpg ou gif, 250 × 322 px) | **parfois sans image** | `String?` |

Recherche sans résultat : `{"total":0,"page":1,"pages":0,"tv_shows":[]}`.

### `GET show-details?q=arrow`

```json
{
  "tvShow": {
    "id": 29560, "name": "Arrow", "permalink": "arrow",
    "url": "https://www.episodate.com/tv-show/arrow",
    "description": "Arrow is an American television series … <br>…",
    "description_source": "http://en.wikipedia.org/wiki/Arrow_%28TV_series%29",
    "start_date": "2012-10-10", "end_date": null,
    "country": "US", "status": "Ended", "runtime": 60, "network": "The CW",
    "youtube_link": null,
    "image_path": "https://static.episodate.com/images/tv-show/full/29560.jpg",
    "image_thumbnail_path": "https://static.episodate.com/images/tv-show/thumbnail/29560.jpg",
    "rating": "9.1052", "rating_count": 656,
    "countdown": null,
    "genres": ["Drama", "Action", "Science-Fiction"],
    "pictures": ["https://static.episodate.com/images/episode/29560-242.jpg", "…"],
    "episodes": [
      { "season": 1, "episode": 1, "name": "Pilot", "air_date": "2012-10-11 00:00:00" }
    ]
  }
}
```

| Champ | Type relevé | Peut être `null` / vide | Classe Kotlin |
|---|---|---|---|
| `description` | texte **pouvant contenir du HTML** (`<br>`, `<b>`…) | oui | `String?` |
| `runtime` | nombre (minutes) | oui | `Int?` |
| `rating` | **texte (« 9.1052 ») ou nombre (`0` si aucun vote)** | – | `String?` + `ratingValue: Double?` |
| `rating_count` | nombre | – | `Int?` |
| `image_path` | texte (affiche 332 × 500 px) | oui | `String?` |
| `youtube_link` | texte (identifiant de vidéo) | **souvent `null`** | `String?` |
| `countdown` | objet `{season, episode, name, air_date}` | **`null` sans épisode à venir** | `Countdown?` |
| `genres` | tableau de textes | vide possible | `List<String>` |
| `pictures` | tableau d'URL (275 × 180 px) | vide possible | `List<String>` |
| `episodes` | tableau d'objets `{season, episode, name, air_date}` | vide possible (815 pour *The Simpsons*) | `List<Episode>` |
| `air_date` | texte « yyyy-MM-dd HH:mm:ss » **en GMT** | – | `String?` |

### Pièges relevés et traitement dans le code

| # | Constat (étape 0) | Traitement |
|---|---|---|
| 1 | `rating` arrive en texte (`"9.1052"`) ou en nombre (`0`). | Lu en `String?` (Gson accepte les deux), converti par `ShowDetails.ratingValue`. |
| 2 | Une série inconnue renvoie `{"tvShow":[]}` : un **tableau vide** au lieu d'un objet. | `ShowDetailsResponseDeserializer` lit ce cas comme `null`, le Repository renvoie « série introuvable ». |
| 3 | Une page au-delà de `pages` renvoie… **la page 1** (doublons garantis). | On ne demande jamais au-delà de `pages`, on vérifie le numéro de page reçu et on retire les doublons par `id`. |
| 4 | `end_date` vaut `null` même pour des séries terminées. | Affichage « en cours », date du dernier épisode, ou « non communiquée ». |
| 5 | `start_date` : `"2014-10-07"`, `"Aug/03/2007"`, `"2009"` ou `""`. | `parseApiDate` gère les quatre cas. |
| 6 | `image_thumbnail_path` vaut parfois `"https://static.episodate.com"` (aucune image). | `toImageUrlOrNull` l'écarte : icône de télévision à la place. |
| 7 | Dates de diffusion en GMT. | Converties dans le fuseau du téléphone (`parseAirDate`). |
| 8 | `description` peut contenir du HTML (`<br>` dans celle de *The Simpsons*). | `AnnotatedString.fromHtml` : texte mis en forme, sans balises. |
| 9 | Un champ peut manquer. | Toutes les propriétés des `data class` ont une valeur par défaut : Gson utilise alors le constructeur sans argument au lieu de laisser `null` dans un type non nullable. |

---

## Architecture du projet

Architecture **MVVM** vue en cours, avec une seule activité et Navigation Compose. Les écrans ne parlent qu'à leur
ViewModel ; seul le Repository appelle l'API ; rien n'est stocké sur l'appareil.

```mermaid
flowchart TD
    A["ShowListScreen<br/>recherche · grille paginée"] -- "permalink" --> B["ShowDetailScreen<br/>infos · genres · galerie · épisodes"]
    A --> C["ShowListViewModel<br/>requête, page courante, liste cumulée"]
    B --> D["ShowDetailViewModel<br/>lit le permalink avec toRoute()"]
    C --> E["ShowRepository<br/>most-popular · search · show-details → Result&lt;T&gt;"]
    D --> E
    E --> F["EpisodateApi (Retrofit + Gson + OkHttp)"]
    F --> G[("API EpisoDate (HTTPS)")]
```

Les appels et événements descendent (écran → ViewModel → Repository → API), l'état remonte en `StateFlow`
collecté avec `collectAsStateWithLifecycle()`.

```
com.example.seriestrack
├── MainActivity.kt               setContent { SeriesTrackTheme { AppNavHost() } }
├── SeriesTrackApp.kt             @HiltAndroidApp (bonus Hilt)
├── navigation
│   ├── Routes.kt                 @Serializable ShowList, ShowDetail(permalink)
│   └── AppNavHost.kt             NavHost, transitions, mise en page deux volets
├── di
│   └── NetworkModule.kt          fournit EpisodateApi à Hilt (bonus)
├── data
│   ├── model                     ShowListResponse, TvShow, ShowDetailsResponse, ShowDetails (+ Episode, Countdown)
│   ├── remote                    EpisodateApi (3 endpoints), RetrofitInstance (baseUrl, Gson, logs)
│   └── repository                ShowRepository : appelle l'API, renvoie Result<T>
└── ui
    ├── list                      ShowListUiState, ShowListViewModel, ShowListScreen, ShowCard, SearchField
    ├── detail                    ShowDetailUiState, ShowDetailViewModel, ShowDetailScreen, ShowDetailSections
    ├── components                LoadingView, ErrorView, EmptyView, ShowImage, StatusBadge, Formatters, ErrorMessages
    ├── preview                   données d'exemple des @Preview
    └── theme                     couleurs, typographie, thème Material 3 clair / sombre
```

### Points clés

- **État d'écran** : `sealed interface` `Loading / Success / Error` pour chaque écran, exposée en `StateFlow`
  (`MutableStateFlow` privé, `StateFlow` public), collectée avec `collectAsStateWithLifecycle()`.
  « Aucun résultat » est un `Success` avec une liste vide.
- **Pagination** dans `ShowListViewModel` : page courante, nombre total de pages, liste cumulée sans doublon.
  Un seul `Job` de chargement à la fois : aucun appel en double, même si l'écran redemande la page suivante.
  L'écran observe la position de la grille (`snapshotFlow`) et appelle `loadNextPage()` près de la fin.
- **Recherche** : le texte saisi est conservé dans le ViewModel (`SavedStateHandle`, il survit à la rotation) ;
  une nouvelle recherche repart de la page 1 et annule la précédente.
- **Erreurs** : le Repository renvoie un `Result<T>` (sans avaler l'annulation des coroutines) ; le ViewModel le
  traduit en message de `strings.xml` (réseau, serveur, série introuvable, réponse inattendue).
- **Navigation** : routes typées `@Serializable`, `ShowDetail(permalink)` en argument ; le `ShowDetailViewModel`
  lit le permalink avec `savedStateHandle.toRoute<ShowDetail>()`. Les écrans exposent des lambdas
  (`onShowClick`, `onBack`) et ne reçoivent jamais le `NavController`. Un double appui ne peut pas ouvrir deux
  fiches ni dépiler la liste.
- **Chargement unique** : chaque ViewModel charge ses données dans `init`, jamais pendant une recomposition.

---

## Bonus réalisés

| Bonus | Réalisation | Où |
|---|---|---|
| Recherche « en direct » avec délai | La recherche part 500 ms après la dernière frappe (`debounce`) ; valider au clavier ne relance pas la même requête. | `ShowListViewModel` (`init`, `showListFor`) |
| Tirer pour rafraîchir | `PullToRefreshBox` : recharge la page 1 en gardant la liste ; en cas d'échec, Snackbar et liste conservée. | `ShowListScreen`, `ShowListViewModel.refresh()` |
| Tablette / paysage | Au-delà de 840 dp de large : liste à gauche, fiche à droite (série sélectionnée mise en évidence). La rotation passe d'un mode à l'autre en gardant la série ouverte et la position de la grille. Sur un écran bas (téléphone en paysage, moins de 480 dp de haut) : grille resserrée et en-tête de fiche horizontal (affiche à gauche, titre à droite), pour que les informations restent visibles sans défiler. | `AppNavHost` (`ShowListDestination`, `DetailPane`), `ShowDetailSections` (`DetailHeader`) |
| Animations | Transitions glissées entre les écrans, `AnimatedContent` entre chargement / erreur / contenu, `animateItem()` sur les cartes, `AnimatedVisibility` (icône d'effacement, bouton de retour en haut), description qui se déplie (`animateContentSize`), fondu entre deux fiches en mode deux volets. | `AppNavHost`, `ShowListScreen`, `SearchField`, `ShowDetailSections` |
| Injection de dépendances avec Hilt | `@HiltAndroidApp`, `@AndroidEntryPoint`, `@HiltViewModel`, `ShowRepository @Inject`, module `NetworkModule`. | `di`, `SeriesTrackApp`, ViewModels |

---

## Règles de code et qualité

| Règle du sujet | Respect |
|---|---|
| Écrans sans `NavController` | `ShowListScreen(onShowClick)`, `ShowDetailScreen(onBack)` |
| Aucun appel réseau dans un composable | appels dans les ViewModels (`viewModelScope`), via le Repository |
| `modifier: Modifier = Modifier` | sur chaque composable réutilisable |
| Chaînes dans `strings.xml` | tous les textes visibles, avec pluriels (`plurals`) |
| `key` stable | `key = { it.id }` sur la grille ; clés uniques pour saisons, épisodes, genres, images |
| Au moins trois `@Preview` | carte de série, états d'erreur, fiche détaillée, et d'autres (liste, chargement, aucun résultat, recherche, prochain épisode, saisons, volets en paysage), en clair et en sombre |
| Aucune persistance | ni base de données, ni DataStore, ni SharedPreferences |

**Tests unitaires** (`app/src/test`, lancés avec `gradlew testDebugUnitTest`) :

- `JsonParsingTest` : lecture des vraies réponses de l'étape 0 (note en texte ou en nombre, `tvShow: []`,
  recherche vide, prochain épisode, champs absents) ;
- `ShowListViewModelTest` : première page, pagination sans doublon, arrêt à la dernière page, aucun appel en
  double, recherche depuis la page 1, effacement, recherche en direct (debounce), erreurs et « Réessayer »,
  rafraîchissement ;
- `ShowDetailViewModelTest` : permalink lu dans la route, série introuvable, réessayer, épisodes par saison ;
- `FormattersTest` : formats de dates, conversion GMT → heure locale, note, pays, images, YouTube, statuts.

**Tests instrumentés** (`app/src/androidTest`, sur émulateur avec `gradlew connectedDebugAndroidTest`) : lecture du
permalink par `toRoute()` et tests d'interface Compose (carte de série, bouton « Réessayer »).

Résultat au 18/12/2026 : 34 tests unitaires et 3 tests instrumentés, tous réussis.

---

## Lancer le projet

- **Android Studio** 2026.2 ou plus récent (JDK embarqué), **SDK Android 37** (Android 17), `minSdk 24`.
- Ouvrir le dossier du projet dans Android Studio, attendre la synchronisation Gradle, puis lancer l'application
  sur un émulateur ou un téléphone (API 24 minimum, connexion Internet nécessaire).
- En ligne de commande (avec `JAVA_HOME` pointant vers le JDK d'Android Studio) :

```bash
./gradlew assembleDebug        # APK : app/build/outputs/apk/debug/app-debug.apk
./gradlew testDebugUnitTest    # tests unitaires
```

| Élément | Version |
|---|---|
| Android Gradle Plugin / Gradle | 9.5.3 / 9.9.4 |
| Kotlin | 2.4.21 |
| Compose BOM / Material 3 | 2026.12.00 / 1.5.0 |
| Retrofit + Gson / OkHttp logging | 3.0.0 / 4.12.0 |
| Coil | 2.7.0 |
| Navigation Compose | 2.10.2 |
| Lifecycle (ViewModel, runtime Compose) | 2.11.1 |
| kotlinx.serialization | 1.13.0 |
| Hilt | 2.61 |

---

## Répartition du travail

| Membre | Parties réalisées |
|---|---|
| **CHAHDI** Ilan | Choix de l'interface (thème « cinéma » noir et rouge, mise en page) ; relecture du code, du README et de la vidéo de démonstration, et propositions de corrections (affichage en paysage). |
| **EL IDRISSI** Ziad | Idées et conception (fonctionnalités, écrans, organisation de l'application) ; tests de l'application et signalement des problèmes. |

---

## Crédits

- Données et images : [API EpisoDate](https://www.episodate.com/api) (gratuite, sans clé).
- Icônes : Material Icons (Apache 2.0).
- Bibliothèques : Jetpack Compose, Material 3, Navigation Compose, Lifecycle, Hilt, Retrofit, OkHttp, Gson, Coil,
  kotlinx.serialization.
