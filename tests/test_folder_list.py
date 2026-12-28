"""Several game, update and DLC, and build folders (issue #546, dev.peanuts.folders): the list logic on the JVM (app/src/jvmtest's FolderListJvmTest;
skipped without a JDK), and against the sources: an install that had one folder of each keeps it (the first stays in its old key), every place that read the one
game, update or DLC folder reads the lists, the folder pickers keep their request codes, and the new text keeps UI-RULES.md."""
import re
import shutil
import subprocess
import tempfile
import unittest
from pathlib import Path

REPO = Path(__file__).resolve().parents[1]
APP = REPO / 'app/src'
PEANUTS = APP / 'main/java/dev/peanuts'
FOLDERS = PEANUTS / 'folders'


def src(rel):
    return (PEANUTS / rel).read_text(encoding='utf-8')


def between(text, start, end):
    i = text.index(start)
    return text[i:text.index(end, i)]


@unittest.skipUnless(shutil.which('javac') and shutil.which('java'), 'no JDK')
class Jvm(unittest.TestCase):
    def test_jvm(self):
        with tempfile.TemporaryDirectory(prefix='folderlist_') as t:
            subprocess.run(['javac', '-encoding', 'UTF-8', '-Xlint:all', '-Werror', '-d', t, str(FOLDERS / 'FolderList.java'),
                            str(APP / 'jvmtest/java/dev/peanuts/folders/FolderListJvmTest.java')], check=True)
            r = subprocess.run(['java', '-cp', t, 'dev.peanuts.folders.FolderListJvmTest'], capture_output=True, text=True)
            self.assertEqual(r.returncode, 0, r.stdout + r.stderr)
            self.assertRegex(r.stdout, r'^ok \d+')


class Keep(unittest.TestCase):
    def test_an_older_install_keeps_its_folders(self):
        """The one game folder and the update and DLC folders an older version kept are the lists' first entries: nothing to move, nothing lost"""
        prefs = src('PeanutsPrefs.java')
        games = between(prefs, 'public static List<String> gameDirs(Context c) {', '\n    }\n')
        self.assertIn('getString("game_dir", null)', games)
        addons = between(prefs, 'public static List<String> addonDirs(Context c) {', '\n    }\n')
        self.assertIn('p.getString("update_dir", null), p.getString("dlc_dir", null)', addons)
        self.assertIn('list(c, new String[] {"game_dir"}, "game_dirs_extra", dirs)', prefs)
        self.assertIn('list(c, new String[] {"update_dir", "dlc_dir"}, "addon_dirs_extra", dirs)', prefs)
        lst = between(prefs, 'private static void list(Context c, String[] singles, String extraKey, List<String> dirs) {', '\n    }\n')
        self.assertIn('if (i < dirs.size()) e.putString(singles[i], dirs.get(i)); else e.remove(singles[i]);', lst,
                      'the second update and DLC folder stays in dlc_dir, so 0.1.8 still finds its DLC folder (igawa6, #696)')
        self.assertIn('for (int i = singles.length; i < dirs.size(); i++) extra.put(dirs.get(i));', lst, 'the extra list starts after them')
        roots = between(prefs, 'public static List<File> roots(Context c) {', '\n    }\n')
        for f in ('gameDirs(c)', 'addonDirs(c)', 'buildDirs(c)'):
            self.assertIn(f, roots, f'the scan reads {f}')

    def test_no_reader_of_one_folder_is_left(self):
        java = list(PEANUTS.rglob('*.java')) + list((APP / 'main/java/dev/peanuts/app').glob('*.java'))
        for f in java:
            text = f.read_text(encoding='utf-8')
            self.assertNotRegex(text, r'PeanutsPrefs\.(updateDir|dlcDir)\(', f'{f.name} reads the one update or DLC folder')
            self.assertNotIn('extraFolders(', text, f'{f.name}: the first-run sheet of the two folders is gone')
        # where an import writes: the game folder that holds the game's file (PeanutsPrefs.homeFor), in every place that starts a build or estimates it
        for rel, n in (('ui/Library.java', 2), ('ui/GameSheet.java', 1), ('ui/LibraryScanner.java', 1)):
            self.assertEqual(src(rel).count('PeanutsPrefs.homeFor('), n, rel)
        scan = between(src('ui/LibraryScanner.java'), 'List<Title> scan() {', '\n    }\n')
        self.assertIn('walk(root, sources, seen)', scan, 'a folder inside another: each file once')
        share = src('build/BuildLogShare.java')
        self.assertIn('for (String gd : dev.peanuts.PeanutsPrefs.gameDirs(c)) {', share)

    def test_pickers_keep_their_request_codes(self):
        kinds = (FOLDERS / 'FolderKinds.java').read_text(encoding='utf-8')
        codes = dict(re.findall(r'new FolderKind\("(\w+)",[^;]*?"Pick [^"]+", (\d+),', kinds, re.S))
        self.assertEqual(codes, {'games': '61', 'addons': '62', 'builds': '68', 'saves': '76', 'media': '75', 'frontend': '74'})
        lib = src('ui/LibrarySettings.java')
        self.assertIn('FolderKinds.ofRequest(request)', lib)
        self.assertNotRegex(lib, r'\bREQ_(GAME|UPDATE_DIR|DLC_DIR|BUILD_DIR)\b')

    def test_settings_rows(self):
        lib = src('ui/LibrarySettings.java')
        add = between(lib, 'public static void add(Activity a, LinearLayout content)', 'private static CharSequence companionsValue')
        self.assertIn('LibraryFolders.rows(a, card);', add)
        folders = src('ui/LibraryFolders.java')
        # adopted by its canonical title (the tag), not the shown one, so a translated row is still placed
        self.assertIn('row.setTag(k.title);', folders)
        self.assertIn('SettingsPage.adopt(r, r.getTag() instanceof String ? (String) r.getTag() : titleOf(r));', folders,
                      'a row added later has its icon and explanation')
        self.assertIn('SettingsPage.drop(r);', folders)
        self.assertIn('k.hooks.removeNote(a)', folders)
        kind = (FOLDERS / 'FolderKind.java').read_text(encoding='utf-8')
        self.assertIn('Remove takes the folder off the list. The files in it stay where they are.', kind)   # the canonical note
        self.assertIn('c.getString(R.string.folder_kind_remove_note)', kind)   # shown through its resource
        en = (APP / 'main/res/values/strings.xml').read_text(encoding='utf-8')
        zh = (APP / 'main/res/values-b+zh+CN/strings.xml').read_text(encoding='utf-8')
        self.assertIn('<string name="folder_kind_remove_note">Remove takes the folder off the list. The files in it stay where they are.</string>', en)
        self.assertIn('<string name="folder_kind_remove_note">', zh)
        self.assertNotRegex(folders, r'\.delete\(\)', 'removing a folder never deletes a file')
        kinds = (FOLDERS / 'FolderKinds.java').read_text(encoding='utf-8')
        # the saves and frontend kinds override the display forms too, so their sheet text is not canonical English
        for key in ('folder_kinds_remove_note_saves', 'folder_kinds_remove_note_frontend', 'folder_kinds_access_need_saves',
                    'folder_kinds_access_need_frontend', 'folder_kinds_turn_off_saves_message', 'folder_kinds_turn_off_frontend_message',
                    'folder_kinds_saves_none_yet', 'folder_kinds_media_state_none'):
            self.assertIn('R.string.' + key, kinds, key)
        self.assertIn('removeLabel(Context c)', kinds)
        self.assertIn('aboutText(c, 3, SAVES.about)', kinds)   # sheetLine shows the packed about, not the canonical one


class Text(unittest.TestCase):
    def test_ui_rules(self):
        saves = APP / 'main/java/dev/peanuts/app/DefaultSaves.java'   # the saves folder's dialogs (#1770)
        resources = [dict(re.findall(r'<string name="([^"]+)">(.*?)</string>', (APP / rel).read_text(encoding='utf-8'), re.S))
                     for rel in ('main/res/values/strings.xml', 'main/res/values-b+zh+CN/strings.xml')]
        for f in (PEANUTS / 'ui/LibraryFolders.java', FOLDERS / 'FolderKinds.java', FOLDERS / 'FolderKind.java', saves):
            text = f.read_text(encoding='utf-8')
            # a lone "—" is DefaultSaves.when's language-neutral no-value glyph for an unknown time, not prose punctuation;
            # an em dash inside any longer literal is still banned below
            if f == saves:
                self.assertIn('return t <= 0 ? "—" :', text)
            strings = ' '.join(s for s in re.findall(r'"((?:[^"\\]|\\.)*)"', text) if s != '—')
            # the words themselves now live in strings.xml: the resources these files reference, in English and zh-CN alike
            keys = sorted(set(re.findall(r'R\.string\.(\w+)', text)))
            self.assertTrue(keys, f.name)
            shown = []
            for values in resources:
                for key in keys:
                    self.assertIn(key, values, f'{f.name}: {key} missing from a strings.xml')
                    shown.append(values[key])
            strings += ' ' + ' '.join(shown)
            for bad in ('·', '•', ' - ', '–', '—', '!', '…'):
                self.assertNotIn(bad, strings, f'{f.name}: {bad!r} in its text')
            self.assertIsNone(re.search('[\U0001F300-\U0001FAFF☀-➿]', strings), f'{f.name}: an emoji in its text')
            if f == saves:   # no word in capitals for stress (an acronym such as DLC is fine elsewhere)
                self.assertIsNone(re.search(r'\b[A-Z]{3,}\b', strings.replace('d MMM yyyy, HH:mm', '')), f'{f.name}: a word in capitals in its text')


if __name__ == '__main__':
    unittest.main()
