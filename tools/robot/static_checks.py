"""Contrôles statiques (sans appareil) :
  1. dérive cartographie ↔ code : les nombres de SPEC doivent correspondre aux sources Java
  2. intégrité des données : questions, niveaux, réponses (règles de CARTOGRAPHIE.md §9 et §10)
Retourne une liste de (statut, nom, détail) avec statut ∈ PASS / FAIL / WARN.
"""
import collections
import sqlite3

import appdata as A


def run():
    res = []
    ok = lambda n, d="": res.append(("PASS", n, d))
    ko = lambda n, d: res.append(("FAIL", n, d))
    warn = lambda n, d: res.append(("WARN", n, d))

    # ---- 1. dérive spec <-> code
    c = A.read_java_constants()
    S = A.SPEC
    pairs = [
        ("time.duration_ms", S["time"]["duration_s"] * 1000), ("time.win_correct", S["time"]["win_correct"]),
        ("time.lives", S["time"]["lives"]),
        ("quran.duration_ms", S["quran"]["duration_s"] * 1000), ("quran.win_correct", S["quran"]["win_correct"]),
        ("quran.lives", S["quran"]["lives"]),
        ("truefalse.duration_ms", S["truefalse"]["duration_s"] * 1000),
        ("truefalse.win_correct", S["truefalse"]["win_correct"]), ("truefalse.lives", S["truefalse"]["lives"]),
        ("normal.questions_per_game", S["normal"]["questions_per_game"]),
        ("normal.pass_correct", S["normal"]["pass_correct"]),
        ("normal.finished_level", S["normal"]["finished_level"]),
    ]
    for key, expected in pairs:
        got = c.get(key)
        if got == expected:
            ok("spec-vs-code " + key, f"= {got}")
        else:
            ko("spec-vs-code " + key, f"cartographie={expected} code={got}")

    # ---- 2. données : mode Normal (SQLite)
    db = A.load_db()
    per_level = collections.defaultdict(list)
    for q in db:
        per_level[q["level"]].append(q)
    for lvl in range(1, S["normal"]["levels_in_db"] + 1):
        valid = [q for q in per_level.get(lvl, []) if all(o is not None and str(o).strip() for o in q["options"])]
        if len(valid) >= S["normal"]["questions_per_game"]:
            ok(f"normal niveau {lvl}", f"{len(valid)} questions valides")
        else:
            ko(f"normal niveau {lvl}", f"{len(valid)} questions valides < 10 → plantage subList(0,10)")
    extra = sorted(set(per_level) - set(range(1, S['normal']['levels_in_db'] + 1)))
    if extra:
        warn("normal niveaux hors plage", f"niveaux {extra} jamais joués (le jeu s'arrête à {S['normal']['finished_level']})")
    bad_ans = [q["id"] for q in db if (q["right_raw"] or "").strip().upper() not in list("ABCD")]
    (ko if bad_ans else ok)("normal right_ans ∈ A-D", f"ids invalides: {bad_ans[:10]}" if bad_ans else "ok")
    dup_opts = [q["id"] for q in db if len({A.norm(o) for o in q["options"]}) < 4]
    (ko if dup_opts else ok)("db options distinctes", f"ids avec options en double: {dup_opts[:10]}" if dup_opts else "ok")

    # ---- 3. données : mode Défi du temps (toutes les lignes, séquentielles)
    need = max(S["time"]["level_start_index"].values()) + S["time"]["win_correct"] + S["time"]["lives"] + S["time"]["bonus_lives"]
    if len(db) >= need:
        ok("time assez de questions", f"{len(db)} ≥ {need} (niveau 6 : index 250 + 30 bonnes + 15 erreurs max)")
    else:
        ko("time assez de questions", f"{len(db)} < {need} → IndexOutOfBounds au niveau 6")

    # ---- 4. données : mode Quran (JSON)
    qs, total = A.load_quran()
    if len(qs) < total:
        ko("quran lecture JSON complète",
           f"{total - len(qs)} entrée(s) non chargée(s) : le parsing s'arrête à la 1re entrée sans Level/rep (index {len(qs)})")
    else:
        ok("quran lecture JSON complète", f"{total} entrées")
    bylvl = collections.Counter(q["level"] for q in qs)
    for lvl in range(1, S["quran"]["levels"] + 1):
        n = bylvl.get(lvl, 0)
        (ok if n >= S["quran"]["win_correct"] else ko)(f"quran niveau {lvl}", f"{n} questions (min {S['quran']['win_correct']})")
    nomatch = [i for i, q in enumerate(qs) if q["right"] is None]
    (ko if nomatch else ok)("quran RepCorrect ∈ rep1..4", f"entrées sans réponse correspondante: {nomatch[:10]}" if nomatch else "ok")
    dups = [i for i, q in enumerate(qs) if len({A.norm(o) for o in q["options"]}) < 4]
    (ko if dups else ok)("quran options distinctes", f"entrées: {dups[:10]}" if dups else "ok")

    # ---- 5. données : mode Vrai/Faux
    tf = A.load_truefalse()
    raws = collections.Counter(q["raw"] for q in tf)
    badraw = {k: v for k, v in raws.items() if k not in ("true", "false")}
    (ko if badraw else ok)('truefalse reponse ∈ {"true","false"}', f"valeurs inattendues: {badraw}" if badraw else str(dict(raws)))
    (ok if len(tf) >= S["truefalse"]["win_correct"] else ko)("truefalse assez de questions", f"{len(tf)} (min {S['truefalse']['win_correct']})")
    seen, dupq = set(), []
    for q in tf:
        k = A.norm(q["question"])
        (dupq.append(k[:40]) if k in seen else seen.add(k))
    (warn if dupq else ok)("truefalse doublons", f"{len(dupq)} questions en double" if dupq else "aucun")

    # ---- 6. fichiers orphelins / code mort (information)
    warn("questiondif.json orphelin", "non référencé par le code (réserve de 63 questions importables)")
    return res


if __name__ == "__main__":
    for status, name, detail in run():
        print(f"[{status}] {name}: {detail}")
