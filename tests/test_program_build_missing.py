"""A game whose own build fits but another program of its .nup has no build yet (SONIC X SHADOW GENERATIONS built on 0.2.0, whose program 1 found no build kit:
#2666, #2603): Build answered "Already built" and never started the packer, and program n is built only after a packer run of the game's own
(PackService.nextProgram). Now both of Prepare's "nothing to do" answers start that program's job, as the on-device panel does (Ondevice.programDue).
Source checks: the code needs Android (Context, the packer service)."""
import re
import unittest
from pathlib import Path

REPO = Path(__file__).resolve().parents[1]
BUILD = REPO / 'app/src/main/java/dev/peanuts/build'
ONDEVICE = REPO / 'app/src/ondevice/java/dev/peanuts/app'

import xml.etree.ElementTree as ET

RES = REPO / 'app/src/main/res'


def _strings(folder):
    return {e.get('name'): ''.join(e.itertext()).replace("\\'", "'") for e in ET.parse(RES / folder / 'strings.xml').getroot() if e.tag == 'string'}


EN, ZH = _strings('values'), _strings('values-b+zh+CN')


def assert_string(case, key, english):
    case.assertEqual(EN.get(key), english, key)
    case.assertTrue(ZH.get(key), f'{key}: zh-CN missing')
    case.assertNotEqual(ZH.get(key), english, f'{key}: zh-CN untranslated')


def read(p):
    return Path(p).read_text(encoding='utf-8')


class ProgramBuildMissing(unittest.TestCase):
    def test_both_nothing_to_do_answers_start_the_missing_program(self):
        s = read(BUILD / 'Prepare.java')
        run = s[s.index('private File run0('):s.index('File runModded(')]
        # prepare_step_texts is a '|'-joined bundle: [4] Already built, [5] up to date, in both locales
        en_texts, zh_texts = EN.get('prepare_step_texts', '').split('|'), ZH.get('prepare_step_texts', '').split('|')
        self.assertEqual(len(en_texts), len(zh_texts), 'prepare_step_texts: en/zh entry counts differ')
        self.assertEqual(en_texts[4], 'Already built')
        self.assertEqual(en_texts[5], "The game's build is up to date, nothing to do")
        self.assertTrue(all(zh_texts[i] and zh_texts[i] != en_texts[i] for i in (4, 5)), 'prepare_step_texts: zh-CN missing/untranslated')
        for said, added, back in (('texts(R.string.prepare_step_texts)[4]);', 'Upstream.addGame(c, existing);', 'return Upstream.jobPack(existing);'),
                                  ('texts(R.string.prepare_step_texts)[5]);', 'Upstream.addGame(c, job);', 'return packDir;')):
            at = run.index(said)
            block = run[at:run.index(back, at) + len(back)]
            self.assertIn(added, block)
            self.assertLess(block.index(added), block.index('startProgramDue(r, dumpR);'), 'the game is listed first')
            self.assertLess(block.index('startProgramDue(r, dumpR);'), block.index(back), said + ' starts the program that has no build')

    def test_the_start_is_the_panels_and_never_fails_the_build(self):
        s = read(BUILD / 'Prepare.java')
        start = s[s.index('private void startProgramDue(Object dumpResult, File dump) {'):s.index('/** A valid version header alone')]
        due, remember, go = start.index('Upstream.programDue(c, dumpResult)'), start.index('Upstream.jobRemember(c, jf);'), start.index('c.startForegroundService(Upstream.packStart(c, jf));')
        self.assertLess(due, remember)
        self.assertLess(remember, go, 'remembered like the job nextProgram starts')
        self.assertIn('if (jf == null) return;', start, 'nothing when every program has a build, or the game is not a .nup')
        self.assertIn('catch (ReflectiveOperationException | RuntimeException e)', start, 'a start that fails is logged: the game itself is built')
        up = read(BUILD / 'Upstream.java')
        self.assertIn('call(k("Ondevice$Panel"), null, "programDue", new Class<?>[] {k("DumpCheck$Result"), Context.class}, dumpResult, c)', up)
        od = read(ONDEVICE / 'Ondevice.java')
        self.assertRegex(od, r'\n    private static final class Panel implements ServiceConnection \{')
        self.assertRegex(od, r'\n        static Job programDue\(DumpCheck\.Result r, Context c\) \{', 'the names Upstream reaches by reflection')
        self.assertRegex(read(ONDEVICE / 'Job.java'), r'\bfinal File file\b|\bFile file\b', 'Upstream.jobFile reads the job\'s "file"')
        self.assertIn('Job next = nextProgram(j);', read(ONDEVICE / 'PackService.java'), 'the packer still builds the next program after a run of the game\'s own')


if __name__ == '__main__':
    unittest.main()
