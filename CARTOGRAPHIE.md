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
| Contenu | 12 thèmes, ~840 questions à 4 choix + ~270 affirmations vrai/faux (`assets/questions/*.json`) |

## 2. Le jeu

**Modes**
- **Parcours par thème** : 12 thèmes × 6 étapes × 10 questions. 1 étoile à 6/10, 2 à 8/10, 3 à 10/10. Une étoile ouvre l'étape suivante. La difficulté monte d'étape en étape (poids par difficulté dans `QuizPicker.stageWeights`) et les questions jamais vues sont favorisées ×4 : rejouer une étape propose de nouvelles questions.
- **Défi quotidien** : 10 questions identiques pour tous les joueurs d'un jour donné (graine = n° du jour), une fois par jour, bonus d'XP et de pièces.
- **Défi du temps** : 60 s, 3 vies, +2 s par bonne réponse, difficulté croissante, record sauvegardé.
- **Vrai / faux** : 45 s, 3 vies, +1,5 s par bonne réponse.
- **Révision des erreurs** : rejoue les questions ratées ; une bonne réponse les retire de la liste.

**Progression qui dure et évolue**
- XP → niveau (coût `100 + 40·(niveau−1)`) → **rang** : 10 rangs figurés par les phases de la lune, du croissant (مبتدئ) à la pleine lune (بدر المعرفة), un rang tous les 5 niveaux (`Progression`).
- Les **thèmes se débloquent par niveau** (`Category.unlockLevel`).
- **Série quotidienne** 🔥 (jours consécutifs avec une partie), **cadeau du jour** (croît avec la série).
- **Pièces** → boutique de jokers : 50/50, passer la question, +10 s (`Lifeline`).
- **24 succès** (`Achievements`), +25 pièces chacun.
- **Événements liés au calendrier hégirien** (`Dates`) : ×2 XP pendant le ramadan ; **thème de la semaine** ×2 XP (rotation hebdomadaire) ; bandeaux de saison (ramadan, hajj, muharram).
- Reprise de l'ancienne version : le score de la v1 (SharedPreferences `preferences`) est converti en XP de départ, une seule fois.

## 3. Code

```
IslamicQuizzApplication.kt   Graph (singletons) + Sfx (sons, haptique)
MainActivity.kt              edge-to-edge, thème
data/   Models, Categories, QuestionRepository (assets → mémoire), PlayerState (JSON), PlayerStore (persistance + commit d'une partie)
domain/ Dates (hégire, saisons), Progression, Achievements, QuizPicker (tirage), Session (types), 
ui/     AppRoot (navigation à pile maison), theme/ (palette nuit/jour), components/ (fond à motif, lune, boutons, dialogues, confettis)
ui/screens/  Splash, Main (barre d'onglets), Home, Themes, StageMap, Quiz + QuizViewModel, Result, Achievements, Profile
```

Un seul moteur (`QuizViewModel`) pilote les cinq modes ; `PlayerStore.commit()` calcule XP, étoiles, série, succès et renvoie un `Rewards` affiché par `ResultScreen`.

Persistance : SharedPreferences `player_v2`, clé `state` (JSON de `PlayerState`).

## 4. Ajouter du contenu

**Questions** — éditer `assets/questions/<thème>.json` :
```json
{"q":"السؤال؟","o":["أ","ب","ج","د"],"a":2,"d":1,"e":"شرح قصير (اختياري)"}
```
`a` = index de la bonne réponse (0-3), `d` = difficulté 1-3. Les options sont mélangées à l'affichage. Une entrée invalide est ignorée. Vrai/faux : `{"q":"…","a":true,"d":2,"e":"…"}` dans `truefalse.json`.
`./gradlew :app:testDebugUnitTest` vérifie l'intégrité (4 options distinctes, index valides, pas de doublon, ≥ 40 questions par thème).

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
