"""Peanuts Local: the game page's Play together, its sheet and its pages (dev.peanuts.local.PlayTogether, LocalPage, LocalText; the canvas boards P1 to P10,
T3 and T4). Checks the texts against CONTRACT C8 and the boards word for word (LocalTextJvmTest: every page's sentences and which explanation each room's
state gets), the UI rules on every player-facing string (no separator glyphs, no dashes as punctuation, no emoji, no developer words), the button on both
game page layouts, the controller on every page (A, B, X, Y as the boards show them), the rooms list in the Join page, and that every start goes through
the page's own Play after arming (never a second start path). The JVM part is skipped without a JDK."""
import re
import shutil
import subprocess
import tempfile
import unittest
from pathlib import Path

REPO = Path(__file__).resolve().parents[1]
LOCAL = REPO / 'app/src/main/java/dev/peanuts/local'
PAGE = REPO / 'app/src/main/java/dev/peanuts/ui/GamePage.java'
JVM = REPO / 'app/src/jvmtest/java/dev/peanuts/local'

# C8's texts as the boards write them (P1's Host line and P6's reach sentence are the boards' words)
C8 = ['Play together', 'Host a room', 'Others on your Wi-Fi join you', 'Join a room', 'Start game',
      'In the game, open its local play. Everyone else joins from Peanuts on their device.', 'No rooms on this Wi-Fi yet',
      'Both devices need to be on the same Wi-Fi. Some Wi-Fi networks keep devices apart, often guest ones. A phone\'s hotspot works.',
      'The room is full (8 players).', 'Removed by the host.']


def strings(path):
    """The string literals of a Java file, adjacent "a" + "b" joined"""
    src = path.read_text(encoding='utf-8')
    src = re.sub(r'"\s*\+?\s*\n\s*\+?\s*"', '', src)
    return re.findall(r'"((?:[^"\\]|\\.)*)"', src)


def src(name):
    return (LOCAL / name).read_text(encoding='utf-8')


def body(text, head, end):
    return text[text.index(head):text.index(end, text.index(head))]


class Texts(unittest.TestCase):
    def test_c8_word_for_word(self):
        s = strings(LOCAL / 'LocalText.java')
        for t in C8:
            self.assertIn(t, s)

    def test_ui_rules(self):
        start = src('LocalStart.java')
        said = [re.search(r'%s = "([^"]+)"' % k, start).group(1) for k in ('NO_WIFI', 'NOT_ARMED')]
        for f in ('LocalText.java', 'PlayTogether.java', 'LocalPage.java', 'RoomsView.java', 'RoomCode.java', None):
            for t in strings(LOCAL / f) if f else said:
                if ' ' not in t:
                    continue
                self.assertNotRegex(t, '[·•–—…!]| - ', str(f) + ': ' + t)
                self.assertNotRegex(t, '[\U0001F300-\U0001FAFF✨]', str(f) + ': ' + t)
                self.assertNotRegex(t, r'\b(env|JNI|hook|DM_)\b', str(f) + ': ' + t)
                self.assertNotRegex(t, r'\bLoading\b', str(f) + ': ' + t)   # loading is shown, not written


class Wiring(unittest.TestCase):
    def test_tile_after_the_areas(self):
        # one tile in the grid on both layouts (hub), not a button under Play: Play keeps its place while the pack is read
        p = PAGE.read_text(encoding='utf-8')
        self.assertNotIn('PlayTogether.add(', p)
        hub = body(p, 'private static void hub(', '\n    }\n')
        self.assertIn('View local = localTile(a, f, upright);', hub)
        self.assertLess(hub.index('tiles.add(tile(a, GameAreas.area(key)'), hub.index('if (local != null) tiles.add(local);'))
        self.assertLess(hub.index('if (local != null) tiles.add(local);'), hub.index('GameAreas.ADVANCED), got.line(GameAreas.ADVANCED), true'))
        tile = body(p, 'private static View localTile(', '\n    }\n')
        self.assertIn('dev.peanuts.local.PlayTogether.offered(f.titleId, f.packDir, ', tile)
        self.assertIn('dev.peanuts.local.PlayTogether.open(a, f.titleId, f.name, f.gameDir, f.packDir, f.play)', tile)
        self.assertIn('again.run();', tile)   # a pack read only now: the page lays again with the tile
        self.assertIn('if (localTile != null && isIn(now, localTile)) { explainLocal(); return true; }', p)
        self.assertIn('TILE = "Peanuts Local", TILE_LINE = "Play together on this Wi-Fi"', src('LocalText.java'))

    def test_one_check_for_page_and_card(self):
        s = src('PlayTogether.java')
        self.assertIn('public static Boolean offered(String titleId, String packDir, Runnable known) {', s)
        self.assertIn('ldn = LdnGames.offered(titleId, new File(packDir));', s)
        # whoever asks while the main is read is told too: a page that laid again meanwhile gets its tile (seen on the AYN Thor)
        self.assertIn('if (waiting != null) { waiting.add(known); return null; }', s)
        self.assertIn('for (Runnable r : READING.remove(key)) r.run();', s)
        # one reader thread for every main image, not a thread each (#1225): a library of games read at once held one image's tables per thread
        body = s[s.index('public static Boolean offered(String titleId, String packDir, Runnable known) {'):]
        body = body[:body.index('\n    }\n')]
        self.assertIn('READ.execute(() -> {', body)
        self.assertNotIn('new Thread(', body)
        self.assertIn('ExecutorService READ = java.util.concurrent.Executors.newSingleThreadExecutor(', s)
        self.assertNotIn('LdnGames.offered(', (PAGE.parent / 'CardRooms.java').read_text(encoding='utf-8'))

    def test_sheet_entry_stays(self):
        # Home's card (ui-surfaces) builds a Game and opens the sheet: both stay as they are
        s = src('PlayTogether.java')
        self.assertIn('    static void sheet(Activity a, Game g) {', s)
        self.assertIn('Game(String titleId, String name, File gameDir, File packDir, Runnable play)', s)

    def test_start_goes_through_the_pages_play(self):
        s = src('PlayTogether.java')
        start = body(s, 'private static void start(', '\n    }\n')
        self.assertIn('if (!LocalStart.arm(a, g.titleId, join)) {', start)
        self.assertLess(start.index('LocalStart.arm(a, g.titleId, join)'), start.index('done.run();'))
        self.assertLess(start.index('done.run();'), start.index('g.play.run();'))
        self.assertEqual(s.count('g.play.run();'), 1)
        self.assertNotIn('startActivity', s)
        self.assertNotIn('LocalStart.arm(', s.replace(start, ''))   # no other path arms a start

    def test_rooms_nearby_in_the_join_page(self):
        p = src('PlayTogether.java')
        join = body(p, 'private static void join(', '\n    }\n')
        self.assertIn('RoomsView.create(a, g.titleId, picked, details::show)', join)   # T3: the details beside the list
        self.assertIn('RoomsView.create(a, g.titleId, picked)', join)                 # C7's entry point on a phone
        self.assertLess(join.index('p.main.addView(list[0]'), join.index('LocalText.CODE_FIELD'), 'the list above the code field')
        self.assertIn('else room(a, g, list[0], room, room.open(), to, p::close);', join)   # P7: a room picked opens its page (reached when open)
        self.assertNotIn('PL-ROOMS MERGE', p)

    def test_p1_counts_this_titles_rooms(self):
        sheet = body(src('PlayTogether.java'), 'static void sheet(', '\n    }\n')
        self.assertIn('LocalText.nearby(RoomBrowser.nearby(rooms, titleId))', sheet)
        self.assertIn('d[0].setOnDismissListener(x -> browse.stop());', sheet)
        self.assertIn('browse.start();', sheet)
        self.assertIn('PUi.chip(a, a.getString(LdnGames.tested(titleId) ? R.string.online_tested : R.string.online_not_tested_yet))', sheet)   # "Tested" / "Not tested yet" in the resources
        n = body(src('RoomBrowser.java'), 'public static int nearby(', '\n    }\n')
        self.assertIn('f.txt.version == RoomTxt.VERSION && f.txt.titleId != null && f.txt.titleId.equalsIgnoreCase(titleId)', n)   # whatever version or mods

    def test_hotspot_guide_from_the_hotspot_sentence(self):
        self.assertIn('LocalPage.note(a, "info", LocalTextUi.get(a, LocalText.HOTSPOT), v -> hotspot(a))', src('PlayTogether.java'))

    def test_beacon_in_the_game_process(self):
        s = src('LocalStart.java')
        start = s[s.index('private static void beaconStart('):s.index('static void wifiLock(')]
        self.assertIn('RoomBrowser.local(app, host.titleId, false)', start)   # main's build and the display version read off the main thread
        self.assertIn('display = host.display != null ? host.display : here.display;', start)
        self.assertIn('RoomBeacon.start(app, host.titleId, build, display, host.mods, host.nickname);', start)
        self.assertNotIn('RoomBeacon.stop', s)   # the beacon and the Wi-Fi lock end with the process, not with the game's screen (GameReturn closes and opens it again)
        self.assertNotIn('registerActivityLifecycleCallbacks', s)
        self.assertNotIn('PL-ROOMS MERGE', s)


class Controller(unittest.TestCase):
    """A, B, X and Y as the boards show them; the face buttons only while a controller is connected, as the bottom screen's"""

    def test_page_keys(self):
        p = src('LocalPage.java')
        key = body(p, 'private boolean key(', '\n    }\n')
        self.assertIn('if (code == KeyEvent.KEYCODE_BUTTON_B) {', key)
        self.assertIn('if (e.getAction() == KeyEvent.ACTION_UP && !e.isCanceled()) d.cancel();', key)   # B: as the system back and the arrow
        self.assertIn('b.performClick()', key)
        self.assertIn('faces.put(KeyEvent.KEYCODE_BUTTON_X, b);', p)
        self.assertIn('faces.put(KeyEvent.KEYCODE_BUTTON_Y, b);', p)
        self.assertIn('pad = Pads.connected(a);', p)
        self.assertIn('if (key == null || !pad) return;', p)   # no face without a controller
        self.assertIn('new BottomPanel.KeyGlyph(', p)
        self.assertIn('PUi.back(a, Feel.button(v -> d.cancel()))', p)
        self.assertIn('d.setOnCancelListener(x -> { if (back != null) back.run(); });', p)
        self.assertIn('Class.forName("dev.peanuts.app.PadFocus").getDeclaredMethod("watch", Window.class)', p)   # the focus frame

    def test_each_page_has_the_boards_buttons(self):
        t = src('PlayTogether.java')
        host = body(t, 'private static void host(', '\n    }\n')
        self.assertIn('p.button(p.keys, "A", LocalTextUi.get(a, LocalText.START), PUi.Kind.PRIMARY', host)          # P2, T4
        self.assertIn('if (p.wide) p.button(p.keys, "X", LocalTextUi.get(a, LocalText.RENAME)', host)               # T4
        self.assertIn('p.backButton(p.keys);', host)                                            # B
        self.assertIn('link(a, LocalTextUi.get(a, LocalText.CHANGE), ', host)                                       # P2's Change
        join = body(t, 'private static void join(', '\n    }\n')
        self.assertIn('p.button(code, "A", LocalTextUi.get(a, LocalText.JOIN_BUTTON), PUi.Kind.PRIMARY', join)      # P4
        self.assertIn('p.button(p.keys, "Y", LocalTextUi.get(a, LocalText.CODE_BUTTON), PUi.Kind.TONAL', join)      # P3
        self.assertIn('p.button(p.keys, "A", LocalTextUi.get(a, LocalText.START_AND_JOIN), PUi.Kind.PRIMARY', join) # T3
        self.assertIn('p.button(p.keys, "Y", LocalTextUi.get(a, LocalText.CODE_SHORT), PUi.Kind.TONAL', join)       # T3
        room = body(t, 'private static void room(', '\n    }\n')
        self.assertIn('p.button(p.keys, "A", LocalTextUi.get(a, LocalText.START), PUi.Kind.PRIMARY', room)          # P7
        self.assertIn('p.backButton(p.keys);', room)
        self.assertIn('p.backButton(p.keys);', body(t, 'static void hotspot(', '\n    }\n'))   # P10
        self.assertIn('LocalPage.keys(d[0]);', body(t, 'static void sheet(', '\n    }\n'))     # P1: B closes

    def test_display_mapping_explain_no_wifi_join_error_steps(self):
        """7B1-2 A: canonical English stays in LocalText/LocalStart/RoomCode (and for ctl); only the shown text maps"""
        page, together, ui = src('LocalPage.java'), src('PlayTogether.java'), src('LocalTextUi.java')
        players = (REPO / 'app/src/main/java/dev/peanuts/ingame/PlayersTab.java').read_text(encoding='utf-8')
        explain = body(page, 'static void explain(', '\n    }\n')
        for shown in ('LocalTextUi.get(a, w.title)', 'LocalTextUi.get(a, w.text)',
                      'LocalTextUi.get(a, LocalText.BACK)', 'LocalTextUi.get(a, LocalText.TRY_AGAIN)'):
            self.assertIn(shown, explain)
        self.assertNotIn('.setTitle(w.title)', explain)
        self.assertIn('button(into, "B", LocalTextUi.get(a, LocalText.BACK)', page)   # backButton: online_back via the map
        self.assertNotIn('"Back"', page)
        self.assertIn('TEXT.put(LocalText.BACK, R.string.online_back)', ui)
        # NO_WIFI: shown mapped in both places, canonical constant untouched
        self.assertIn('PUi.body(a, LocalTextUi.get(a, LocalStart.NO_WIFI))', together)
        self.assertIn('LocalTextUi.get(c, LocalStart.NO_WIFI)', players)
        self.assertIn('TEXT.put(LocalStart.NO_WIFI, R.string.local_no_wifi_line)', ui)
        # joinError: every canonical sentence RoomCode can return has a TEXT entry; shown mapped, logic canonical
        room_code = src('RoomCode.java')
        for sentence, key in [
                ("Type the room code or the address the host sees.", 'local_join_error_empty'),
                ("That address is not complete. It looks like 192.168.x.y.", 'local_join_error_address_incomplete'),
                ("That address is on the internet, not on this Wi-Fi.", 'local_join_error_address_internet'),
                ("That code has a letter codes don't use. Check it with the host.", 'local_join_error_bad_letter'),
                ("That's an online room code. Online play comes later.", 'local_join_error_online_code'),
                ("Room codes have 5 to 12 characters.", 'local_join_error_code_length'),
                ("That isn't a room code. Check it with the host.", 'local_join_error_not_code')]:
            self.assertIn('"%s"' % sentence, room_code)   # canonical source
            self.assertIn('TEXT.put("%s", R.string.%s)' % (sentence, key), ui)
        self.assertIn('error.setText(why == null ? "" : LocalTextUi.get(a, why))', together)
        self.assertIn('codeLine = at != null ? LocalText.codeAdded(RoomCode.encode(at.ip, at.port)) : error;', players)   # canonical: nearbyKey
        self.assertIn('text(c, LocalTextUi.get(c, codeLine)', players)
        # hostSteps/joinSteps: rebuilt from the existing step resources, before the generic open pattern
        for res in ('local_host_steps_1', 'local_host_steps_2', 'local_host_steps_3', 'local_open_default',
                    'local_open_named', 'local_join_steps_2', 'local_join_steps_3', 'local_join_the_host',
                    'local_join_step_where'):
            self.assertIn('R.string.' + res, ui)
        self.assertLess(ui.index('look for rooms'), ui.index('"In (.+), open (.+)"'))
        patterns = [m.replace('\\\\', '\\') for m in re.findall(r'match\(canonical, "((?:[^"\\]|\\.)*)"\)', ui)]
        def only(fragment):
            found = [pat for pat in patterns if fragment in pat]
            self.assertEqual(len(found), 1, fragment)
            return found[0]
        host = [pat for pat in patterns if 'The room stays open' in pat]
        self.assertEqual(len(host), 2)
        named = re.fullmatch([pat for pat in host if ': (.+)' in pat][0],
                             'After the game starts, open its local play. In Mario Kart: Wireless Play. The room stays open '
                             'while the game runs. If this screen turns off, everyone leaves the room.')
        self.assertEqual(named.groups(), ('Mario Kart', 'Wireless Play'))
        self.assertIsNotNone(re.fullmatch([pat for pat in host if ': (.+)' not in pat][0],
                             'After the game starts, open its local play. The room stays open while the game runs. '
                             'If this screen turns off, everyone leaves the room.'))
        self.assertIsNotNone(re.fullmatch(only('In the game, open its local play and look'),
                                          'In the game, open its local play and look for rooms.'))
        step2 = re.fullmatch(only('open (.+) and look for rooms'),
                             'In Mario Kart, open Wireless Play and look for rooms.')
        self.assertEqual(step2.groups(), ('Mario Kart', 'Wireless Play'))
        step3 = re.fullmatch(only("Pick (.+)'s session"), "Pick the host's session. Your name in the game is Mia.")
        self.assertEqual(step3.groups(), ('the host', 'game', 'Mia'))   # -> local_join_the_host / local_join_step_where
        step3 = re.fullmatch(only("Pick (.+)'s session"), "Pick Lena's session. Your name in the race is Mia.")
        self.assertEqual(step3.groups(), ('Lena', 'race', 'Mia'))

    def test_dialogs_take_b(self):
        p = src('LocalPage.java')
        keys = body(p, 'static void keys(AlertDialog d) {', '\n    }\n')
        self.assertIn('if (code != KeyEvent.KEYCODE_BUTTON_B) return false;', keys)
        self.assertIn('x.cancel();', keys)
        for f in ('PlayTogether.java', 'RoomsView.java', 'LocalPage.java'):
            s = src(f)
            for m in re.finditer(r'AlertDialog (\w+) = (?:b|new AlertDialog\.Builder)', s):
                self.assertIn('LocalPage.keys(%s)' % m.group(1) if f != 'LocalPage.java' else 'keys(%s)' % m.group(1), s, f + ': ' + m.group(1))

    def test_unjoinable_rooms_explain(self):
        v = src('RoomsView.java')
        self.assertIn('else if (onFocus == null) LocalPage.explain(a, why(room), null);', v)   # P6 instead of nothing
        self.assertIn('else LocalPage.explain(a, LocalText.unreached(room.name), () -> pick(room, mark, wait));', v)   # P6's Try again

    def test_room_not_open_yet_starts_without_probe(self):
        """The host takes connections only once its game opens the room: a room not open yet is never probed, never shown as reached, and A starts"""
        p = src('PlayTogether.java')
        details = body(p, 'private static final class Details', '\n    }\n')
        show = body(details, 'void show(', '\n        }\n')
        self.assertLess(show.index('if (r.open()) {'), show.index('RoomBrowser.reachable(r.host, r.port)'))   # T3's focus probe only for an open room
        self.assertIn('} else PUi.add(box, PUi.small(a, LocalTextUi.get(a, LocalText.notOpen(LdnGames.play(g.titleId), r.name))), 8);', show)
        pick = body(p, 'void pick() {', '\n        }\n')
        self.assertLess(pick.index('if (!r.open()) {'), pick.index('p.busy(true);'))   # T3's A: no probe, no wait
        self.assertIn('if (to != null) start(a, p, g, to, p::close);', pick)
        room = body(p, 'private static void room(', '\n    }\n')
        self.assertIn('if (reached) PUi.add(card, LocalPage.check(a, LocalTextUi.get(a, LocalText.REACHED), LocalTextUi.get(a, LocalText.JUST_NOW)), 12);', room)
        self.assertIn('else PUi.add(card, PUi.small(a, LocalTextUi.get(a, LocalText.notOpen(LdnGames.play(g.titleId), r.name))), 12);', room)
        self.assertIn('room(a, g, list, RoomsView.find(list, to.host(), to.port), true, to, closeJoin)', p)   # a code that answered is reached
        self.assertIn('.setNeutralButton(a.getString(R.string.local_start_anyway), (x, w) -> start(a, p, g, to, closeJoin))', p)   # a code that does not answer keeps its choice
        self.assertIn('.setMessage(LocalTextUi.get(a, LocalText.REACH))', p)   # canonical text is display-mapped, not shown raw
        self.assertIn('.setPositiveButton(LocalTextUi.get(a, LocalText.TRY_AGAIN)', p)
        self.assertIn('.setNegativeButton(LocalTextUi.get(a, LocalText.BACK), null)', p)
        self.assertNotIn('R.string.local_start_and_join), (x, w) -> start(a, p, g, to, closeJoin)', p)   # "Start anyway" is its own key


@unittest.skipUnless(shutil.which('javac') and shutil.which('java'), 'no JDK')
class Jvm(unittest.TestCase):
    def test_local_text(self):
        srcs = [LOCAL / n for n in ('LocalText.java', 'RoomCompat.java', 'RoomTxt.java', 'RoomState.java', 'LdnGames.java')] + [JVM / 'LocalTextJvmTest.java']
        with tempfile.TemporaryDirectory() as t:
            r = subprocess.run(['javac', '-Xlint:all', '-Werror', '-encoding', 'UTF-8', '-d', t, *map(str, srcs)], capture_output=True, text=True)
            self.assertEqual(r.returncode, 0, r.stdout + r.stderr)
            r = subprocess.run(['java', '-cp', t, 'dev.peanuts.local.LocalTextJvmTest'], capture_output=True, text=True)
            self.assertEqual(r.returncode, 0, r.stdout + r.stderr)
            self.assertEqual(r.stdout.strip(), 'ok')


if __name__ == '__main__':
    unittest.main()
