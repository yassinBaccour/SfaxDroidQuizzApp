"""Connaissance de l'application (issue de CARTOGRAPHIE.md) + chargement des données.

Ce module est la « compréhension » de l'app par le robot :
  * SPEC      : les règles de chaque mode (nombres issus du code, cf. CARTOGRAPHIE.md §4)
  * charge les questions réelles (SQLite + JSON) pour que le robot connaisse les bonnes réponses
"""
import json
import re
import sqlite3
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
SRC = ROOT / "app" / "src" / "main"
ASSETS = SRC / "assets"
JAVA = SRC / "java" / "com" / "islammicapp" / "islamicquizz"
PACKAGE = "com.islammicapp.islamicquizz"
HOME_ACTIVITY = PACKAGE + "/.ui.activity.HomeActivity"

# --- Règles de jeu (CARTOGRAPHIE.md §4) --------------------------------------
SPEC = {
    "normal": {"questions_per_game": 10, "pass_correct": 7, "points_right": 10,
               "points_wrong": -3, "levels_in_db": 15, "finished_level": 16},
    "time": {"duration_s": 240, "lives": 10, "win_correct": 30, "bonus_lives_at": 25,
             "bonus_lives": 5, "level_start_index": {1: 0, 2: 50, 3: 100, 4: 150, 5: 200, 6: 250}},
    "quran": {"duration_s": 120, "lives": 5, "win_correct": 15, "levels": 8},
    "truefalse": {"duration_s": 120, "lives": 10, "win_correct": 100},
}

# Chaînes affichées (res/values/strings.xml) utilisées comme oracles
TEXT = {
    "you_over": "لقد خسرت",
    "you_win": "لقد ربحت",
    "you_exit": "تم الخروج",
    "level_closed": "المستوى مغلق حاليا",
    "not_completed": "لم تكمل المستوى حاول مرة أخرى",
    "finished": "إنتهيت..",
    "win_true_false": "مبروك لقد ربحت لعبة صح خطأ",
    "not_completed_true_false": "لقدت خسرة",
}


def norm(s):
    """Même normalisation que le code Java : suppression des \n puis trim, comparaison sans casse."""
    return (s or "").replace("\n", "").strip().lower()


# --- Chargement des données ---------------------------------------------------
def load_db():
    """Lignes de la table questions, dans l'ordre de la base (= ordre du mode « défi du temps »)."""
    con = sqlite3.connect(ASSETS / "database.db")
    rows = con.execute(
        "select question_id, question, option_a, option_b, option_c, option_d, right_ans, quiz_level "
        "from questions order by rowid").fetchall()
    con.close()
    out = []
    for qid, q, a, b, c, d, r, lvl in rows:
        out.append({"id": qid, "question": q, "options": [a, b, c, d],
                    "right": "ABCD".index((r or "D").strip().upper()) if (r or "").strip().upper() in list("ABCD") else 3,
                    "right_raw": r, "level": lvl})
    return out


def load_quran():
    """Entrées du mode Quran **telles que l'app les lit** (la lecture s'arrête à la 1re entrée invalide)."""
    data = json.loads((ASSETS / "quizzz.json").read_text(encoding="utf-8"))["questions"]
    out = []
    for e in data:
        try:
            lvl = int(str(e["Level"]))
            opts = [e["rep1"], e["rep2"], e["rep3"], e["rep4"]]
            q = {"question": e["Question"], "options": opts, "correct": e["RepCorrect"], "level": lvl}
        except (KeyError, ValueError):
            break  # comportement de FileUtils.ParseJasonFile
        idx = [i for i, o in enumerate(opts) if norm(o) == norm(q["correct"])]
        q["right"] = idx[0] if idx else None
        out.append(q)
    return out, len(data)


def load_truefalse():
    data = json.loads((ASSETS / "truefalse.json").read_text(encoding="utf-8"))["questions"]
    return [{"question": e["question"], "answer": norm(e["reponse"]) == "true", "raw": e["reponse"]} for e in data]


def quran_level(level):
    qs, _ = load_quran()
    return [q for q in qs if q["level"] == level]


def read_java_constants():
    """Lit quelques nombres directement dans les sources Java (pour détecter une dérive de la cartographie)."""
    def read(rel):
        return (JAVA / rel).read_text(encoding="utf-8", errors="replace")
    time_src = read("ui/activity/VsTimeQuizActivity.java")
    quran_src = read("ui/activity/VsTimeQuranActivity.java")
    tf_src = read("ui/fragments/VsIsTrueOrFalseFragment.java")
    normal_src = read("ui/fragments/VsNormalGameFragment.java")
    find = lambda pat, s: (lambda m: int(m.group(1)) if m else None)(re.search(pat, s))
    return {
        "time.duration_ms": find(r"new MyCount\((\d+),", time_src),
        "time.win_correct": find(r"nbCorrectQuestionPerLevel == (\d+)\)\s*\{\s*ShowAchivementToast", time_src),
        "time.lives": find(r"NbRestFalseQ = (\d+);\s*textViewFalseQ", time_src),
        "quran.duration_ms": find(r"new MyCount\((\d+),", quran_src),
        "quran.win_correct": find(r"NBcorrectQ == (\d+)\)\s*\{\s*IsWinOneLevel", quran_src),
        "quran.lives": find(r"\} else \{\s*NbRestFalseQ = (\d+);", quran_src),
        "truefalse.duration_ms": find(r"new MyCount\((\d+),", tf_src),
        "truefalse.win_correct": find(r"nbCorrectQuestionToWinTrueFalse = (\d+)", tf_src),
        "truefalse.lives": find(r"NbRestFalseQ = (\d+);\s*textViewCorrectQ", tf_src),
        "normal.questions_per_game": find(r"NO_OF_QUESTION = (\d+)", normal_src),
        "normal.pass_correct": find(r"correctQuestion >= (\d+)", normal_src),
        "normal.finished_level": find(r"getLevelNo\(\) < (\d+)", normal_src),
    }
