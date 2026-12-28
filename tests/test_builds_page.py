"""Builds and the Build area: a game is built from the Build area of its page (the dialog it was is gone), and the Builds page follows every build.

The pure half runs on the JVM (app/src/jvmtest/java/dev/peanuts/build/BuildHistoryJvmTest.java: the builds that ended, their file, the time a build
takes on this device and its times for BuildPercent; BuildQueueJvmTest has the queue's new order: Move up, Move down, Build next); it is skipped without a
JDK. The source checks say that
the page, the pipeline, Home, the bottom screen, the notifications and the hooks into upstream's files keep to it."""
import shutil
import subprocess
import tempfile
import unittest
from pathlib import Path

REPO = Path(__file__).resolve().parents[1]
APP = REPO / 'app/src'
BUILD = APP / 'main/java/dev/peanuts/build'
UI = APP / 'main/java/dev/peanuts/ui'
UP = APP / 'main/java/dev/peanuts/app'
SRC = [BUILD / n for n in ('BuildHistory.java', 'BuildTime.java', 'BuildListener.java', 'BuildPercent.java')]
TEST = APP / 'jvmtest/java/dev/peanuts/build/BuildHistoryJvmTest.java'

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
    return Path(p).read_text(encoding='utf-8')


@unittest.skipUnless(shutil.which('javac') and shutil.which('java'), 'no JDK')
class HistoryJvm(unittest.TestCase):
    def test_rules(self):
        with tempfile.TemporaryDirectory() as d:
            c = subprocess.run(['javac', '-Xlint:all,-serial', '-Werror', '-encoding', 'UTF-8', '-d', d] + [str(s) for s in SRC] + [str(TEST)], capture_output=True, text=True)
            self.assertEqual(c.returncode, 0, c.stderr)
            r = subprocess.run(['java', '-cp', d, 'dev.peanuts.build.BuildHistoryJvmTest', d], capture_output=True, text=True, timeout=300)
            self.assertEqual(r.returncode, 0, r.stderr)
            self.assertEqual(r.stdout.strip(), 'ok')


class Wiring(unittest.TestCase):
    def test_no_android_in_the_history(self):
        for n in ('BuildHistory.java', 'BuildTime.java'):
            src = read(BUILD / n)
            self.assertNotIn('import android', src, n)
            self.assertNotIn('org.json', src, n)

    def test_the_percent_takes_this_devices_times(self):
        s = read(BUILD / 'BuildService.java')
        self.assertIn('percent = new BuildPercent(BuildTime.measured(h == null ? null : h.list()), ', s, "the bar plans with this device's own times")
        self.assertIn('BuildPipeline.percent(percent);', s, 'Builds › Now reads the same BuildPercent')
        p = read(BUILD / 'BuildPipeline.java')
        self.assertIn('int sp = p.stepPercent(part(s));', p, "a step's percent is BuildPercent's")
        self.assertIn('double s = p.secondsLeft();', p)
        self.assertIn('long planned = BuildPipeline.leftMs();', read(UI / 'BuildSteps.java'), 'the time left is the one the bar plans with')
        self.assertNotIn('IMPORT_END', p, 'no fixed share for the import')
        # the history keeps only what ran in this run (a Thor rebuild found its .nup and code done before: 6 s "import" of 7 GB, 4 s "code")
        self.assertIn('if (p != null) ran(r, p);', p)
        self.assertIn('double sec = s == BuildHistory.CODE ? p.seconds(BuildPercent.IDENTIFY) + p.seconds(BuildPercent.REWRITE) : p.seconds(part(s));', p)
        self.assertIn('r.ms[s] = sec > 0 ? Math.round(sec * 1000) : -1;', p, 'a step done before is no time of that step')
        self.assertIn('if (r.ms[BuildHistory.IMPORT] < 0) r.importBytes = 0;', p, 'an import that did not run measures no bytes')

    def test_the_pipeline_keeps_the_history(self):
        p = read(BUILD / 'BuildPipeline.java')
        self.assertIn('static void finish(int id, boolean ok, String message, String code) {\n        record(id);', p, 'every end of a queued build is kept')
        self.assertIn('if (h == null || it == null || !(it.ready() || it.stopped())) return;', p, 'a pause that put the game back is no end')
        self.assertIn('if (!it.ready() && at >= 0) r.ms[at] = -1;', p, 'a step a build did not finish is no time of that step')
        self.assertIn('BuildPipeline.prepareStage(si, done, total);', read(BUILD / 'Prepare.java'), "Prepare's steps reach the clock")
        self.assertIn('BuildPipeline.recordMods(id, title, name, startedAt, ok, message, code);', read(BUILD / 'ModBuildPipeline.java'), 'a build with mods ends in the history too')

    def test_the_dialog_is_gone(self):
        sheet = read(UI / 'GameSheet.java')
        self.assertNotIn('PUi.sheet(', sheet, 'the Build area is part of the page, no dialog')
        self.assertNotIn('dialog.dismiss()', sheet)
        self.assertIn('void area(LinearLayout body, Runnable again)', sheet)
        self.assertIn('Primary primary()', sheet, "the page's one yellow button of a game without a build")
        # Build anyway, Import again and Import pack: quiet ways, each with its reason
        for key, english in (('game_sheet_build_anyway', 'Build anyway'), ('game_sheet_import_again_ellipsis', 'Import again…'),
                             ('game_sheet_import_pack_ellipsis', 'Import pack…')):
            assert_string(self, key, english)
            self.assertIn(f'quietWay(a.getString(R.string.{key})', sheet)
        page = read(UI / 'GamePage.java')
        self.assertIn('case GameAreas.BUILD:', page)
        self.assertIn('if (f.sheet != null) f.sheet.area(body, f.again);', page)
        self.assertIn('if (f.scanned) return key.equals(GameAreas.BUILD) || key.equals(GameAreas.FILES) || key.equals(GameAreas.HELP);', page,
                      'a game without a build: Build, Files and Help')
        self.assertIn('BUILD = "build"', read(UI / 'GameAreas.java'))
        self.assertIn('group(BUILD, "Prepare", "Prepare again", "prism", "Preparing", "hourglass");', read(UI / 'GameAreas.java'), "upstream's Prepare rows in the Build area")
        main = read(UP / 'MainActivity.java')
        self.assertNotIn('"Build again"', main, "Files' Build again: the Build area is the place")

    def test_ways_in(self):
        main = read(UP / 'MainActivity.java')
        self.assertIn('else if (dev.peanuts.ui.BuildsPage.lay(this, content)) { gameBox = null; overlayRow = null; }', main)
        self.assertIn('dev.peanuts.ui.BuildsPage.fromIntent(this, i);', main)
        self.assertIn('if (BuildsPage.onBack(a)) return true;', read(UI / 'SettingsPage.java'), 'Back from the Builds page: Home')
        lib = read(UI / 'Library.java')
        self.assertIn('if (k.building) { k.tap = () -> BuildsPage.open(a, r.id());', lib, 'a cover that builds, waits or stopped: Builds')
        self.assertIn('GameSheet.open(a, t.titleId);', lib, "a game without a build: its page's Build area")
        assert_string(self, 'game_sheet_open_builds', 'Open Builds')
        self.assertIn('left = PUi.button(a, a.getString(R.string.game_sheet_open_builds), PUi.Kind.TONAL', lib, "Home's build card opens Builds")
        self.assertNotIn('full.add(queueCard(waiting));', lib, "Up next is the Builds page's")
        self.assertIn('i.open = () -> BuildsPage.open(a, titleId);', lib, "the bottom screen's A")
        assert_string(self, 'ingame_bottom_open_builds', 'Open Builds')
        self.assertIn('keyButton(c, "A", c.getString(R.string.ingame_bottom_open_builds)', read(UI / 'BottomPanel.java'))
        svc = read(BUILD / 'BuildService.java')
        self.assertEqual(svc.count('b.setContentIntent(openBuilds('), 4, "every build notification opens Builds")
        # each tab its own PendingIntent: extras do not tell them apart, so one request code let the newest notification's tab win for all
        self.assertIn('PendingIntent.getActivity(this, tab.equals("history") ? OPEN_HISTORY : OPEN_NOW, open,', svc)
        self.assertIn('static final int OPEN_NOW = 10, OPEN_HISTORY = 11;', svc)
        self.assertNotIn('PendingIntent.getActivity(this, 0, open', svc)
        self.assertIn('public static void openBuild(android.app.Activity act, String titleId)', read(UP / 'GamePagePort.java'))
        self.assertIn('getDeclaredMethod("onResumeViews")', read(UP / 'GamePagePort.java'), 'back on Home the file access card shows only without the access')
        ctl = read(APP / 'main/java/dev/peanuts/ctl/Ctl.java')
        self.assertIn('dev.peanuts.app.GamePagePort.openBuild(a, id);', ctl, "nav to=game: a game without a build opens at its Build area")
        self.assertIn('CtlPort.openBuilds(a, tab);', ctl, 'nav to=builds')

    def test_a_stop_at_the_companion_is_ready(self):
        page = read(UI / 'BuildsPage.java')
        assert_string(self, 'build_page_ready_without_companion', 'Ready, without its companion')
        self.assertIn('r.companionOnly() ? a.getString(R.string.build_page_ready_without_companion)', page, 'the game plays: no red Stopped for its companion')
        self.assertIn('if (x.ready() || x.companionOnly()) ready++;', page)
        self.assertIn('public boolean companionOnly() { return stopped() && stage == COMPANION; }', read(BUILD / 'BuildHistory.java'))
        # a failed Prepare with no companion chosen skips the companion step, so its stage stays Prepare's: not "Ready, without its companion" (#1442)
        service = read(BUILD / 'BuildService.java')
        self.assertIn('if (prepareFailed == null || r.companionPackage != null && !r.companionPackage.isEmpty()) stepCompanion(r, pack);', service)
        # with a companion chosen it still installs, but its progress keeps Prepare's step, so the stage never moves to the companion (#1442)
        self.assertIn('afterFailedPrepare = prepareFailed != null;', service)
        self.assertIn('if (afterFailedPrepare && "companion".equals(step)) step = "prepare";', service)
        self.assertLess(service.index('if (afterFailedPrepare && "companion".equals(step)) step = "prepare";'), service.index('BuildPipeline.queue(this).step(id, step);'), 'before the queue and the clock see the step')
        self.assertIn('else if ("prepare".equals(step)) { synchronized (CLOCK) { if (stage < BuildHistory.CODE) clockStage(BuildHistory.CODE, 0, 0); } }', read(BUILD / 'BuildPipeline.java'), '"prepare" never moves a later stage back')

    def test_builds_page(self):
        page = read(UI / 'BuildsPage.java')
        for key, english in (('build_page_tab_now', 'Now'), ('build_page_tab_history', 'History'), ('build_page_up_next', 'Up next'),
                             ('build_page_move_next', 'Build next'), ('build_page_move_up', 'Move up'), ('build_page_move_down', 'Move down'),
                             ('build_page_remove_from_queue', 'Remove from queue'), ('build_page_build_all', 'Build all…'),
                             ('build_page_stop_all', 'Stop all'), ('game_sheet_share_build_log', 'Share build log'),
                             ('library_dismiss', 'Dismiss'), ('common_resume', 'Resume'), ('library_free_up_space', 'Free up space'),
                             ('common_retry', 'Retry'), ('library_import_again_with_dlc', 'Import again with DLC'),
                             ('library_try_anyway', 'Try anyway'), ('build_page_go_on_anyway', 'Go on anyway')):
            assert_string(self, key, english)
            self.assertIn(f'R.string.{key}', page, key)
        self.assertIn('labels = {a.getString(R.string.build_page_tab_now), a.getString(R.string.build_page_tab_history)}', page, 'Now before History')
        self.assertIn('android.R.attr.progressBarStyleSmall', page, 'the step that runs turns (no hourglass)')
        self.assertEqual(EN.get('build_pages_percent'), '%1$d %%')
        self.assertEqual(ZH.get('build_pages_percent'), '%1$d %%')
        self.assertIn('else if (s == n.stage) t.setText(n.stagePercent >= 0 ? a.getString(R.string.build_pages_percent, n.stagePercent) : "");', page, 'its own percent beside it')
        self.assertIn('GamePagePort.showSettings(a, "Folders")', page, 'the build folder stays in Settings › Library: one place')
        self.assertIn('long wait = BuildQueue.startsIn(BuildPipeline.waitReason(), java.util.Calendar.getInstance());', page, "Up next's time counts the night's wait")
        self.assertTrue(EN.get('build_page_all_done_about', '').startswith('All done at about '), 'build_page_all_done_about')
        self.assertTrue(ZH.get('build_page_all_done_about'), 'build_page_all_done_about: zh-CN missing')
        self.assertIn('if (wait >= 0) head.addView(PUi.small(a, a.getString(R.string.build_page_all_done_about,', page, 'no time while the queue waits for the charger')

    def test_pause_says_what_it_does(self):
        # Pause stops the running step at once (BuildService's ACTION_PAUSE: Prepare.cancel, the packer's job paused) and holds the queue; the toast said
        # "The build pauses after its step", and on the Thor the step stopped within a second. Two lines at most: Android cuts a toast after them
        page = read(UI / 'BuildsPage.java')
        self.assertNotIn('pauses after its step', page)
        assert_string(self, 'build_page_pause_toast', 'The build stops now. Resume goes on where it stopped.')
        self.assertIn('a.getString(R.string.build_page_pause_toast)', page)

    def test_only_while_charging_and_overnight(self):
        """Settings › Library › Builds: two waits of the queue the player sets; a new build waits for them, the one that builds goes on"""
        svc = read(BUILD / 'BuildService.java')
        self.assertIn('if (PeanutsPrefs.buildOvernight(this) && !BuildQueue.night(java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY))) return BuildQueue.WAIT_NIGHT;', svc)
        self.assertIn('if (PeanutsPrefs.buildOnlyCharging(this) && !charging) return BuildQueue.WAIT_CHARGER;', svc)
        self.assertLess(svc.index('return BuildQueue.WAIT_NIGHT;'), svc.index('return BuildQueue.WAIT_CHARGER;'), 'the night first: plugging in does not end it')
        self.assertLess(svc.index('return BuildQueue.WAIT_HEAT;'), svc.index('return BuildQueue.WAIT_NIGHT;'), "heat and the battery before the player's own waits")
        self.assertIn('wakeHeld(!r.equals(BuildQueue.WAIT_BATTERY) && !r.equals(BuildQueue.WAIT_CHARGER) && !r.equals(BuildQueue.WAIT_NIGHT));', svc, 'the phone sleeps while it waits')
        self.assertIn('if (BuildQueue.WAIT_NIGHT.equals(was) && !BuildQueue.WAIT_NIGHT.equals(r)) nightAlarm(this, false);', svc, 'out of the night wait (Overnight off too): no alarm left')
        self.assertIn('nightAlarm(this, false);   // a parked queue runs again', svc, 'a new worker owns the alarm: it sets it anew if it parks again')
        self.assertIn('private static final int PARKED = NOTE + 2;', svc, "the parked wait has its own id: Android's late removal or post of NOTE raced it (Thor run)")
        self.assertIn('nm.cancel(PARKED);   // the service\'s own notification shows the wait now', svc, 'the service starts again: one notification')
        self.assertIn('if (n != null) { n.cancel(NOTE); n.cancel(PARKED); }', svc, 'unpark: the parked wait goes too')
        self.assertIn('if (worker != null) { wakeWait(); return START_STICKY; }', svc, "the alarm's start, or a changed setting, wakes the wait")
        self.assertIn('PendingIntent.getForegroundService(c, NIGHT_ALARM, run(c),', svc)
        # the night's wait parks the queue: the service ends and an exact alarm starts it again (Android 15+ counts a wait against 6 hours a day of dataSync)
        self.assertIn('&& nightAlarm(this, true)) { parked = true; return false; }', svc)
        self.assertIn('else if (am.canScheduleExactAlarms()) { am.setExactAndAllowWhileIdle(android.app.AlarmManager.RTC_WAKEUP, at, pi); return true; }', svc)
        self.assertIn('else am.setAndAllowWhileIdle(android.app.AlarmManager.RTC_WAKEUP, at, pi);', svc, 'no exact alarms: the service waits, an inexact alarm wakes it')
        self.assertIn('boolean park = parked && !cancelAll && !timedOut && !q.held() && q.next() != null && PeanutsPrefs.buildOvernight(this);', svc)
        self.assertIn('if (!park) {\n            waitReason = null;\n            nightAlarm(this, false);\n            BuildPipeline.waiting(null, 0);', svc, 'the worker ends: no alarm left')
        self.assertIn('if (!park && !timedOut && !q.held() && q.next() != null) {', svc, 'a parked queue does not run on')
        self.assertIn('n.flags &= ~Notification.FLAG_ONGOING_EVENT;\n            nm.notify(PARKED, n);', svc, 'the wait stays in the notifications, swipeable')
        self.assertIn('parkedFor != null ? waitNote(next, parkedFor)', svc, "the restart keeps the wait's notification")
        self.assertIn('else { unpark(this); stopSelf(startId); }', svc, 'Cancel all on a parked queue: its alarm goes')
        self.assertIn('if (q.next() != null && !q.held()) return;\n        nightAlarm(c, false);', svc)
        pipe = read(BUILD / 'BuildPipeline.java')
        self.assertIn('if (!BuildService.alive) { resume(ctx); return; }', pipe, 'a changed switch starts a parked queue again')
        self.assertIn('if (ok && !BuildService.alive) BuildService.unpark(ctx);', pipe)
        self.assertIn('<uses-permission android:name="android.permission.SCHEDULE_EXACT_ALARM" />', read(APP / 'main/AndroidManifest.xml'))
        lib = read(UI / 'LibrarySettings.java')
        assert_string(self, 'settings_only_while_charging', 'Only while charging')
        assert_string(self, 'settings_charging_value', 'A new build starts only while the phone charges')
        self.assertIn('a.getString(R.string.settings_only_while_charging), null).value(a.getString(R.string.settings_charging_value))', lib)
        assert_string(self, 'settings_overnight', 'Overnight')
        self.assertTrue(EN.get('settings_builds_start_from', '').startswith('Builds start from '), 'settings_builds_start_from')
        self.assertTrue(ZH.get('settings_builds_start_from'), 'settings_builds_start_from: zh-CN missing')
        self.assertIn('a.getString(R.string.settings_overnight), null).value(a.getString(R.string.settings_builds_start_from, dev.peanuts.build.BuildQueue.nightHours()))', lib)
        self.assertEqual(lib.count('dev.peanuts.build.BuildPipeline.lookAgain(a);'), 2, 'a changed switch: the wait looks again now')
        self.assertIn('dev.peanuts.build.BuildPipeline.lookAgain(a); if (on) askAlarms(a); });', lib, 'Overnight on: Android 14+ asks for exact alarms')
        self.assertIn('new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, Uri.parse("package:" + a.getPackageName()))', lib)
        self.assertIn('new Group("Builds", r("Only while charging", "battery"), r("Overnight", "sleep")),', read(UI / 'SettingsSections.java'))
        page = read(UI / 'BuildsPage.java')
        assert_string(self, 'build_page_wait_charger', 'Waiting for the charger')
        assert_string(self, 'build_page_wait_night', 'Waiting for the night')
        self.assertIn('return a.getString(R.string.build_page_wait_charger);', page)
        self.assertIn('return a.getString(R.string.build_page_wait_night);', page)
        self.assertIn('GamePagePort.showSettings(a, "Builds")', page, 'the wait card opens where to turn it off')


if __name__ == '__main__':
    unittest.main()
