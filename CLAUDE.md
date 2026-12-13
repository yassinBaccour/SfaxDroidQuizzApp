# CLAUDE.md

Application Android de quiz islamique « اختبر معرفتك في الإسلام » (`com.islammicapp.islamicquizz`), v2 réécrite en Kotlin + Jetpack Compose sur la branche `feature/v2-compose`.

**Lire `CARTOGRAPHIE.md` d'abord** : règles du jeu, modes, progression, structure du code et format des questions y sont décrits. Ce fichier-ci ne contient que ce qui sert à travailler dessus.

## Compiler, tester, lancer

Le JDK est celui d'Android Studio ; il faut le désigner avant Gradle (selon l'installation, le dossier est `Android Studio\jbr` ou `Android Studio1\jbr` : vérifier qu'il existe).

```powershell
$env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"
.\gradlew.bat assembleDebug testDebugUnitTest
.\gradlew.bat :app:testDebugUnitTest --tests "com.islammicapp.islamicquizz.QuizTimerTest"   # une classe de test
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb shell am start -n com.islammicapp.islamicquizz/.MainActivity
```

- Tests unitaires JVM uniquement (`app/src/test`), pas de tests instrumentés. `QuizDataTest` valide aussi la banque de questions : à lancer après toute modification de `assets/questions/*.json`. **Piège** : ces fichiers ne sont pas des entrées déclarées de la tâche Gradle, donc `testDebugUnitTest` peut répondre « UP-TO-DATE » sans rien relire : ajouter `--rerun` (et `--no-build-cache`). Gradle peut aussi échouer sur `FileAlreadyExistsException … problems-report.html` : ajouter `--no-problems-report`.
- Git refuse le dépôt (« dubious ownership », propriétaire Windows différent). Utiliser `git -c safe.directory=C:/Android/Islamdevapp-islamicquizz <commande>` au lieu de modifier la configuration globale.

## Architecture en bref

- `Graph` (dans `IslamicQuizzApplication.kt`) tient les singletons (`repository`, `store`, `picker`, `sfx`). Pas de Hilt ni de Koin : ne pas en introduire.
- Navigation maison : `sealed interface Screen` + pile dans `ui/AppRoot.kt` (`push` / `pop`, `BackHandler`). Pas de Navigation Compose.
- Un seul moteur de partie, `QuizViewModel`, pour les cinq modes. La fin de partie passe par `PlayerStore.commit()` qui calcule XP, étoiles, série et succès et renvoie un `Rewards`.
- Le temps de réponse est calculé question par question dans `domain/QuizTimer.kt` (longueur du texte arabe, difficulté, étape, rythme `Pace` choisi par le joueur). Les défis sans fin ignorent `Pace` pour que les records restent comparables.
- Persistance : SharedPreferences `player_v2`, clé `state`, JSON de `PlayerState`. Tout nouveau champ doit avoir une valeur par défaut et se lire sans erreur depuis un état sauvegardé plus ancien (voir le test `playerStateSurvivesSerialization`).
- 100 % hors-ligne, aucune permission : ne pas ajouter de dépendance réseau, de pub ni d'analytics sans demande explicite.

## Conventions

- Commentaires et KDoc en **français** ; identifiants en anglais.
- Textes de l'interface en **arabe, écrits directement dans le Kotlin** (pas dans `strings.xml`, qui ne contient que `app_name`). L'interface est en RTL forcé ; les nombres affichés passent par `Int.ar()` (chiffres arabes-indiens).
- Polices : Tajawal pour l'interface, Amiri pour les énoncés.
- Les fichiers sont en UTF-8. Sous PowerShell, `Get-Content` affiche l'arabe en caractères illisibles : lire les fichiers avec l'outil Read plutôt qu'avec le shell.
- Garder `CARTOGRAPHIE.md` à jour quand on change une règle de jeu, un mode, un seuil ou la structure du code.
- **Toujours mettre à jour ce fichier (`CLAUDE.md`) après une mise à niveau** (versions d'AGP, Kotlin, Gradle, SDK, dépendances, JDK) **ou après une recherche** qui a appris quelque chose d'utile pour la suite (piège, commande, comportement inattendu, information devenue fausse). Corriger ou retirer ce qui n'est plus vrai plutôt que l'empiler.

## Contenu religieux

- Questions : `app/src/main/assets/questions/<thème>.json` (format dans `CARTOGRAPHIE.md` §4). Un nouveau thème demande aussi une entrée dans `Categories.all`.
- Ne proposer que des faits consensuels ; éviter les sujets controversés entre écoles. Signaler à l'utilisateur toute question ou explication (`e`) dont l'exactitude est incertaine plutôt que l'inventer : le contenu doit être relu par une personne compétente avant publication.

## À savoir

- `tools/robot/` (robot de test Python via adb) vise l'interface **v1** Java/XML supprimée : il ne fonctionne plus avec la v2. Ne pas s'y fier ni le lancer sans l'avoir adapté. Il exécute `pm clear` sur l'appareil.
- La v1 se trouve dans l'historique git avant le commit `5567758` (« v2: reecriture Kotlin/Compose… »).
- Release : `minifyEnabled` + `shrinkResources` activés, règles dans `app/proguard-rules.pro`.
