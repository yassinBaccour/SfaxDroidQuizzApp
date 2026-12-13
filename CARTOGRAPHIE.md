# Islamic Quizz v2 — cartographie

> Réécriture complète (branche `feature/v2-compose`). La v1 (Java/XML, SQLite) reste dans l'historique git avant le commit « v2 ».
> Chemins relatifs à `app/src/main/`.

## 1. Vue d'ensemble

| Élément | Valeur |
|---|---|
| Nom | « اختبر معرفتك في الإسلام » — package `com.islammicapp.islamicquizz` |
| Stack | Kotlin 2.5, Jetpack Compose (BOM 2026.12, Material 3), AGP 9.5, `minSdk 24`, `targetSdk 36`, `compileSdk 37.1` |
| Langue | Arabe uniquement, sens RTL forcé dans le thème ; chiffres arabes-indiens (`Int.ar()`) |
| Hors-ligne | 100 % ; aucune permission, aucune dépendance réseau |
| Polices | Tajawal (interface) et Amiri (questions) dans `res/font`, licence OFL |
| Contenu | 12 thèmes, ~2 000 questions à 4 choix (de 150 à 190 par thème, toutes expliquées, classées de la plus facile à la plus difficile) + ~450 affirmations vrai/faux (`assets/questions/*.json`, un objet JSON par ligne) |

## 2. Le jeu

**Modes**
- **Parcours par thème** : 12 thèmes × 10 étapes (`Categories.STAGES`) × 10 questions. 1 étoile à 6/10, 2 à 8/10, 3 à 10/10. Une étoile ouvre l'étape suivante. La difficulté monte d'étape en étape (poids par difficulté dans `QuizPicker.weightsFor`, table lue en proportion du nombre d'étapes) et les questions jamais vues sont favorisées ×4 : rejouer une étape propose de nouvelles questions. La carte des étapes défile d'elle-même jusqu'à l'étape à jouer.
- **Défi quotidien** : 10 questions identiques pour tous les joueurs d'un jour donné (graine = n° du jour), une fois par jour, bonus d'XP et de pièces.
- **Défi du temps** : sans fin, 3 vies, difficulté croissante et chrono de plus en plus serré, prime de rapidité (jusqu'à +5 points), record sauvegardé.
- **Vrai / faux** : mêmes règles que le défi du temps, sur la banque vrai/faux.
- **Révision des erreurs** : rejoue les questions ratées ; une bonne réponse les retire de la liste.

**Chronomètre** (`domain/QuizTimer.kt`)
Dans tous les modes, chaque question a son propre compte à rebours. Laisser le temps s'écouler compte comme une mauvaise réponse et coûte une vie dans les défis sans fin. Le chrono se met en pause quand l'application passe en arrière-plan ou qu'une fenêtre de confirmation est ouverte.
- **Temps de base** = temps de lecture + temps de réflexion. La lecture compte 85 ms par lettre de l'énoncé et 60 ms par lettre des réponses ; seuls les lettres et les chiffres comptent (ni espaces, ni ponctuation, ni signes de vocalisation). La réflexion vaut 5 / 6 / 7,5 s selon la difficulté 1 / 2 / 3, et 3 / 3,8 / 4,6 s pour le vrai/faux.
- **Facteur du mode** :

  | Mode | Facteur |
  |---|---|
  | Parcours | de ×1,10 à la première étape à ×0,90 à la dernière |
  | Défi quotidien | ×1 |
  | Révision | ×1,25 |
  | Défis sans fin | ×1 puis −1,25 % par bonne réponse, sans descendre sous ×0,6 |

- **Bornes** : 7 à 25 s pour une question à 4 choix et 4 à 14 s pour le vrai/faux. Dans les défis sans fin : 5 à 20 s et 3 à 10 s.
- **Rythme du joueur** (`Pace`, réglage dans Profil, stocké dans `PlayerState.pace`) : posé ×1,4, normal ×1, rapide ×0,8. Il ne s'applique pas aux défis sans fin, pour que les records restent comparables.
- Le résultat est arrondi à la seconde. La première question d'une partie reçoit 1,5 s de plus, et le joker « +10 s » ajoute 10 s à la question en cours.

**Progression qui dure et évolue**
- XP → niveau (coût `100 + 40·(niveau−1)`) → **rang** : 10 rangs figurés par les phases de la lune, du croissant (مبتدئ) à la pleine lune (بدر المعرفة), un rang tous les 5 niveaux (`Progression`).
- Les **thèmes se débloquent par niveau** (`Category.unlockLevel`).
- **Série quotidienne** 🔥 (jours consécutifs avec une partie), **cadeau du jour** (croît avec la série).
- **Pièces** → boutique de jokers : 50/50, passer la question, +10 s (`Lifeline`).
- **25 succès** (`Achievements`), +25 pièces chacun.
- **Événements liés au calendrier hégirien** (`Dates`) : ×2 XP pendant le ramadan ; **thème de la semaine** ×2 XP (rotation hebdomadaire) ; bandeaux de saison (ramadan, hajj, muharram).
- Reprise de l'ancienne version : le score de la v1 (SharedPreferences `preferences`) est converti en XP de départ, une seule fois.

## 3. Code

```
IslamicQuizzApplication.kt   Graph (singletons) + Sfx (sons, haptique)
MainActivity.kt              edge-to-edge, thème
data/   Models, Categories, QuestionRepository (assets → mémoire), PlayerState (JSON), PlayerStore (persistance + commit d'une partie)
domain/ Dates (hégire, saisons), Progression, Achievements, QuizPicker (tirage), QuizTimer + Pace (temps par question), Session (types)
ui/     AppRoot (navigation à pile maison), theme/ (palette nuit/jour), components/ (fond à motif, lune, boutons, dialogues, confettis)
ui/screens/  Splash, Main (barre d'onglets), Home, Themes, StageMap, Quiz + QuizViewModel, Result, Achievements, Profile
```

Un seul moteur (`QuizViewModel`) pilote les cinq modes ; `PlayerStore.commit()` calcule XP, étoiles, série, succès et renvoie un `Rewards` affiché par `ResultScreen`.

Persistance : SharedPreferences `player_v2`, clé `state` (JSON de `PlayerState`). L'identifiant d'une question est `<thème>:<hash du texte>` : reformuler une question la rend « nouvelle » pour le joueur, et `PlayerStore.forgetUnknownQuestions` (appelé au démarrage) oublie les identifiants qui n'existent plus dans la banque, pour que « راجع أخطاءك » n'annonce pas des erreurs introuvables.

## 4. Ajouter du contenu

**Questions** — éditer `assets/questions/<thème>.json` :
```json
{"q":"السؤال؟","o":["أ","ب","ج","د"],"a":2,"d":1,"e":"شرح قصير (اختياري)"}
```
`a` = index de la bonne réponse (0-3), `d` = difficulté 1-3. Les options sont mélangées à l'affichage. Une entrée invalide est ignorée. Vrai/faux : `{"q":"…","a":true,"d":2,"e":"…"}` dans `truefalse.json`.
`./gradlew :app:testDebugUnitTest` vérifie l'intégrité : 4 options distinctes, index valides, explication présente, pas de doublon ni dans un thème ni entre thèmes, ≥ 100 questions par thème (de quoi remplir les 10 étapes sans répétition), les trois difficultés représentées, vrai/faux équilibré (40–60 % de vrai). Une explication (`e`) est obligatoire. Les signes coraniques absents de la police de l'interface (ٱ, ۖ…) sont refusés. `QuizTimerTest` vérifie aussi, sur toute la banque, que chaque durée reste dans les bornes et que la moyenne des questions à 4 choix reste entre 9 et 15 s : beaucoup de questions très longues ou très courtes peuvent le faire échouer.

**Durées du chrono** — constantes en tête de `QuizTimer` ; `QuizTimerTest` en fixe les propriétés attendues.

**Thème** — ajouter un fichier JSON + une ligne dans `Categories.all` (emoji, couleurs, niveau de déblocage, `isNew`).
**Succès** — une ligne dans `Achievements.all`. **Rang / courbe d'XP** — `Progression`.

## 5. Compiler / lancer

```bash
export JAVA_HOME="C:/Program Files/Android/Android Studio/jbr"
./gradlew assembleDebug testDebugUnitTest
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb shell am start -n com.islammicapp.islamicquizz/.MainActivity
```

## 6. Points d'attention

- Le contenu islamique a été rédigé et filtré avec prudence (faits consensuels, pas de sujets controversés), mais **il doit être relu par une personne compétente avant publication**, en particulier les champs `e` (explications).
- `tools/robot/` cible l'interface v1 (activités Java et layouts supprimés) : il n'est plus applicable tel quel.
- Aucun classement en ligne (Play Games v1 supprimé en v1.x) ; l'ajout d'un classement ou de packs de questions distants serait la suite logique pour renouveler le contenu sans mise à jour du store.
