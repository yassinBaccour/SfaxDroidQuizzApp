"""Pilote d'appareil Android via adb (stdlib uniquement).

Principe « dynamique d'abord, coordonnées en secours » :
  * on localise par resource-id / texte dans la hiérarchie UIAutomator (`uiautomator dump`)
  * si le dump échoue (animation continue = « could not get idle state ») ou si la vue est absente,
    le scénario retombe sur des coordonnées relatives à la taille de l'écran (voir run_robot.LAYOUT).
"""
import os
import re
import shutil
import subprocess
import time
import xml.etree.ElementTree as ET
from pathlib import Path

import appdata as A


def find_adb():
    if os.environ.get("ADB"):
        return os.environ["ADB"]
    found = shutil.which("adb")
    if found:
        return found
    for base in (os.environ.get("ANDROID_HOME"), os.environ.get("ANDROID_SDK_ROOT"),
                 os.path.join(os.environ.get("LOCALAPPDATA", ""), "Android", "Sdk")):
        if base:
            p = Path(base) / "platform-tools" / ("adb.exe" if os.name == "nt" else "adb")
            if p.exists():
                return str(p)
    raise SystemExit("adb introuvable : définir la variable ADB ou ANDROID_HOME")


class Node:
    def __init__(self, el):
        a = el.attrib
        self.rid = a.get("resource-id", "").split("/")[-1]
        self.text = a.get("text", "")
        self.desc = a.get("content-desc", "")
        self.clickable = a.get("clickable") == "true"
        m = re.match(r"\[(\d+),(\d+)\]\[(\d+),(\d+)\]", a.get("bounds", "[0,0][0,0]"))
        self.x1, self.y1, self.x2, self.y2 = map(int, m.groups())

    @property
    def center(self):
        return (self.x1 + self.x2) // 2, (self.y1 + self.y2) // 2

    def __repr__(self):
        return f"<{self.rid or '-'} '{self.text[:20]}' {self.x1},{self.y1},{self.x2},{self.y2}>"


class Device:
    def __init__(self, serial=None):
        self.adb = find_adb()
        self.serial = serial or self._pick_serial()
        self.size = self._screen_size()

    # ---- adb de base
    def _raw(self, *args, timeout=60, binary=False):
        cmd = [self.adb] + (["-s", self.serial] if getattr(self, "serial", None) else []) + list(args)
        p = subprocess.run(cmd, capture_output=True, timeout=timeout)
        return p.stdout if binary else p.stdout.decode("utf-8", "replace")

    def sh(self, command, timeout=60):
        return self._raw("shell", command, timeout=timeout)

    def _pick_serial(self):
        out = subprocess.run([self.adb, "devices"], capture_output=True).stdout.decode()
        devs = [l.split()[0] for l in out.splitlines()[1:] if l.strip().endswith("device")]
        if not devs:
            raise SystemExit("aucun appareil adb connecté/autorisé")
        if len(devs) > 1:
            raise SystemExit(f"plusieurs appareils {devs} : passer --serial")
        return devs[0]

    def _screen_size(self):
        m = re.search(r"(\d+)x(\d+)", self.sh("wm size"))
        return (int(m.group(1)), int(m.group(2))) if m else (1080, 2424)

    # ---- cycle de vie de l'app
    def clear_data(self):
        self.sh(f"pm clear {A.PACKAGE}")

    def start_app(self):
        self.sh("am force-stop " + A.PACKAGE)
        self.sh("am start -n " + A.HOME_ACTIVITY)
        time.sleep(1.5)

    def pid(self):
        return self.sh(f"pidof {A.PACKAGE}").strip()

    def current_activity(self):
        out = self.sh("dumpsys activity activities | grep -m1 topResumedActivity")
        m = re.search(r"([\w.]+/[\w.$]+)", out)
        return m.group(1).split("/")[-1].split(".")[-1] if m else ""

    # ---- entrées
    def tap(self, x, y):
        self.sh(f"input tap {int(x)} {int(y)}")

    def tap_node(self, n):
        self.tap(*n.center)

    def tap_rel(self, fx, fy):
        self.tap(self.size[0] * fx, self.size[1] * fy)

    def batch_taps(self, taps, delay=0.35):
        """Plusieurs taps dans UN seul appel adb (≈ 10× plus rapide), pour les jeux chronométrés."""
        cmds = []
        for x, y in taps:
            cmds.append(f"input tap {int(x)} {int(y)}; sleep {delay}")
        self.sh("; ".join(cmds), timeout=120 + int(len(taps) * (delay + 0.5)))

    def back(self):
        self.sh("input keyevent 4")

    def screenshot(self, path):
        data = self._raw("exec-out", "screencap", "-p", binary=True)
        Path(path).write_bytes(data)

    # ---- hiérarchie
    def dump(self, retries=3):
        for _ in range(retries):
            out = self.sh("uiautomator dump /sdcard/robot_ui.xml")
            if "dumped" in out.lower():
                xml = self._raw("exec-out", "cat", "/sdcard/robot_ui.xml")
                try:
                    return [Node(e) for e in ET.fromstring(xml).iter("node")]
                except ET.ParseError:
                    pass
            time.sleep(0.4)
        return []

    @staticmethod
    def by_id(nodes, rid):
        return [n for n in nodes if n.rid == rid]

    @staticmethod
    def has_text(nodes, text):
        t = A.norm(text)
        return any(t and t in A.norm(n.text) for n in nodes)

    def wait_text(self, text, timeout=8):
        end = time.time() + timeout
        while time.time() < end:
            nodes = self.dump(retries=1)
            if self.has_text(nodes, text):
                return nodes
            time.sleep(0.4)
        return []

    # ---- état interne de l'app (APK debug → run-as)
    def prefs(self):
        xml = self.sh(f"run-as {A.PACKAGE} cat shared_prefs/preferences.xml")
        out = {}
        try:
            for e in ET.fromstring(xml):
                v = e.attrib.get("value", e.text)
                out[e.attrib["name"]] = int(v) if e.tag == "int" else (v == "true" if e.tag == "boolean" else v)
        except ET.ParseError:
            pass
        return out

    def write_prefs(self, values):
        """Pré-positionne des SharedPreferences (app arrêtée, APK debug) pour tester un état précis."""
        body = "".join(
            f'<boolean name="{k}" value="{str(v).lower()}" />' if isinstance(v, bool)
            else f'<int name="{k}" value="{v}" />' for k, v in values.items())
        xml = f"<?xml version='1.0' encoding='utf-8' standalone='yes' ?><map>{body}</map>"
        self.sh(f"echo \"{xml}\" > /data/local/tmp/robot_prefs.xml")
        self.sh(f"run-as {A.PACKAGE} mkdir -p shared_prefs")
        self.sh(f"run-as {A.PACKAGE} cp /data/local/tmp/robot_prefs.xml shared_prefs/preferences.xml")

    # ---- crash / logs
    def clear_log(self):
        self._raw("logcat", "-c")

    def crashes(self):
        log = self._raw("logcat", "-d", "-b", "crash")
        return [l for l in log.splitlines() if "FATAL EXCEPTION" in l or "ANR in" in l]
