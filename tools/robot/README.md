# Robot de test — Islamic Quizz

Robot Python (stdlib uniquement, aucune dépendance) qui **comprend l'application grâce à `CARTOGRAPHIE.md`**
et la teste de bout en bout sur un appareil réel ou un émulateur, via `adb`.

## Ce qu'il fait
1. **Contrôles statiques** (`static_checks.py`, sans appareil)
   - *dérive cartographie ↔ code* : les nombres de `appdata.SPEC` (durées, vies, seuils de victoire…) sont relus dans les
     sources Java ; si le code change sans que la cartographie suive, le test échoue ;
   - *intégrité des données* : ≥ 10 questions valides par niveau (Normal), ≥ 15 par niveau (Quran), ≥ 100 (Vrai/Faux),
     assez de lignes en base pour le défi du temps, `RepCorrect` ∈ options, options distinctes, JSON lisible en entier…
     → **à lancer après chaque ajout de questions**.
2. **Scénarios sur appareil** (`run_robot.py`) : le robot connaît les bonnes réponses (il lit `database.db`,
   `quizzz.json`, `truefalse.json`) et joue réellement : accueil, réglages, Normal (10/10, 7/10, 6/10, 0/10, fin de jeu),
   Quran (niveau verrouillé, défaite, victoire + déverrouillage, abandon), Défi du temps (1re question, défaite, victoire +
   niveau 2 à l'index 50, jokers, abandon), Vrai/Faux (ordre du fichier, défaite, victoire), Retour/Quitter, « Noter l'app »,
   puis un **monkey** (événements aléatoires) avec détection de crash.
   Après chaque partie il compare l'écran **et** les SharedPreferences (`run-as`, APK debug) aux règles de la cartographie.
3. **Rapport** : `tools/robot/reports/<date>/report.md`, `report.json` et captures d'écran (dont celles des échecs).

## Utilisation
```bash
./gradlew assembleDebug && adb install -r app/build/outputs/apk/debug/app-debug.apk   # APK DEBUG requis (run-as)
python tools/robot/run_robot.py                      # tout (≈ 10 min)
python tools/robot/run_robot.py --static-only        # seulement les données (secondes, sans appareil)
python tools/robot/run_robot.py --only quran,time    # une partie des scénarios
python tools/robot/run_robot.py --serial <id> --monkey 2000
```
⚠ Chaque scénario exécute `pm clear` : **toute la progression de l'app est effacée** sur l'appareil de test.

## Localisation des vues
*Dynamique d'abord, coordonnées en secours* : les vues sont trouvées par `resource-id` dans `uiautomator dump`
(`device.py`) ; si le dump est impossible, repli sur des coordonnées relatives (`LAYOUT` dans `run_robot.py`).
Dans les jeux chronométrés, le robot relève une fois les coordonnées puis enchaîne les taps dans **un seul appel adb**
(sinon 100 réponses ne tiendraient pas dans les 120 s du mode Vrai/Faux).

## Quand modifier le robot
| Changement dans l'app | À mettre à jour |
|---|---|
| Durée / vies / seuil d'un mode | `appdata.SPEC` **et** `read_java_constants()` (regex) |
| Nouveau niveau / nouveau mode | `SCENARIOS` dans `run_robot.py` + `static_checks.py` |
| Nouvelle chaîne affichée testée | `appdata.TEXT` |
| Nouvelles questions | rien : `python tools/robot/run_robot.py --static-only` les valide |
