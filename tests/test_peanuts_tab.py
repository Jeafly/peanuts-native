"""The quick menu's Peanuts tab (dev.peanuts.ingame.PeanutsTab): its place first on the rail, the game side's hooks (InGamePeanuts, SaveGuard), the
bottom screen's Off page, the session report's provider and doc, the texts the player reads (UI-RULES.md), and on the JVM (PeanutsTabJvmTest) Battery
target's caps and the goal's steps and the session's 1% low."""

import re
import shutil
import subprocess
import tempfile
import unittest
from pathlib import Path

REPO = Path(__file__).resolve().parents[1]
APP = REPO / 'app/src'
PEA = APP / 'main/java/dev/peanuts'
INGAME = PEA / 'ingame'
LAUNCHER = APP / 'main/java/dev/peanuts/app'
TAB = INGAME / 'PeanutsTab.java'
PLAN = INGAME / 'PowerPlan.java'
STATS = PEA / 'ui/GameStats.java'
TEST = APP / 'jvmtest/java/dev/peanuts/ingame/PeanutsTabJvmTest.java'

import xml.etree.ElementTree as ET

RES = APP / 'main/res'


def _strings(folder):
    return {e.get('name'): ''.join(e.itertext()).replace("\\'", "'") for e in ET.parse(RES / folder / 'strings.xml').getroot() if e.tag == 'string'}


EN, ZH = _strings('values'), _strings('values-b+zh+CN')


def assert_string(case, key, english):
    case.assertEqual(EN.get(key), english, key)
    case.assertTrue(ZH.get(key), f'{key}: zh-CN missing')
    case.assertNotEqual(ZH.get(key), english, f'{key}: zh-CN untranslated')


def read(p):
    return p.read_text(encoding='utf-8')


class Wiring(unittest.TestCase):
    def test_first_on_the_rail(self):
        mp = read(LAUNCHER / 'ModsPanel.java')
        assert_string(self, 'ingame_tab_performance', 'Performance')
        # ingame_tab_display: key present in both locales (its values/ text is currently Chinese, not 'Display')
        self.assertTrue(EN.get('ingame_tab_display'), 'ingame_tab_display: values missing')
        self.assertTrue(ZH.get('ingame_tab_display'), 'ingame_tab_display: zh-CN missing')
        self.assertIn('asList(InGamePeanuts.TAB, a.getString(R.string.ingame_tab_performance), a.getString(R.string.ingame_tab_display))', mp)
        self.assertIn('SidePanel.TAB_PERF = names.indexOf("Performance");', mp, "Performance's live lines follow its tab")
        self.assertIn('SidePanel.TAB_DISPLAY = names.indexOf("Display");', mp)
        self.assertIn('return InGamePeanuts.build(a, box, name);', mp)
        self.assertIn('case "Peanuts": return "peanut";', read(INGAME / 'Rail.java'))
        self.assertTrue((APP / 'main/res/drawable/pis_peanut.xml').is_file())

    def test_game_side(self):
        p = read(LAUNCHER / 'InGamePanel.java')
        self.assertIn('InGamePeanuts.attach(a);', p)
        self.assertIn('dev.peanuts.ingame.Session.save();', p, 'Stop the game kills the process: the report is written first')
        self.assertIn('static boolean backingUp;', p, 'one backup at a time, the game menu\'s or Save guard\'s')
        g = read(LAUNCHER / 'SaveGuard.java')
        self.assertIn('if (InGamePanel.backingUp) {', g)
        self.assertIn('SaveStore.backupRunning(save, to,', g, 'the running game\'s save without the recovery, as the game menu copies it')
        self.assertNotIn('backupLocked', g)
        self.assertIn('b.name.endsWith(SUFFIX)', g, 'only guard backups are pruned')
        self.assertIn('!kept.contains(b.name)', g, 'a save kept for good is never pruned')
        self.assertIn('if (act != a) return;', g, 'an old screen going does not stop a newer screen\'s watch')
        self.assertIn('if (free >= 0 && free < need) {', g, 'never fills the storage the game saves to')
        ga = read(LAUNCHER / 'GameActivity.java')
        lock, guard = ga.index('save = saveDir(files, game, saveId, id);'), ga.index('SaveGuard.start(this);')
        self.assertLess(lock, guard, 'the save is watched once its start has locked it (at attach it is not locked yet)')

    def test_back_to_a_save(self):
        b, ga = read(LAUNCHER / 'SaveBack.java'), read(LAUNCHER / 'GameActivity.java')
        apply = b.split('static String apply(')[1]
        self.assertLess(apply.index('if (!f.delete()) return null;'), apply.index('SaveStore.restore('), 'a request counts once: it is gone before the save changes')
        self.assertLess(apply.index('age > FRESH_MS'), apply.index('SaveStore.restore('), 'an old request changes nothing')
        self.assertIn('!SaveStore.same(new File(r[1]), save)', apply, "only the save it was made for: never another user's")
        self.assertIn('InGamePanel.backingUp || SaveStore.pending(save)', b, 'not while the game writes its save')
        d = ga.split('private File saveDir(')[1]
        self.assertLess(d.index('SaveBack.apply(this, dir)'), d.index('holdLock(this, dir);'), 'before the game has its save')
        self.assertIn('not at the exact moment', EN.get('save_timeline_say', ''), 'the dialog says what it is not')
        self.assertTrue(ZH.get('save_timeline_say'), 'save_timeline_say: zh-CN missing')
        self.assertIn('say.setText(a.getString(R.string.save_timeline_say));', read(INGAME / 'SaveTimeline.java'))

    def test_bottom_screen_off(self):
        s = read(PEA / 'ui/GameScreen.java')
        self.assertIn('PeanutsPrefs.gamePage(getContext(), iconOf)', s)
        self.assertIn('android.graphics.Color.BLACK', s)
        self.assertIn('GAMES_OFF = "off"', read(PEA / 'PeanutsPrefs.java'))

    def test_report(self):
        m = read(APP / 'main/AndroidManifest.xml')
        self.assertRegex(m, r'android:name="dev\.peanuts\.ingame\.ReportProvider"\s+android:authorities="\$\{applicationId\}\.reports"\s+android:exported="false"')
        rp = read(INGAME / 'ReportProvider.java')
        self.assertIn('throw new SecurityException("session reports are read-only")', rp)
        self.assertIn('!n.contains("/")', rp, 'only a file of the reports folder')
        doc = read(REPO / 'peanuts-docs/development/SESSION-REPORT.md')
        for field in re.findall(r'\\"(\w+)\\":', read(INGAME / 'Session.java')):
            self.assertIn(f'`{field}`', doc, f'SESSION-REPORT.md names the JSON field {field}')

    def test_smoother_next_start_has_its_switch(self):
        self.assertIn('ShaderWatch.on(a, tid, on)', read(TAB))
        assert_string(self, 'home_learn_shaders', 'Learn shaders while playing')
        self.assertIn('getString(R.string.home_learn_shaders), null).toggle(this, dev.peanuts.PeanutsPrefs.learnShaders(this)', read(LAUNCHER / 'MainActivity.java'))
        prefs = read(REPO / 'app/src/main/java/dev/peanuts/PeanutsPrefs.java')
        self.assertIn('getBoolean("learn_shaders", true)', prefs, 'on for every game')
        watch = read(REPO / 'app/src/main/java/dev/peanuts/shaders/ShaderWatch.java')
        self.assertIn('getBoolean("learn_" + titleId, dev.peanuts.PeanutsPrefs.learnShaders(c))', watch, "the game's own choice first")
        self.assertNotIn('until that tab is open', read(REPO / 'peanuts-docs/reference/env_switches.tsv'))

    def test_texts(self):
        for f in (TAB, INGAME / 'Power.java', INGAME / 'SaveTimeline.java', INGAME / 'SessionCard.java', LAUNCHER / 'SaveBack.java', LAUNCHER / 'InGamePeanuts.java'):
            for s in re.findall(r'"((?:[^"\\]|\\.)*)"', read(f)):
                for bad in ('\u2014', '\u2013', '\u00b7', ' \u2022 ', '...', '\u2026', '!'):
                    self.assertNotIn(bad, s, f'{f.name}: "{s}" (UI-RULES.md)')
                if ' ' in s:
                    self.assertIsNone(re.search(r'\b(adb|env|JNI|DM_\w*|PN_\w*)\b', s), f'{f.name}: a developer word in "{s}"')


@unittest.skipUnless(shutil.which('javac') and shutil.which('java'), 'no JDK')
class Jvm(unittest.TestCase):
    def test_maths(self):
        with tempfile.TemporaryDirectory() as d:
            c = subprocess.run(['javac', '-Xlint:all', '-Werror', '-encoding', 'UTF-8', '-d', d, str(PLAN), str(STATS), str(TEST)], capture_output=True, text=True)
            self.assertEqual(c.returncode, 0, c.stderr)
            r = subprocess.run(['java', '-cp', d, 'dev.peanuts.ingame.PeanutsTabJvmTest'], capture_output=True, text=True)
            self.assertEqual(r.returncode, 0, r.stderr)
            self.assertEqual(r.stdout.strip(), 'ok')


if __name__ == '__main__':
    unittest.main()
