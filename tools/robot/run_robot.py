"""Robot de test d'Islamic Quizz.

Il (1) vérifie la cohérence cartographie ↔ code ↔ données (sans appareil),
puis (2) pilote l'application réelle via adb, en connaissant les bonnes réponses grâce aux
fichiers de questions, et compare ce qu'il observe aux règles de CARTOGRAPHIE.md (appdata.SPEC).

Usage (depuis la racine du dépôt) :
    python tools/robot/run_robot.py                    # tout
    python tools/robot/run_robot.py --static-only      # contrôles de données uniquement
    python tools/robot/run_robot.py --only normal,time # scénarios dont le nom contient...
    python tools/robot/run_robot.py --serial XXXX --monkey 1000

Les scénarios effacent les données de l'app (pm clear) : à lancer sur un appareil de test.
Rapport : tools/robot/reports/<date>/report.md (+ report.json + captures).
"""
import argparse
import json
import sys
import time
import traceback
from datetime import datetime
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
import appdata as A  # noqa: E402
import static_checks  # noqa: E402
from device import Device  # noqa: E402

# Coordonnées de SECOURS (fractions de l'écran), relevées sur Pixel 9 1080x2424, utilisées seulement
# si la hiérarchie UIAutomator est indisponible (dump impossible).
LAYOUT = {
    "btnPlay": (0.28, 0.276), "btnVsTime": (0.74, 0.276), "btnQuran": (0.28, 0.338),
    "btnTrueFalse": (0.74, 0.338), "btnLeaderboard": (0.28, 0.402), "btnAchievement": (0.74, 0.402),
    "btnSetting": (0.378, 0.466), "btnRate": (0.50, 0.466), "btnFacebook": (0.62, 0.466),
}


class Ctx:
    def __init__(self, dev, outdir):
        self.dev, self.out = dev, outdir
        self.shots = 0
        self.notes = []

    def shot(self, label):
        self.shots += 1
        name = f"{self.shots:03d}_{label}.png"
        self.dev.screenshot(self.out / name)
        return name

    def note(self, msg):
        self.notes.append(msg)

    # --- localisation : dynamique d'abord, coordonnées ensuite
    def tap_id(self, rid, nodes=None, index=0, fallback=None):
        nodes = nodes if nodes is not None else self.dev.dump()
        found = self.dev.by_id(nodes, rid)
        if found:
            self.dev.tap_node(found[index])
            return True
        fb = fallback or LAYOUT.get(rid)
        if fb:
            self.note(f"locator '{rid}' introuvable → coordonnées de secours")
            self.dev.tap_rel(*fb)
            return True
        raise AssertionError(f"vue '{rid}' introuvable")

    def wait_ids(self, rids, timeout=8):
        end = time.time() + timeout
        nodes = []
        while time.time() < end:
            nodes = self.dev.dump(retries=1)
            if all(self.dev.by_id(nodes, r) for r in rids):
                return nodes
            time.sleep(0.4)
        raise AssertionError(f"vues {rids} absentes après {timeout}s")

    def fresh_start(self, prefs=None):
        self.dev.clear_data()
        self.dev.sh("am force-stop " + A.PACKAGE)
        if prefs:
            self.dev.write_prefs(prefs)
        self.dev.clear_log()
        self.dev.start_app()
        return self.wait_ids(["btnPlay", "btnVsTime", "btnQuran", "btnTrueFalse"])


def check(cond, msg):
    if not cond:
        raise AssertionError(msg)


# ============================================================================ scénarios
def s_home(ctx):
    nodes = ctx.fresh_start()
    ids = ["btnPlay", "btnVsTime", "btnQuran", "btnTrueFalse", "btnLeaderboard", "btnAchievement",
           "btnSetting", "btnRate", "btnFacebook", "pr_time", "pr_normal", "pr_quran"]
    missing = [i for i in ids if not ctx.dev.by_id(nodes, i)]
    ctx.shot("home")
    check(not missing, f"vues absentes de l'accueil : {missing}")
    return "12 vues principales présentes"


def s_home_dead_buttons(ctx):
    ctx.fresh_start()
    for rid in ("btnLeaderboard", "btnAchievement", "btnFacebook", "btnLearning"):
        ctx.tap_id(rid)
        time.sleep(0.6)
        check(ctx.dev.current_activity() == "HomeActivity", f"{rid} a quitté l'accueil")
    check(not ctx.dev.crashes(), "crash après appui sur les boutons Classement/Succès/Facebook")
    return "Classement/Succès/Facebook/Learning : sans effet, sans crash (Play Games retiré)"


def s_back_exit(ctx):
    ctx.fresh_start()
    ctx.dev.back()
    time.sleep(0.5)
    check(ctx.dev.current_activity() == "HomeActivity", "1er Back : l'app doit rester (toast « appuyez 2 fois »)")
    ctx.dev.back()
    time.sleep(1.0)
    check(ctx.dev.current_activity() != "HomeActivity", "2e Back rapide : l'app devrait se fermer")
    return "double Back quitte l'app"


def s_rate(ctx):
    ctx.fresh_start()
    ctx.tap_id("btnRate")
    time.sleep(1.5)
    act = ctx.dev.current_activity()
    ctx.shot("rate")
    check(not ctx.dev.crashes(), "crash sur « Noter l'app » (ActivityNotFound ?)")
    ctx.dev.back()
    return f"intent market:// → {act or 'ouvert'}"


def s_settings(ctx):
    nodes = ctx.fresh_start()
    ctx.tap_id("btnSetting", nodes)
    nodes = ctx.wait_ids(["toggleSoundEffect", "toggleVibration"])
    ctx.shot("settings")
    ctx.tap_id("toggleSoundEffect", nodes)
    time.sleep(0.4)
    ctx.tap_id("toggleVibration", nodes)
    time.sleep(0.6)
    p = ctx.dev.prefs()
    check(p.get("sound_effect") is False, f"sound_effect devrait être false, prefs={p}")
    check(p.get("vibration") is False, f"vibration devrait être false, prefs={p}")
    return "interrupteurs son/vibration persistés dans SharedPreferences"


# ---- mode Normal ------------------------------------------------------------
def normal_play(ctx, n_correct, level=1):
    """Joue une partie du mode Normal en répondant juste n_correct fois (sur 10)."""
    db = A.load_db()
    ctx.fresh_start({"level_completed": level} if level != 1 else None)
    ctx.tap_id("btnPlay")
    answered_right = 0
    for i in range(A.SPEC["normal"]["questions_per_game"]):
        nodes = ctx.wait_ids(["imgQuiz", "btnOpt1", "btnOpt2", "btnOpt3", "btnOpt4"])
        qtxt = ctx.dev.by_id(nodes, "imgQuiz")[0].text
        btns = [ctx.dev.by_id(nodes, f"btnOpt{k}")[0] for k in range(1, 5)]
        shown = {A.norm(b.text) for b in btns}
        cand = [q for q in db if A.norm(q["question"]) == A.norm(qtxt) and q["level"] == level]
        cand = [q for q in cand if {A.norm(o) for o in q["options"]} == shown] or cand
        check(cand, f"question affichée inconnue de la base : {qtxt[:40]!r} (niveau {level})")
        right_txt = A.norm(cand[0]["options"][cand[0]["right"]])
        right_btn = next(b for b in btns if A.norm(b.text) == right_txt)
        wrong_btn = next(b for b in btns if A.norm(b.text) != right_txt)
        if i < n_correct:
            ctx.dev.tap_node(right_btn)
            answered_right += 1
        else:
            ctx.dev.tap_node(wrong_btn)
        time.sleep(0.9)
    nodes = ctx.wait_ids(["txtLevelHeading"], timeout=8)
    ctx.shot(f"normal_{n_correct}")
    return nodes, ctx.dev.by_id(nodes, "txtLevelHeading")[0].text


def s_normal_pass_10(ctx):
    _, heading = normal_play(ctx, 10)
    p = ctx.dev.prefs()
    check(A.norm(A.TEXT["finished"]) in A.norm(heading), f"titre « réussi » attendu, vu {heading!r}")
    check(p.get("level_completed") == 2, f"level_completed attendu 2, prefs={p}")
    check(p.get("last_level_score") == 100, f"last_level_score attendu 100 (10×+10), prefs={p}")
    check(p.get("is_last_level_completed") is True, f"is_last_level_completed attendu true, prefs={p}")
    return "10/10 → niveau réussi, score 100, niveau suivant débloqué"


def s_normal_pass_7(ctx):
    _, heading = normal_play(ctx, 7)
    p = ctx.dev.prefs()
    check(A.norm(A.TEXT["finished"]) in A.norm(heading), f"7/10 devrait réussir, titre={heading!r}")
    check(p.get("level_completed") == 2, f"level_completed attendu 2, prefs={p}")
    check(p.get("last_level_score") == 7 * 10 - 3 * 3, f"score attendu 61 (7×10−3×3), prefs={p}")
    return "7/10 (limite) → réussi, score 61"


def s_normal_fail_6(ctx):
    _, heading = normal_play(ctx, 6)
    p = ctx.dev.prefs()
    check(A.norm(A.TEXT["not_completed"]) in A.norm(heading), f"6/10 devrait échouer, titre={heading!r}")
    check(p.get("level_completed", 1) == 1, f"niveau ne doit pas avancer, prefs={p}")
    check(p.get("is_last_level_completed") is False, f"is_last_level_completed attendu false, prefs={p}")
    return "6/10 (sous la limite) → échec, niveau inchangé"


def s_normal_fail_0(ctx):
    _, heading = normal_play(ctx, 0)
    p = ctx.dev.prefs()
    check(A.norm(A.TEXT["not_completed"]) in A.norm(heading), f"0/10 devrait échouer, titre={heading!r}")
    check(p.get("total_score", 0) == 0, f"le score total ne descend pas sous 0, prefs={p}")
    return "0/10 → échec, score total plancher à 0"


def s_normal_end_of_game(ctx):
    ctx.fresh_start({"level_completed": A.SPEC["normal"]["finished_level"]})
    ctx.tap_id("btnPlay")
    nodes = ctx.wait_ids(["imgQuiz"])
    txt = ctx.dev.by_id(nodes, "imgQuiz")[0].text
    ctx.shot("normal_finished")
    check("ربحة" in txt or "ربحت" in txt, f"message de fin de jeu attendu, vu {txt!r}")
    check(not ctx.dev.by_id(nodes, "btnOpt1"), "les boutons de réponse doivent être masqués")
    return "niveau 16 → message « jeu terminé », pas de question"


# ---- fonctions communes aux listes (Quran, Vrai/Faux) -----------------------
def first_row(nodes, rid_list):
    """Boutons de la 1re ligne visible d'une ListView : pour chaque id, le nœud le plus haut."""
    row = {}
    for rid in rid_list:
        cands = [n for n in nodes if n.rid == rid]
        check(cands, f"{rid} absent de la liste")
        row[rid] = min(cands, key=lambda n: n.y1)
    return row


# ---- mode Quran -------------------------------------------------------------
def open_quran_level(ctx, level_id="ImageViewLevel1", prefs=None):
    ctx.fresh_start(prefs)
    ctx.tap_id("btnQuran")
    nodes = ctx.wait_ids([level_id])
    ctx.tap_id(level_id, nodes)
    return ctx.wait_ids(["btnOpt1", "btnOpt2", "btnOpt3", "btnOpt4", "textViewCorrectQ"])


def quran_taps(ctx, nodes, questions, plan):
    """plan = liste de bool (True = bonne réponse) ; renvoie les coordonnées à taper pour la 1re ligne."""
    row = first_row(nodes, ["btnOpt1", "btnOpt2", "btnOpt3", "btnOpt4"])
    taps = []
    for q, good in zip(questions, plan):
        idx = q["right"] if good else (q["right"] + 1) % 4
        taps.append(row[f"btnOpt{idx + 1}"].center)
    return taps


def s_quran_locked_level(ctx):
    ctx.fresh_start()
    ctx.tap_id("btnQuran")
    nodes = ctx.wait_ids(["ImageViewLevel3"])
    ctx.tap_id("ImageViewLevel3", nodes)
    nodes = ctx.dev.wait_text(A.TEXT["level_closed"], timeout=4)
    ctx.shot("quran_locked")
    check(nodes, "toast « المستوى مغلق حاليا » attendu en tapant un niveau verrouillé")
    return "niveau 3 verrouillé au départ → toast « niveau fermé »"


def s_quran_lose(ctx):
    qs = A.quran_level(1)
    nodes = open_quran_level(ctx)
    taps = quran_taps(ctx, nodes, qs, [True, True, True] + [False] * 5)
    ctx.dev.batch_taps(taps, delay=0.45)
    nodes = ctx.dev.wait_text(A.TEXT["you_over"], timeout=8)
    ctx.shot("quran_lose")
    check(nodes, "écran « لقد خسرت » attendu après 5 erreurs")
    p = ctx.dev.prefs()
    check(p.get("FalseQQuran") == 5, f"FalseQQuran attendu 5, prefs={p}")
    check(p.get("CorrectQQuarant") == 3, f"CorrectQQuarant attendu 3, prefs={p}")
    return "3 bonnes + 5 erreurs → défaite (5 vies), compteurs persistés"


def s_quran_win_and_unlock(ctx):
    qs = A.quran_level(1)
    check(len(qs) >= A.SPEC["quran"]["win_correct"], "pas assez de questions au niveau 1")
    nodes = open_quran_level(ctx)
    taps = quran_taps(ctx, nodes, qs, [True] * A.SPEC["quran"]["win_correct"])
    ctx.dev.batch_taps(taps, delay=0.45)
    nodes = ctx.dev.wait_text(A.TEXT["you_win"], timeout=8)
    ctx.shot("quran_win")
    check(nodes, "écran « لقد ربحت » attendu après 15 bonnes réponses")
    p = ctx.dev.prefs()
    check(p.get("NiveauQuizzQuaran") == 2, f"NiveauQuizzQuaran attendu 2, prefs={p}")
    check(p.get("QuaranL2") == 1, f"QuaranL2 attendu 1, prefs={p}")
    # le niveau 2 doit maintenant être ouvrable
    ctx.tap_id("ImageViewLevel2", nodes)
    ctx.wait_ids(["btnOpt1", "textViewCorrectQ"])
    ctx.shot("quran_level2")
    return "15 bonnes → victoire, niveau 2 sauvegardé et déverrouillé"


def s_quran_quit(ctx):
    open_quran_level(ctx)
    ctx.dev.back()
    nodes = ctx.dev.wait_text(A.TEXT["you_exit"], timeout=6)
    ctx.shot("quran_quit")
    check(nodes, "écran « تم الخروج » attendu après Back")
    return "Back en partie → écran « quitté »"


# ---- mode Défi du temps --------------------------------------------------------
def open_time_level(ctx, level_id="ImageVsTimeViewLevel1", prefs=None):
    ctx.fresh_start(prefs)
    ctx.tap_id("btnVsTime")
    nodes = ctx.wait_ids([level_id])
    ctx.tap_id(level_id, nodes)
    return ctx.wait_ids(["btnQ1", "btnQ2", "btnQ3", "btnQ4", "txtQuestion"])


def time_taps(nodes, db, start, plan):
    btn = {k: next(n for n in nodes if n.rid == f"btnQ{k}") for k in range(1, 5)}
    taps = []
    for i, good in enumerate(plan):
        q = db[start + i]
        idx = q["right"] if good else (q["right"] + 1) % 4
        taps.append(btn[idx + 1].center)
    return taps


def s_time_first_question(ctx):
    db = A.load_db()
    nodes = open_time_level(ctx)
    shown = A.norm(ctx.dev.by_id(nodes, "txtQuestion")[0].text)
    check(shown == A.norm(db[0]["question"]), f"1re question attendue = ligne 0 de la base, vu {shown[:40]!r}")
    return "niveau 1 → commence à la 1re ligne de la base (index 0)"


def s_time_lose(ctx):
    db = A.load_db()
    nodes = open_time_level(ctx)
    ctx.dev.batch_taps(time_taps(nodes, db, 0, [False] * A.SPEC["time"]["lives"]), delay=0.7)
    nodes = ctx.dev.wait_text(A.TEXT["you_over"], timeout=8)
    ctx.shot("time_lose")
    check(nodes, "écran « لقد خسرت » attendu après 10 erreurs")
    p = ctx.dev.prefs()
    check(p.get("NBFalseQ") == 10, f"NBFalseQ attendu 10, prefs={p}")
    return "10 erreurs → défaite (10 vies)"


def s_time_win_and_next_level(ctx):
    db = A.load_db()
    nodes = open_time_level(ctx)
    n = A.SPEC["time"]["win_correct"]
    ctx.dev.batch_taps(time_taps(nodes, db, 0, [True] * n), delay=0.7)
    nodes = ctx.dev.wait_text(A.TEXT["you_win"], timeout=10)
    ctx.shot("time_win")
    check(nodes, "écran « لقد ربحت » attendu après 30 bonnes réponses")
    p = ctx.dev.prefs()
    check(p.get("NiveauVsTime") == 2, f"NiveauVsTime attendu 2, prefs={p}")
    check(p.get("CorrectVsTimeGenerale") == n, f"CorrectVsTimeGenerale attendu {n}, prefs={p}")
    ctx.tap_id("ImageVsTimeViewLevel2", nodes)
    nodes = ctx.wait_ids(["txtQuestion"])
    shown = A.norm(ctx.dev.by_id(nodes, "txtQuestion")[0].text)
    start = A.SPEC["time"]["level_start_index"][2]
    check(shown == A.norm(db[start]["question"]), f"niveau 2 doit démarrer à l'index {start}, vu {shown[:40]!r}")
    ctx.shot("time_level2")
    return "30 bonnes → victoire ; niveau 2 démarre à l'index 50 de la base"


def s_time_jokers(ctx):
    db = A.load_db()
    nodes = open_time_level(ctx)
    # +3 vies puis +1 vie (joker temps)
    ctx.tap_id("imageViewLifePlus", nodes)
    time.sleep(0.5)
    ctx.tap_id("imageViewJokerTime", nodes)
    time.sleep(0.5)
    nodes = ctx.dev.dump()
    lives = [n.text for n in ctx.dev.by_id(nodes, "textViewRestQ")]
    check(lives and lives[0].strip() == str(A.SPEC["time"]["lives"] + 3 + 1), f"vies attendues 14, vues {lives}")
    # 50/50 : il doit rester exactement 2 réponses, dont la bonne
    ctx.tap_id("imageViewCinquente", nodes)
    time.sleep(0.6)
    nodes = ctx.dev.dump()
    left = [n for n in nodes if n.rid.startswith("btnQ")]
    check(len(left) == 2, f"50/50 : 2 réponses attendues, {len(left)} visibles")
    right_txt = A.norm(db[0]["options"][db[0]["right"]])
    check(any(A.norm(n.text) == right_txt for n in left), "50/50 a retiré la bonne réponse !")
    ctx.shot("time_5050")
    # on répond juste, puis joker « moins un » sur la question suivante : 3 réponses restantes
    right = next(n for n in left if A.norm(n.text) == right_txt)
    ctx.dev.tap_node(right)
    time.sleep(1.0)
    nodes = ctx.dev.dump()
    ctx.tap_id("imageViewJoker", nodes)
    time.sleep(0.6)
    nodes = ctx.dev.dump()
    check(len([n for n in nodes if n.rid.startswith("btnQ")]) == 3, "joker « moins un » : 3 réponses attendues")
    return "jokers +3 vies, +1 vie, 50/50 (garde la bonne), « moins un » OK"


def s_time_quit(ctx):
    open_time_level(ctx)
    ctx.dev.back()
    nodes = ctx.dev.wait_text(A.TEXT["you_exit"], timeout=6)
    check(nodes, "écran « تم الخروج » attendu après Back")
    return "Back en partie → écran « quitté »"


# ---- mode Vrai / Faux ----------------------------------------------------------
def open_tf(ctx):
    ctx.fresh_start()
    ctx.tap_id("btnTrueFalse")
    return ctx.wait_ids(["btnOpt1", "btnOpt2", "textViewCorrectQ"])


def tf_taps(nodes, plan):
    """plan : liste de (question, répondre_juste). La 1re ligne reste la prochaine question (lignes supprimées)."""
    row = first_row(nodes, ["btnOpt1", "btnOpt2"])
    taps = []
    for q, good in plan:
        ans = q["answer"] if good else (not q["answer"])
        taps.append(row["btnOpt1" if ans else "btnOpt2"].center)  # btnOpt1 = « صحيح », btnOpt2 = « خطأ »
    return taps


def s_tf_first_row_matches_file(ctx):
    tf = A.load_truefalse()
    nodes = open_tf(ctx)
    row_q = min(ctx.dev.by_id(nodes, "txtQuestion"), key=lambda n: n.y1)
    check(A.norm(row_q.text) == A.norm(tf[0]["question"]), f"1re ligne attendue = 1re entrée du JSON, vu {row_q.text[:40]!r}")
    return "la liste suit l'ordre du fichier truefalse.json"


def s_tf_lose(ctx):
    tf = A.load_truefalse()
    nodes = open_tf(ctx)
    plan = [(q, True) for q in tf[:5]] + [(q, False) for q in tf[5:15]]
    ctx.dev.batch_taps(tf_taps(nodes, plan), delay=0.45)
    nodes = ctx.wait_ids(["txtLevelHeading"], timeout=8)
    ctx.shot("tf_lose")
    heading = ctx.dev.by_id(nodes, "txtLevelHeading")[0].text
    check(A.norm(A.TEXT["not_completed_true_false"]) in A.norm(heading), f"titre « perdu » attendu, vu {heading!r}")
    p = ctx.dev.prefs()
    check(p.get("trueVSfalseCorrect") == 5, f"trueVSfalseCorrect attendu 5, prefs={p}")
    return "5 bonnes puis 10 erreurs → défaite, score 5"


def s_tf_win(ctx):
    tf = A.load_truefalse()
    n = A.SPEC["truefalse"]["win_correct"]
    nodes = open_tf(ctx)
    ctx.dev.batch_taps(tf_taps(nodes, [(q, True) for q in tf[:n]]), delay=0.3)
    nodes = ctx.wait_ids(["txtLevelHeading"], timeout=10)
    ctx.shot("tf_win")
    p = ctx.dev.prefs()
    check(p.get("trueVSfalseCorrect") == n, f"trueVSfalseCorrect attendu {n}, prefs={p}")
    heading = ctx.dev.by_id(nodes, "txtLevelHeading")[0].text
    check(A.norm(A.TEXT["win_true_false"]) in A.norm(heading),
          f"BUG : après 100 bonnes réponses l'écran affiche {heading!r} au lieu de « مبروك لقد ربحت… » "
          f"(la préférence 'isOver'='gamewin' n'est jamais écrite)")
    return "100 bonnes → victoire"


# ---- robustesse -----------------------------------------------------------------
def s_monkey(ctx):
    ctx.fresh_start()
    events = ctx.monkey_events
    ctx.dev.clear_log()
    out = ctx.dev.sh(f"monkey -p {A.PACKAGE} --pct-syskeys 0 --throttle 120 -s 42 {events}", timeout=60 + events)
    ctx.shot("monkey_end")
    crashes = ctx.dev.crashes()
    check(not crashes, f"crash pendant le monkey ({events} événements) : {crashes[:2]}")
    return f"{events} événements aléatoires sans crash"


SCENARIOS = [
    ("home", s_home), ("home_dead_buttons", s_home_dead_buttons), ("back_exit", s_back_exit),
    ("rate", s_rate), ("settings", s_settings),
    ("normal_pass_10", s_normal_pass_10), ("normal_pass_7", s_normal_pass_7),
    ("normal_fail_6", s_normal_fail_6), ("normal_fail_0", s_normal_fail_0),
    ("normal_end_of_game", s_normal_end_of_game),
    ("quran_locked_level", s_quran_locked_level), ("quran_lose", s_quran_lose),
    ("quran_win_and_unlock", s_quran_win_and_unlock), ("quran_quit", s_quran_quit),
    ("time_first_question", s_time_first_question), ("time_lose", s_time_lose),
    ("time_win_and_next_level", s_time_win_and_next_level), ("time_jokers", s_time_jokers),
    ("time_quit", s_time_quit),
    ("tf_first_row", s_tf_first_row_matches_file), ("tf_lose", s_tf_lose), ("tf_win", s_tf_win),
    ("monkey", s_monkey),
]


# ============================================================================ exécution
def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--serial")
    ap.add_argument("--only", help="liste de fragments de noms de scénarios, séparés par des virgules")
    ap.add_argument("--static-only", action="store_true")
    ap.add_argument("--monkey", type=int, default=500, help="nombre d'événements du monkey")
    args = ap.parse_args()

    outdir = Path(__file__).resolve().parent / "reports" / datetime.now().strftime("%Y%m%d_%H%M%S")
    outdir.mkdir(parents=True, exist_ok=True)
    results = []

    print("== Contrôles statiques (cartographie ↔ code ↔ données)")
    for status, name, detail in static_checks.run():
        results.append({"kind": "static", "status": status, "name": name, "detail": detail})
        if status != "PASS":
            print(f"  [{status}] {name}: {detail}")
    print(f"  {sum(r['status'] == 'PASS' for r in results)}/{len(results)} OK")

    if not args.static_only:
        dev = Device(args.serial)
        print(f"== Scénarios sur {dev.serial} ({dev.size[0]}x{dev.size[1]})")
        ctx = Ctx(dev, outdir)
        ctx.monkey_events = args.monkey
        wanted = [w.strip() for w in args.only.split(",")] if args.only else None
        for name, fn in SCENARIOS:
            if wanted and not any(w in name for w in wanted):
                continue
            t0 = time.time()
            ctx.notes = []
            try:
                detail = fn(ctx)
                status = "PASS"
                if dev.crashes():
                    status, detail = "FAIL", f"crash détecté : {dev.crashes()[0]}"
            except Exception as e:  # noqa: BLE001
                status, detail = "FAIL", f"{e}" if isinstance(e, AssertionError) else f"{type(e).__name__}: {e}"
                try:
                    ctx.shot(f"FAIL_{name}")
                except Exception:  # noqa: BLE001
                    pass
                if not isinstance(e, AssertionError):
                    traceback.print_exc()
            dt = time.time() - t0
            results.append({"kind": "scenario", "status": status, "name": name, "detail": detail,
                            "seconds": round(dt, 1), "notes": list(ctx.notes)})
            print(f"  [{status}] {name} ({dt:.0f}s): {detail}")
        dev.start_app()  # laisse l'app sur l'accueil

    # rapport
    (outdir / "report.json").write_text(json.dumps(results, ensure_ascii=False, indent=2), encoding="utf-8")
    lines = ["# Rapport du robot de test", "", f"Date : {datetime.now():%Y-%m-%d %H:%M}", ""]
    tot = {s: sum(r["status"] == s for r in results) for s in ("PASS", "FAIL", "WARN")}
    lines += [f"**PASS {tot['PASS']} · FAIL {tot['FAIL']} · WARN {tot['WARN']}**", "",
              "| Type | Statut | Nom | Détail |", "|---|---|---|---|"]
    for r in results:
        lines.append(f"| {r['kind']} | {r['status']} | {r['name']} | {str(r['detail']).replace('|', '/')} |")
    (outdir / "report.md").write_text("\n".join(lines), encoding="utf-8")
    print(f"\nRapport : {outdir / 'report.md'}")
    sys.exit(1 if tot["FAIL"] else 0)


if __name__ == "__main__":
    main()
