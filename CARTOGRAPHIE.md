# Cartographie de l'application — Islamic Quizz

> Document de référence pour préparer l'ajout de nouvelles questions / nouveaux jeux.
> Rédigé à partir de la lecture du code (état du commit `dc0bd9d`). Les chemins sont relatifs à `app/src/main/`.

---

## 1. Vue d'ensemble

| Élément | Valeur |
|---|---|
| Nom | « اختبار معرفتك في الإسلام » (`app_name`) |
| Package / applicationId | `com.islammicapp.islamicquizz` |
| Langue de l'UI et des questions | Arabe (RTL, `supportsRtl=true`) |
| Type | Quiz de culture islamique, 100 % hors-ligne |
| Orientation | Portrait (sauf `StarOrOverActivity`) |
| Stack | Java, AndroidX (appcompat, cardview, fragment), Gradle 9.9.1 / AGP 9.5.3 |
| SDK | `minSdk 24`, `targetSdk 34`, `compileSdk 36` |
| Dépendances externes | `libs/crouton-1.8.3.jar` (toasts), aucune autre |
| Réseau | Aucun appel réseau (permissions INTERNET/NETWORK déclarées mais inutilisées) |

**4 modes de jeu** accessibles depuis l'accueil :

| Bouton (accueil) | Mode | Source des questions | Format |
|---|---|---|---|
| أسئلة متنوعة | **Normal** (questions variées, 15 niveaux) | `assets/database.db` (SQLite) | 4 choix |
| تحدي الزمن | **Défi du temps** (Vs Time) | `assets/database.db` (SQLite, **toutes** les lignes) | 4 choix |
| أسئلة في القرآن | **Quran** (8 niveaux) | `assets/quizzz.json` | 4 choix |
| صحيح أم خطأ | **Vrai / Faux** | `assets/truefalse.json` | vrai/faux |

Boutons secondaires : Classement (مرتبتك عالميا), Succès (الإنجازات), Réglages (engrenage), Noter l'app (étoile → Play Store), Partage Facebook (non branché), « Learning » (non implémenté).

---

## 2. Arborescence du code

```
java/com/islammicapp/islamicquizz/
├── IslamicQuizzApplication.java   Application : stocke largeur/hauteur écran, crée ViewModel.Current, liste des activités
├── Listener.java                  Interface Fragment → HomeActivity (scores, succès, retours à l'accueil)
├── ProgressWheel.java             Vue personnalisée : roue de progression circulaire (attrs.xml)
├── base/
│   ├── BaseGameActivity.java      FragmentActivity : charge `settings` + `gameData`
│   ├── SimpleActivity.java        Activity : setContentView(getLayout()) + initEventAndData()
│   └── SimpleFragment.java        Fragment : inflate(getLayoutId()) + initEventAndData()
├── beans/
│   ├── QuestionReponse.java       Question « JSON » (Quran + Vrai/Faux) : question, rep1..4, reponseCorrecte, level
│   ├── PlayQuizQuestion.java      Question « SQLite » (Normal + Vs Time) : question, options[4], trueAns
│   ├── QuestionsDAO.java          Accès SQLite (table `questions`)
│   ├── PlayQuizLevel.java         Tirage aléatoire de N questions d'un niveau (mode Normal)
│   ├── QuestionHandler.java       Façade vers QuestionsDAO.getAllGameQuestion() (mode Vs Time)
│   ├── GameData.java              Progression du mode Normal (niveau, score total, compteurs) ↔ SharedPreferences
│   ├── GameType / WithTimer       Enums
│   ├── ViewModel.java             Singleton statique `ViewModel.Current` (device + fileUtils)
│   └── Compagne / GameLevel       ⚠ Code mort (mode « campagne » jamais terminé, voir §10)
├── ui/
│   ├── activity/
│   │   ├── HomeActivity.java          Écran d'accueil + conteneur des fragments (Normal, Vrai/Faux, Réglages, fin de partie)
│   │   ├── StarOrOverActivity.java    Écran intermédiaire : « démarrer » / « perdu » / « gagné » / « quitté » + choix du niveau
│   │   ├── VsTimeQuizActivity.java    Jeu « défi du temps »
│   │   └── VsTimeQuranActivity.java   Jeu « Quran »
│   ├── fragments/
│   │   ├── VsNormalGameFragment.java            Jeu « Normal »
│   │   ├── VsIsTrueOrFalseFragment.java         Jeu « Vrai/Faux »
│   │   ├── NormalGameFinishedDialogFragment     Écran de résultat du mode Normal
│   │   ├── TrueFalseGameFinishedDialogFragment  Écran de résultat Vrai/Faux
│   │   ├── SettingFragment.java                 Interrupteurs son / vibration
│   │   └── CompagneFragment.java                ⚠ Non utilisé
│   └── adapters/
│       ├── AdapterListeQuestionOffline   Liste de questions 4 choix (mode Quran) — layout `colonne_quizz`
│       └── AdapterTrueFalseGame          Liste de questions V/F — layout `colonne_true_false`
└── utils/
    ├── Constants.java    Clés SharedPreferences, constantes d'intents
    ├── FileUtils.java    Copie de la DB, parsing JSON, sons/vibrations
    └── MyDevice.java     Intents de navigation (Rate, ouvrir Quran/Time), toasts Crouton

assets/   database.db · quizzz.json · truefalse.json · questiondif.json (non utilisé)
res/      layout/ (16 écrans) · drawable-*/ (images niveaux/succès/boutons) · raw/ (2 sons .wav) · values/ (strings, ids, colors, dimens, styles)
```

---

## 3. Démarrage et navigation

```
IslamicQuizzApplication.onCreate()
   └─ crée ViewModel.Current (MyDevice + FileUtils)

HomeActivity.onCreate()
   ├─ setContentView(activity_menu_home)
   ├─ instancie les fragments (Normal, VraiFaux, Réglages, fins de partie)
   └─ FileUtils.checkDB()  →  recopie assets/database.db vers /data/data/<pkg>/databases/database.db
                              (⚠ à CHAQUE lancement, l'ancienne copie est écrasée)
```

Navigation :

```
HomeActivity (accueil)
 ├─ أسئلة متنوعة ──► VsNormalGameFragment ──► NormalGameFinishedDialogFragment ──► retour accueil
 ├─ صحيح أم خطأ  ──► VsIsTrueOrFalseFragment ──► TrueFalseGameFinishedDialogFragment ──► retour accueil
 ├─ Réglages     ──► SettingFragment
 ├─ تحدي الزمن   ──► StarOrOverActivity(isFrom="time", isOver="new") ──► VsTimeQuizActivity ──► StarOrOverActivity(win/over/quit) …
 └─ أسئلة في القرآن ► StarOrOverActivity(isFrom="quran", isOver="new") ──► VsTimeQuranActivity ──► StarOrOverActivity(win/over/quit) …
```

Les fragments dialoguent avec `HomeActivity` via l'interface `Listener`. Les modes Time et Quran sont des **activités** séparées ; ils se retransmettent l'état via des *extras* d'Intent (`isFrom`, `isOver`, `PlayWithLevel`) et via SharedPreferences. `Constants.isFromActivity` (variable statique) sert à `HomeActivity.onResume()` à savoir quel mode vient de se terminer.

---

## 4. Règles de chaque mode de jeu

### 4.1 Mode Normal — `VsNormalGameFragment`
- **Données** : table SQLite `questions`, filtrée sur `quiz_level = niveau courant`.
- **Tirage** : `ORDER BY RANDOM() LIMIT 10`, puis mélange ; **l'ordre des 4 réponses est aussi mélangé** à l'affichage.
- **Partie** : 10 questions. Bonne réponse **+10**, mauvaise **−3** (score plancher à 0).
- **Réussite d'un niveau** : **≥ 7 bonnes réponses sur 10** → niveau suivant (`levelCompleted++`).
- **Fin du jeu** : quand `niveau ≥ 16` → message « لقد ربحت لعبة الأسئلة المتنوعة » (`gamefinished`). La base contient **15 niveaux**.
- **Persistance** : `GameData` (niveau, score total, nb parties, nb questions, nb bonnes réponses).
- **Écran de fin** : `NormalGameFinishedDialogFragment` (score total, score du niveau, niveau réussi ou non).

### 4.2 Mode « Défi du temps » — `VsTimeQuizActivity`
- **Données** : **toutes** les lignes de la table `questions` (`select * FROM questions`, sans `ORDER BY` ni filtre de niveau) ⇒ ordre = ordre des lignes en base. **Pas de mélange des questions** (les 4 options gardent leur ordre).
- **Point de départ selon le niveau** : niveau 1 → index 0, niv. 2 → 50, 3 → 100, 4 → 150, 5 → 200, 6 → 250. Les questions sont ensuite lues **séquentiellement**.
- **Chrono** : 240 s (`MyCount(240000)`), expiration = défaite.
- **Vies** : 10 erreurs autorisées. À 25 bonnes réponses : +5 vies.
- **Victoire d'un niveau** : **30 bonnes réponses** → niveau suivant sauvegardé (`NiveauVsTime`), `CorrectVsTimeGenerale` cumulé.
- **Jokers** (1 usage chacun par partie) : 50/50 (retire 2 mauvaises), « moins un » (retire 1 mauvaise), +3 vies, +1 vie (joker temps).
- **Toasts de succès** (Crouton) à certains seuils (20 bonnes réponses aux niveaux 1-4, 10 et 20 au niveau 5, 20 au niveau 6).
- Après victoire/défaite/abandon → `StarOrOverActivity`.

### 4.3 Mode Quran — `VsTimeQuranActivity`
- **Données** : `assets/quizzz.json`, filtré sur `Level == niveau` ; les questions du niveau sont toutes affichées dans une `ListView` (ordre du fichier, **ni tirage ni mélange**).
- **Chrono** : 120 s. **Vies** : 5 erreurs (7 si la préférence `isScoreSeven == 1`, jamais positionnée à 1 dans le code actuel).
- **Victoire d'un niveau** : **15 bonnes réponses** → `NiveauQuizzQuaran++`. Une question répondue (juste ou fausse) disparaît de la liste.
- **Niveaux** : 1 à 7 + niveau 8 (« gagné », icône `winlevel`) ; la victoire du niveau 7 passe `NiveauQuizzQuaran` à 8 et `IsWinQuran = 1`.
- **Succès locaux** : « meilleure session » (10 bonnes d'affilée aux niveaux 1, 2, 3, 6, 7), icônes par cumul de bonnes réponses (>5, >10, >20, >40, >50, >60, >80, >100, >120, >130), toast d'invitation Facebook à la 2ᵉ erreur du niveau 2.
- **Choix du niveau** depuis `StarOrOverActivity` : un niveau n'est cliquable que si `Level > n-1` (sinon toast « المستوى مغلق حاليا »).

### 4.4 Mode Vrai / Faux — `VsIsTrueOrFalseFragment`
- **Données** : `assets/truefalse.json` (149 questions), dans l'ordre du fichier, **toutes** chargées dans une `ListView` (la question répondue disparaît).
- **Chrono** : 120 s. **Vies** : 10 erreurs. **Victoire** : **100 bonnes réponses** (`nbCorrectQuestionToWinTrueFalse`).
- **Succès** à 5, 10, 20, 25, 30, 50, 80, 90 bonnes réponses.
- Fin → `TrueFalseGameFinishedDialogFragment` (nb de bonnes réponses).

### 4.5 `StarOrOverActivity` (écran intermédiaire)
Reçoit `isFrom` (`time` | `quran`) et `isOver` (`new` | `over` | `win` | `quit`). Affiche : titre du mode, statistiques de la dernière partie (bonnes / fausses / niveau), la grille des niveaux (verrouillés/déverrouillés selon la progression), et le bouton « rejouer ». Le mode Time propose **6** icônes de niveau, le mode Quran **7 + niveau final**.

### 4.6 Réglages — `SettingFragment`
Deux interrupteurs : effet sonore (`sound_effect`) et vibration (`vibration`). Sons : `res/raw/right_ans.wav` et `res/raw/wronge_ans.wav`.

---

## 5. Données

### 5.1 `assets/database.db` (SQLite) — modes Normal et Défi du temps
```sql
CREATE TABLE questions (
  question_id INTEGER PRIMARY KEY,
  question    TEXT,
  option_a    TEXT, option_b TEXT, option_c TEXT, option_d TEXT,
  right_ans   TEXT,      -- 'A' | 'B' | 'C' | 'D'
  quiz_level  NUMERIC    -- niveau du mode Normal
);
CREATE TABLE config_table (key INTEGER PRIMARY KEY, value TEXT);   -- non utilisée
CREATE TABLE level_info  (level_id INTEGER PRIMARY KEY, level_name TEXT);  -- non utilisée
```
État actuel : **299 questions**, 15 niveaux (≈ 20 questions par niveau : niv. 1 = 20, 2 = 19, 3 = 21, 4 = 20, 5 = 20, 6 = 20, 7 = 21, 8→14 = 20, 15 = 18). Répartition de `right_ans` : A 93 · B 73 · C 69 · D 64.

### 5.2 `assets/quizzz.json` — mode Quran
```json
{ "questions": [
  { "Level": 1, "Question": "…?", "RepCorrect": "جبل ثور",
    "rep1": "…", "rep2": "…", "rep3": "…", "rep4": "جبل ثور",
    "objectId": "…", "createdAt": "…", "updatedAt": "…" } ] }
```
- Clés **lues** : `Level`, `Question`, `RepCorrect`, `rep1`..`rep4` (les autres — `objectId`, dates — sont ignorées, héritage de Parse).
- La bonne réponse est identifiée par **égalité de texte** (sans casse, après `trim()` et suppression des `\n`) entre `RepCorrect` et l'une des `repN`.
- État actuel : **178 entrées** (niv. 1 = 22, 2 = 25, 3 = 20, 4 = 23, 5 = 23, 6 = 22, 7 = 22, 8 = 20, + 1 entrée sans `Level`, voir §10).

### 5.3 `assets/truefalse.json` — mode Vrai/Faux
```json
{ "questions": [ { "question": "ابو لهب هو عم الرسول \n", "reponse": "true", "objectId": "…", … } ] }
```
- Clés lues : `question`, `reponse` (`"true"` ou `"false"`, en minuscules). **149 entrées** : 84 vraies, 65 fausses.

### 5.4 `assets/questiondif.json`
63 questions à 4 choix (clés `question`, `rep1..4`, `repcorrect`). **Non référencé par le code** : fichier orphelin (peut servir de réserve de questions à importer).

### 5.5 Parsing — `FileUtils.ParseJasonFile(fichier, GameType, WithTimer)`
Selon le `GameType`, lit soit le format 4 choix (`Question`/`RepCorrect`/`Level`/`rep1..4`), soit le format V/F (`question`/`reponse`). Lit le fichier d'assets en UTF-8.

---

## 6. Persistance (SharedPreferences `"preferences"`)

| Clé | Écrite par | Sens |
|---|---|---|
| `sound_effect`, `vibration` | Réglages | Options |
| `level_completed` | Normal (GameData) | Niveau courant du mode Normal (défaut 1) |
| `total_score` | Normal | Score cumulé |
| `last_level_score`, `is_last_level_completed` | Normal | Dernier score / dernier niveau réussi ? |
| `how_many_time_play_quiz`, `count_question_completed`, `count_right_answare_questions` | Normal | Compteurs pour les succès |
| `is_very_curious_unlocked` | Accueil | Drapeau succès |
| `NiveauVsTime` | Time | Niveau atteint (défaut 1) |
| `CorrectVsTimeGenerale` | Time | Total cumulé de bonnes réponses |
| `NBcorrectQ`, `NBFalseQ` | Time | Dernière partie (affichée par StarOrOver) |
| `NiveauQuizzQuaran` | Quran | Niveau atteint (défaut 1) |
| `NbCorrectQAllGQuran` | Quran | Total cumulé de bonnes réponses |
| `CorrectQQuarant`, `FalseQQuran` | Quran | Dernière partie |
| `BestSession`, `BestCorrectAllGame`, `QuaranL2`..`QuaranL7`, `IsWinQuran` | Quran | Succès locaux |
| `trueVSfalseCorrect` | Vrai/Faux | Score de la dernière partie |

Les noms exacts sont centralisés (en partie) dans `utils/Constants.java` ; d'autres sont en dur dans les activités.

Le fichier SQLite est recopié dans `/data/data/<package>/databases/database.db` à chaque démarrage ; il n'est jamais modifié par l'application (lecture seule).

---

## 7. Succès, classements, services en ligne

- Les identifiants `achievement_*` et `leaderboard_*` existent encore dans `res/values/ids.xml` (≈ 50 succès, 6 classements), ainsi que les chaînes de succès.
- **Google Play Games v1 (GoogleApiClient/GameHelper) a été retiré** lors de la mise à jour : `HomeActivity.unlockAchievement()` et `submitScore()` sont des **méthodes vides**, et les boutons Classement/Succès n'ont plus d'effet.
- Seuls fonctionnent localement : les toasts de succès Crouton des modes Time et Quran et les icônes de progression.
- HockeyApp (crash reports) a été supprimé.
- Pour réactiver : intégrer **Play Games Services v2** (`play-services-games-v2`) en branchant les deux méthodes ci-dessus.

---

## 8. Ressources graphiques & textes

- **Layouts** : `activity_menu_home`, `activity_star_or_over`, `activity_vs_time`, `activity_quran`, `fragment_normal_game`, `fragment_is_true_or_false`, `fragment_finished_dialog`, `fragment_finished_true_false`, `fragment_setting`, `colonne_quizz`, `colonne_true_false` (lignes de listes), `toast_achivement|info|joker|need_login` (toasts Crouton), `fragment_compagne` (inutilisé).
- **Images** : niveaux (`level`, `level2`..`level7`, `winlevel`, `levellock`), succès (`achivment_*`, `time_*`), boutons (`button_blue|green|red|true|false…`).
- **Textes** : tous dans `res/values/strings.xml` (arabe, 67 chaînes) — il n'y a **pas** de traduction (`values-ar`, `values-fr`…).
- **Dimensions / couleurs** : `dimens.xml`, `colors.xml`.

---

## 9. Comment ajouter du contenu

### 9.1 Ajouter des questions
| Mode | Où | À respecter |
|---|---|---|
| **Quran** | `assets/quizzz.json` | Entrée complète avec `Level` (1-8), `Question`, `RepCorrect` **identique au caractère près** à l'une des `rep1..4`. Prévoir **≥ 15 questions par niveau** (idéalement 20+) sinon le niveau est impossible à gagner. |
| **Vrai/Faux** | `assets/truefalse.json` | `question` + `reponse` = `"true"` / `"false"` (minuscules). Il faut **≥ 100 entrées** pour pouvoir gagner (149 actuellement). |
| **Normal** | `assets/database.db` | `INSERT INTO questions(question, option_a…option_d, right_ans, quiz_level)`. **≥ 10 questions (avec 4 options non nulles) par niveau**. `right_ans` ∈ A/B/C/D. |
| **Défi du temps** | `assets/database.db` | ⚠ Utilise **toutes** les lignes dans l'ordre de la table : toute question ajoutée à la base apparaît aussi dans ce mode, à la fin ; réordonner/supprimer des lignes décale la difficulté des niveaux (index 0/50/100/150/200/250). |

Pour modifier la base : ouvrir `database.db` avec *DB Browser for SQLite* ou un script Python (`sqlite3`). Un changement n'est pris en compte qu'après réinstallation/relance (la DB est recopiée à chaque démarrage, donc **aucune migration** n'est nécessaire).

### 9.2 Ajouter des niveaux
- **Normal** : ajouter des lignes avec `quiz_level = 16`, **et** modifier le test `level.getLevelNo() < 16` dans `VsNormalGameFragment.InitWidget()` + le dénominateur `"/16"` dans `HomeActivity.SetProgressWheel()`.
- **Quran** : ajouter `Level = 9`… et étendre `StarOrOverActivity` (images de niveaux, listeners), `VsTimeQuranActivity.SaveLevelQuranToShared()` / `SetLevelBackground()`, ainsi que le dénominateur `"/8"` et le facteur `*45` de `SetProgressWheel()`.
- **Défi du temps** : ajouter les `case` dans `SetCurrentQuestionFromLevel()` (+50 par niveau), les icônes de niveau dans `StarOrOverActivity`, et vérifier que la base contient assez de lignes (le niveau 6 lit jusqu'à l'index ~295 ; au-delà → crash). Le dénominateur affiché sur l'accueil est `"/14"` alors que seuls 6 niveaux existent.

### 9.3 Ajouter un nouveau mode de jeu (marche à suivre)
1. Source de données : nouveau JSON dans `assets/` (+ branche dans `ParseJasonFile` si le format diffère) ou nouvelle table SQLite.
2. Nouveau `SimpleFragment` (ou `SimpleActivity` si l'on veut un écran à part) + layout.
3. Bouton dans `activity_menu_home.xml`, `findViewById` + `setOnClickListener` dans `HomeActivity.InitWidget()`, case dans `onClick()`.
4. Persistance : nouvelles clés dans `Constants` + `GameData` ou SharedPreferences.
5. Retour à l'accueil via `Listener` (ajouter une méthode si nécessaire), écran de résultat, éventuel succès/classement.
6. Chaînes dans `strings.xml`.

---

## 10. Particularités et pièges connus (à connaître avant d'ajouter des données)

1. **Parsing JSON fragile** : la boucle de `ParseJasonFile` est dans un seul `try/catch`. **Une entrée mal formée (clé manquante) interrompt la lecture de toutes les suivantes.** C'est déjà le cas : la dernière entrée de `quizzz.json` (« من آخر من مات من زوجات النبي ») n'a pas de `Level` et n'est donc jamais chargée.
2. **Mode Time = index séquentiels** (voir 4.2) : fragile si la base change ; aucun test de bornes (`IndexOutOfBounds` possible).
3. **Mode Normal** : `subList(0, 10)` → plantage si un niveau a moins de 10 questions valides.
4. **Mode Time** : un « rejouer » sans extra relance au niveau 1 (`niveau = 1` quand aucun `PlayWithLevel`), contrairement au mode Quran qui reprend le niveau sauvegardé.
5. **Comparaison des réponses par texte** (pas par index) : deux options identiques ou une faute de frappe entre `RepCorrect` et `repN` rend la question impossible.
6. **Dénominateurs codés en dur** sur l'accueil : Time `/14`, Normal `/16`, Quran `/8` (non liés aux données réelles).
7. **Code mort** : `Compagne`, `GameLevel`, `CompagneFragment`, `QuestionHandler(…, levelNo)`, `Constants.parseTableQuizzz`, `questiondif.json`, `config_table`, `level_info`. `Compagne` contient une boucle infinie si instanciée.
8. **Boutons inactifs** : « Learning » (`OpenStadyActivity()` vide), partage Facebook (non branché), Classement/Succès (Play Games supprimé).
9. **Accès à la base par chemin en dur** (`/data/data/<pkg>/databases/…`) : fonctionne pour l'utilisateur principal ; à remplacer par `context.getDatabasePath()` si l'on migre vers Room/SQLiteOpenHelper.
10. **Écran** : `targetSdk 34` (pas d'edge-to-edge forcé) ; passer à 35+ demandera de gérer les *insets*. Crouton (bibliothèque abandonnée) affiche les toasts.
11. **Code dupliqué** : les 4 boutons de réponse sont traités par 4 blocs identiques dans les modes Normal/Time ; sons/vibrations recopiés dans 4 classes (`FileUtils`, Quran, Normal, VraiFaux) — candidats à un refactor avant d'ajouter des modes.

---

## 11. Robot de test automatique

Un robot (`tools/robot/`, voir son `README.md`) rejoue cette cartographie contre l'application réelle :
contrôle de cohérence code ↔ cartographie ↔ données (`--static-only`, à lancer après chaque ajout de questions)
et scénarios de jeu complets sur appareil (victoire/défaite/abandon de chaque mode, jokers, déverrouillage de niveaux, monkey).

```bash
python tools/robot/run_robot.py --static-only   # données seulement
python tools/robot/run_robot.py                  # + scénarios sur l'appareil connecté
```

---

## 12. Compiler et lancer

```bash
# JDK : celui d'Android Studio (le JDK 27 par défaut n'est pas supporté par Gradle)
export JAVA_HOME="C:/Program Files/Android/Android Studio/jbr"
./gradlew assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb shell am start -n com.islammicapp.islamicquizz/.ui.activity.HomeActivity
```
`local.properties` (ignoré par git) doit contenir `sdk.dir=…`.
