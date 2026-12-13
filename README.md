# اختبر معرفتك في الإسلام — Islamic Quizz

An Android quiz app to test and grow your knowledge of Islam. **The quiz is in Arabic only**: all questions, answers, explanations and the whole interface are in Arabic, laid out right-to-left. The app is **fully offline**: no permissions, no ads, no tracking.

## Features

- **About 2,000 multiple-choice questions** (4 choices) across **12 themes**: Quran, Hadith, Prophets, Companions, Seerah, Worship, History, Places, Names of Allah, Manners, Occasions and General Knowledge. Every question has an explanation and is ranked from easiest to hardest.
- **About 450 true / false statements.**
- **Five game modes**:
  - **Theme journey**: 10 stages per theme, 1 to 3 stars depending on your score, with difficulty rising at each stage.
  - **Daily challenge**: the same 10 questions for every player, once a day.
  - **Timed challenge**: endless, 3 lives, an ever tighter timer, and a saved high score.
  - **True / false**: same rules as the timed challenge.
  - **Mistake review**: replay the questions you missed until you get them right.
- **Per-question timer** based on text length, difficulty and stage. Players pick their own pace (relaxed, normal, fast).
- **Progression**: XP, levels, 10 ranks shown as moon phases, themes unlocked by level, daily streak, daily gift and 25 achievements.
- **Lifelines** bought with earned coins: 50/50, skip the question, +10 seconds.
- **Hijri calendar events**: double XP during Ramadan, a weekly theme, and seasonal banners (Ramadan, Hajj, Muharram).
- Arabic fonts: Tajawal for the interface and Amiri for the questions.

## Technical details

| | |
|---|---|
| Application ID | `com.islammicapp.islamicquizz` |
| Language / UI | Kotlin, Jetpack Compose (Material 3) |
| Android SDK | `minSdk 24`, `targetSdk 36` |
| Storage | SharedPreferences (player state as JSON) |
| Questions | `app/src/main/assets/questions/*.json` |

## Build and run

You need the JDK bundled with Android Studio.

```powershell
$env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"
.\gradlew.bat assembleDebug testDebugUnitTest
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb shell am start -n com.islammicapp.islamicquizz/.MainActivity
```

## Adding questions

Each theme is a JSON file with one question per line, written in Arabic:

```json
{"q":"السؤال؟","o":["أ","ب","ج","د"],"a":2,"d":1,"e":"شرح قصير"}
```

`a` is the index of the correct answer (0 to 3), `d` is the difficulty (1 to 3) and `e` is the explanation, which is required. For true / false, use `{"q":"…","a":true,"d":2,"e":"…"}` in `truefalse.json`. The unit tests (`QuizDataTest`) check the integrity of the question bank.

## Religious content

The questions keep to widely agreed facts and avoid topics on which the schools differ. The content **must be reviewed by a qualified person before any release**, especially the explanations.

## Documentation

`CARTOGRAPHIE.md` (in French) describes the game rules, progression and code structure in detail.
