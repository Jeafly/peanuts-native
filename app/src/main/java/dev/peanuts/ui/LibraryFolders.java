package dev.peanuts.ui;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Environment;
import android.provider.DocumentsContract;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import dev.peanuts.app.R;
import dev.peanuts.folders.FolderKind;
import dev.peanuts.folders.FolderKinds;
import dev.peanuts.folders.FolderList;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * Every folder the app uses, in one place (issue #546): Settings › Library lists each folder as a row of its own, its kind's name over its path, and an Add
 * folder row after them. Add folder asks what is in the folder (FolderKinds.ALL), opens the system's folder picker, and comes back to the same sheet with what
 * was added, so several folders go in one after another. A folder's row opens what it is with Remove, which takes it off the list and never touches its files,
 * and for builds Make default. The first-run setup and a build that misses its DLC open the picker of one kind directly ({@link #pick}).
 */
final class LibraryFolders {
    private LibraryFolders() {}

    /** One folder added while the Add sheet was open: what it shows under Added */
    private static final class Added {
        final FolderKind kind; final String path;
        Added(FolderKind kind, String path) { this.kind = kind; this.path = path; }
    }

    private static final List<Added> added = new ArrayList<>();   // this round of the Add sheet
    private static boolean sheetOpen;                              // the Add sheet waits for the picker's answer: it opens again with it
    private static FolderKind lastKind;                            // the kind picked last in the sheet: its button has the focus when it opens again
    private static String replacing;                               // a kind of one folder (max 1): the folder its sheet's Pick another replaces
    private static Activity rowsOf;
    private static View addRow;                                    // Settings' Add folder row: the folder rows stand before it, in its card
    private static final List<View> folderRows = new ArrayList<>();

    // ---- Settings › Library: the rows ----

    /** The folder rows and Add folder, into Library's card (LibrarySettings.add) */
    static void rows(Activity a, LinearLayout card) {
        rowsOf = a;
        folderRows.clear();
        for (View r : folderRows(a)) { card.addView(r); folderRows.add(r); }
        addRow = new PUi.Setting(a, "", a.getString(R.string.settings_add_folder), Haptics.on(Haptics.Word.TICK, v -> addSheet(a))).value(addLine(a)).view;
        card.addView(addRow);
        for (FolderKind k : FolderKinds.ALL) k.hooks.rows(a, () -> refresh(a));
    }

    /** The launcher is in front again (LibrarySettings.resume): each kind may act on it */
    static void resumed(Activity a) { for (FolderKind k : FolderKinds.ALL) k.hooks.resumed(a); }

    private static List<View> folderRows(Activity a) {
        List<View> out = new ArrayList<>();
        for (FolderKind k : FolderKinds.ALL) {
            List<String> dirs = k.list(a);
            for (int i = 0; i < dirs.size(); i++) {
                String p = dirs.get(i);
                CharSequence state = state(a, k, p);
                CharSequence line = k.firstIsDefault && i == 0 ? PUi.joined(a.getString(R.string.home_cap_default), p) : p;
                View row = new PUi.Setting(a, "", title(a, k), Haptics.on(Haptics.Word.TICK, v -> folderSheet(a, k, p))).value(state == null ? line : PUi.joined(line, state)).view;
                row.setTag(k.title);   // canonical title: SettingsPage.adopt places the row by it (refresh)
                out.add(row);
            }
        }
        return out;
    }

    /** Add folder's line: what can be added, and that there can be many */
    private static CharSequence addLine(Activity a) {
        List<String> kinds = new ArrayList<>();
        boolean any = false;
        for (FolderKind k : FolderKinds.ALL) {
            if (!k.list(a).isEmpty()) any = true;
            if (!k.full(a)) kinds.add(kinds.isEmpty() ? label(a, k) : lowerFirst(label(a, k)));
        }
        String what = "";
        for (String kind : kinds) what = what.isEmpty() ? kind : a.getString(R.string.settings_where_pair, what, kind);
        return any ? more(a, 13).replace("{what}", what) : more(a, 14).replace("{what}", lowerFirst(what));
    }

    /** A label mid-sentence: its first letter small when it is a Latin capital (other scripts have no case to change) */
    private static String lowerFirst(String s) {
        return !s.isEmpty() && s.charAt(0) >= 'A' && s.charAt(0) <= 'Z' ? Character.toLowerCase(s.charAt(0)) + s.substring(1) : s;
    }

    /**
     * The folder rows again after a change, where they are now (laid into Settings › Library's Folders card, or still in the card add() built): the old ones out,
     * the new ones before Add folder, each adopted by SettingsPage (its icon, its measures, its explanation). Nothing when Settings is not this activity's
     */
    static void refresh(Activity a) {
        if (rowsOf != a || addRow == null) return;
        ((TextView) ((LinearLayout) ((LinearLayout) addRow).getChildAt(1)).getChildAt(1)).setText(addLine(a));
        ViewGroup parent = (ViewGroup) addRow.getParent();
        boolean focused = false;
        for (View r : folderRows) {
            focused |= r.hasFocus();
            SettingsPage.drop(r);
            if (r.getParent() instanceof ViewGroup) ((ViewGroup) r.getParent()).removeView(r);
        }
        folderRows.clear();
        if (parent == null) return;
        int at = parent.indexOfChild(addRow);
        for (View r : folderRows(a)) {
            parent.addView(r, at++);
            folderRows.add(r);
            SettingsPage.adopt(r, r.getTag() instanceof String ? (String) r.getTag() : titleOf(r));
        }
        if (focused) addRow.requestFocus();   // the row the focus was on is gone: it goes on Add folder, not to the page's top
    }

    private static String titleOf(View row) {
        return String.valueOf(((TextView) ((LinearLayout) ((LinearLayout) row).getChildAt(1)).getChildAt(0)).getText());
    }

    // ---- Add folder ----

    /** Settings' Add folder: what is in the folder, then the picker; again after each folder, with what was added, until Done */
    static void addSheet(Activity a) {
        if (!sheetOpen) added.clear();
        added.removeIf(x -> { for (String p : x.kind.list(a)) if (FolderList.same(p, x.path)) return false; return true; });   // a kind's step that refused it (the saves folder not changed)
        sheetOpen = false;
        Sheet.Body box = new Sheet.Body(a);
        AlertDialog[] d = new AlertDialog[1];
        List<FolderKind> open = new ArrayList<>();
        for (FolderKind k : FolderKinds.ALL) if (!k.full(a)) open.add(k);
        View focus = null;
        if (added.isEmpty()) {
            box.text(a.getString(R.string.library_folders_what_inside));
            LinearLayout card = box.group(PUi.listCard(a));
            for (FolderKind k : open) {
                PUi.Setting s = new PUi.Setting(a, "", label(a, k), Haptics.on(Haptics.Word.TICK, v -> { d[0].dismiss(); pick(a, k, true); })).value(line(a, k)).chevron(a);
                Icons.tile((TextView) s.view.getChildAt(0), k.icon);
                card.addView(s.view);
                if (focus == null || k == lastKind) focus = s.view;
            }
        } else {
            box.group(PUi.section(a, a.getString(R.string.settings_glance_added)));
            LinearLayout card = box.under(PUi.listCard(a));
            for (Added x : added) {
                PUi.Setting s = new PUi.Setting(a, "", x.path, null).value(label(a, x.kind));
                Icons.tile((TextView) s.view.getChildAt(0), x.kind.icon);
                ((TextView) ((LinearLayout) s.view.getChildAt(1)).getChildAt(0)).setSingleLine(false);   // the whole path: its end is what tells two folders apart
                s.view.setClickable(false);
                s.view.setFocusable(false);
                ImageView ok = new ImageView(a);
                ok.setImageDrawable(Icons.get(a, "check", Icons.Ink.NORMAL));
                ok.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
                s.view.addView(ok, new LinearLayout.LayoutParams(PUi.dp(a, 22), PUi.dp(a, 22)));
                card.addView(s.view);
            }
            if (!open.isEmpty()) {
                box.group(PUi.section(a, a.getString(R.string.library_folders_add_another)));
                boolean narrow = a.getResources().getConfiguration().screenWidthDp < 480;   // three labels side by side do not fit a phone held upright: one under the other
                LinearLayout row = new LinearLayout(a);
                row.setOrientation(narrow ? LinearLayout.VERTICAL : LinearLayout.HORIZONTAL);
                for (FolderKind k : open) {
                    View b = PUi.button(a, label(a, k), PUi.Kind.TONAL, Haptics.on(Haptics.Word.TICK, v -> { d[0].dismiss(); pick(a, k, true); }));
                    LinearLayout.LayoutParams lp = narrow ? new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT) : PUi.wrap();
                    if (row.getChildCount() > 0) { if (narrow) lp.topMargin = PUi.dp(a, 8); else lp.leftMargin = PUi.dp(a, 8); }
                    row.addView(b, lp);
                    if (focus == null || k == lastKind) focus = b;
                }
                box.under(row);
            }
        }
        if (!Environment.isExternalStorageManager()) {
            LinearLayout card = box.group(PUi.listCard(a));
            PUi.Setting s = new PUi.Setting(a, "", a.getString(R.string.settings_allow_file_access), Haptics.on(Haptics.Word.TICK, v -> { d[0].dismiss(); LibrarySettings.openAccessSettings(a); }))
                    .value(a.getString(R.string.library_folders_all_files_access_needed)).chevron(a);
            Icons.tile((TextView) s.view.getChildAt(0), "lock");
            card.addView(s.view);
        }
        AlertDialog.Builder b = PUi.sheet(a, a.getString(R.string.settings_add_folder), box);
        if (added.isEmpty()) b.setNegativeButton(a.getString(R.string.common_cancel), null); else b.setPositiveButton(a.getString(R.string.home_done), null);
        d[0] = b.show();
        View f = focus;
        if (f != null && !box.isInTouchMode()) box.post(f::requestFocus);
    }

    /** The system's folder picker for a kind (the Add sheet's choice, the first-run setup's steps, a build's "Add a DLC folder"); sheet: its answer opens the Add sheet again */
    static void pick(Activity a, FolderKind k, boolean sheet) {
        sheetOpen = sheet;
        lastKind = k;
        Toasts.makeText(a, pickText(a, k), Toast.LENGTH_LONG).show();
        Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE);
        i.putExtra(DocumentsContract.EXTRA_INITIAL_URI, Uri.parse("content://com.android.externalstorage.documents/document/primary%3A"));
        a.startActivityForResult(i, k.request);
    }

    /**
     * The picker's answer for a kind (LibrarySettings.result): the folder by its path into the kind's list. A folder already in it is said and not added twice.
     * Then what follows: the kind's own step (FolderKind.Hooks.added), the rows, a new scan, and the Add sheet again when it asked. tree: the folder the picker
     * gave (null for a path from Setup's chips); neither a path nor a tree: the picker was closed without a folder (the sheet still opens again, with what it had)
     */
    static void picked(Activity a, FolderKind k, String path, Uri tree) {
        boolean sheet = sheetOpen;
        sheetOpen = false;
        if (path == null && tree == null) { if (sheet) reopen(a); return; }
        if (path == null) {
            LibrarySettings.error(a, Upstream.refused(tree));
            sheetOpen = sheet;
            return;
        }
        List<String> now = k.list(a), next = new ArrayList<>();
        String old = replacing;
        replacing = null;
        if (old != null) now = FolderList.remove(now, old);
        FolderList.Added r = FolderList.add(now, path, k.max, next);
        if (r == FolderList.Added.ALREADY) {
            Haptics.play(a.getWindow().getDecorView(), Haptics.Word.REJECT);
            Toasts.makeText(a, more(a, 15).replace("{path}", FolderList.clean(path)), Toast.LENGTH_LONG).show();
            if (sheet) reopen(a);
            return;
        }
        if (r != FolderList.Added.ADDED) { if (sheet) reopen(a); return; }
        k.save(a, next);
        if (sheet) added.add(new Added(k, FolderList.clean(path)));
        k.hooks.added(a, FolderList.clean(path), () -> {
            changed(a);
            if (sheet) reopen(a);
            else if (!Environment.isExternalStorageManager()) LibrarySettings.askAccess(a, accessNeed(a, k, FolderList.clean(path)));
        });
    }

    private static void reopen(Activity a) {
        sheetOpen = true;
        if (!a.isFinishing() && !a.isDestroyed()) addSheet(a);
    }

    /** A folder list changed: Settings' rows, Library's state and a new scan */
    private static void changed(Activity a) {
        refresh(a);
        LibrarySettings.refreshRows();
        Library.changed(a);
        Library.rescan(a);
    }

    // ---- One folder ----

    /** A folder's row: its path, what it holds, Remove (the files stay) and, for a kind whose first folder is the default, Make default */
    static void folderSheet(Activity a, FolderKind k, String path) {
        Sheet.Body box = new Sheet.Body(a);
        LinearLayout card = box.group(PUi.card(a));
        card.setPadding(PUi.dp(a, 14), PUi.dp(a, 12), PUi.dp(a, 14), PUi.dp(a, 12));
        TextView p = PUi.text(a, path, 16, R.color.pn_text, 600);
        p.setTextIsSelectable(true);
        card.addView(p);
        CharSequence line = k.hooks.sheetLine(a, path);
        if (line != null && line.toString().equals(k.about)) line = about(a, k);   // a kind whose sheet line is its about, shown localized
        if (line == null) {
            String held = holds(a, k, path);
            line = held == null ? about(a, k) : a.getString(R.string.settings_sentence_pair, held, about(a, k));
        }
        PUi.add(card, PUi.small(a, line), 4);
        if (!new File(path).isDirectory() && Environment.isExternalStorageManager())
            box.note(a.getString(R.string.library_folders_folder_not_there));
        CharSequence note = removeNote(a, k);
        if (note != null) box.note(note);
        List<String> dirs = k.list(a);
        AlertDialog.Builder b = PUi.sheet(a, title(a, k), box).setPositiveButton(a.getString(R.string.settings_close), null)
                .setNeutralButton(removeLabel(a, k), (x, w) -> k.hooks.removing(a, path, () -> {
                    k.save(a, FolderList.remove(k.list(a), path));
                    Haptics.play(a.getWindow().getDecorView(), Haptics.Word.CLICK);
                    changed(a);
                }));
        if (k.firstIsDefault && dirs.size() > 1 && !FolderList.same(dirs.get(0), path))
            b.setNegativeButton(a.getString(R.string.library_folders_make_default), (x, w) -> { k.save(a, FolderList.first(k.list(a), path)); changed(a); });
        else if (k.max == 1)
            b.setNegativeButton(a.getString(R.string.library_folders_pick_another), (x, w) -> { replacing = path; pick(a, k, false); });
        b.show();
    }

    // ---- FolderKinds' canonical words, shown localized (the kinds themselves stay plain data) ----

    private static String title(Activity a, FolderKind k) {
        switch (k.key) {
            case "games": return a.getString(R.string.settings_game_folder);
            case "addons": return a.getString(R.string.settings_update_dlc_folder);
            case "builds": return a.getString(R.string.settings_build_folder);
            case "saves": return a.getString(R.string.settings_saves_folder);
            case "media": return a.getString(R.string.settings_frontend_pictures);
            case "frontend": return a.getString(R.string.settings_frontend_folder);
            default: return k.title;
        }
    }

    private static String label(Activity a, FolderKind k) {
        switch (k.key) {
            case "games": return a.getString(R.string.settings_glance_games);
            case "addons": return a.getString(R.string.library_folders_label_updates_dlc);
            case "builds": return a.getString(R.string.settings_group_builds);
            case "saves": return a.getString(R.string.game_area_saves_label);
            case "media": return a.getString(R.string.settings_frontend_pictures);
            case "frontend": return a.getString(R.string.library_folders_label_frontend);
            default: return k.label;
        }
    }

    private static String line(Activity a, FolderKind k) {
        switch (k.key) {
            case "games": return a.getString(R.string.library_folders_line_games);
            case "addons": return a.getString(R.string.library_folders_line_addons);
            case "builds": return a.getString(R.string.library_folders_line_builds);
            case "saves": return a.getString(R.string.library_folders_line_saves);
            case "media": return a.getString(R.string.library_folders_line_media);
            case "frontend": return a.getString(R.string.library_folders_line_frontend);
            default: return k.line;
        }
    }

    /** The remove button's word: Remove, or Turn off for the kinds that turn off (saves, frontend) */
    private static String removeLabel(Activity a, FolderKind k) {
        String canonical = k.hooks.removeLabel();
        if ("Remove".equals(canonical)) return a.getString(R.string.library_remove);
        if ("Turn off".equals(canonical)) return a.getString(R.string.game_common_turn_off);
        return canonical;
    }

    /** Why All files access is asked for, localized: the saves and frontend kinds' own sentences are in the packed resource, the
     *  plain kinds' through the hook's display form */
    private static String accessNeed(Activity a, FolderKind k, String path) {
        if ("saves".equals(k.key)) return more(a, 2).replace("{path}", path);
        if ("frontend".equals(k.key)) return more(a, 3).replace("{path}", path);
        return k.hooks.accessNeed(a, path).toString();
    }

    /** The folder sheet's remove note, localized: the saves and frontend kinds' own notes are in the packed resource, the plain
     *  kinds' through the hook's display form */
    private static CharSequence removeNote(Activity a, FolderKind k) {
        if ("saves".equals(k.key)) return more(a, 0);
        if ("frontend".equals(k.key)) return more(a, 1);
        return k.hooks.removeNote(a);
    }

    /** A kind's about for display, by key (FolderKind.about stays canonical): the six kinds' abouts, then their pick toasts, are
     *  packed, |-separated, in FolderKinds.ALL's order in one resource */
    private static String about(Activity a, FolderKind k) { return aboutPick(a, k, 0); }

    private static String pickText(Activity a, FolderKind k) { return aboutPick(a, k, 6); }

    private static String aboutPick(Activity a, FolderKind k, int base) {
        String[] texts = a.getString(R.string.library_folders_about_pick).split("\\|", -1);
        int at = kindIndex(k);
        if (texts.length != 12 || at < 0) return base == 0 ? k.about : k.pick;
        return texts[base + at];
    }

    private static int kindIndex(FolderKind k) {
        switch (k.key) {
            case "games": return 0;
            case "addons": return 1;
            case "builds": return 2;
            case "saves": return 3;
            case "media": return 4;
            case "frontend": return 5;
            default: return -1;
        }
    }

    /** The packed extra texts (library_folders_more_texts, |-separated; {path}, {what}, {n}, {a} and {b} are filled by the caller):
     *  0-1 the saves and frontend remove notes, 2-3 their All files access sentences, 4-6 the saves state, 7-8 the media state,
     *  9-12 the frontend state, 13-14 Add folder's line, 15 already in the list, 16-23 what a folder holds */
    private static String more(Activity a, int at) {
        String[] texts = a.getString(R.string.library_folders_more_texts).split("\\|", -1);
        return at < texts.length ? texts[at] : "";
    }

    /** A folder's state line for display: the hook's canonical words mapped where they are known (a frontend's own name as it is),
     *  anything else as the hook said it */
    private static CharSequence state(Activity a, FolderKind k, String path) {
        CharSequence canonical = k.hooks.state(a, path);
        if (canonical == null) return null;
        String s = canonical.toString();
        java.util.regex.Matcher m;
        if ("saves".equals(k.key)) {
            if (s.equals("No saves in it yet")) return more(a, 4);
            if (s.equals("Saves of 1 game")) return more(a, 5);
            if ((m = java.util.regex.Pattern.compile("Saves of (\\d+) games").matcher(s)).matches()) return more(a, 6).replace("{n}", m.group(1));
        } else if ("media".equals(k.key)) {
            if (s.equals("No ES-DE or Cocoon pictures for the Switch in it")) return more(a, 7);
            if (s.equals("Allow all files access to read it")) return more(a, 8);
        } else if ("frontend".equals(k.key)) {
            if (s.equals("Waiting for All files access. Allow it, and the games are added.")) return more(a, 9);
            if (s.equals("The folder is not there. Pick it again, or another one.")) return more(a, 10);
            if (s.equals("Could not add 1 game to the folder. Check that it can be written to, or pick another one.")) return more(a, 11);
            if ((m = java.util.regex.Pattern.compile("Could not add (\\d+) games to the folder\\. Check that it can be written to, or pick another one\\.").matcher(s)).matches())
                return more(a, 12).replace("{n}", m.group(1));
            if (s.equals("1 game")) return more(a, 16);
            if ((m = java.util.regex.Pattern.compile("(\\d+) games").matcher(s)).matches()) return more(a, 17).replace("{n}", m.group(1));
        }
        return canonical;
    }

    /** What the library found in a folder, in a few words ("9 games", "4 updates and 2 DLC", "Builds of 3 games"); null before the first scan or for none */
    private static String holds(Activity a, FolderKind k, String path) {
        List<LibraryScanner.Title> titles = Library.titlesNow();
        if (titles == null || titles.isEmpty() || !Library.scannedOnce()) return null;
        List<String> one = java.util.Collections.singletonList(path);
        int games = 0, updates = 0, dlc = 0;
        for (LibraryScanner.Title t : titles) {
            boolean game = t.base != null && FolderList.holding(one, t.base.file.getPath()) != null;
            for (LibraryScanner.Source s : t.originals) game |= FolderList.holding(one, s.file.getPath()) != null;
            if (game) games++;
            for (LibraryScanner.Source s : t.updates) if (FolderList.holding(one, s.file.getPath()) != null) updates++;
            for (LibraryScanner.Source s : t.dlcs) if (FolderList.holding(one, s.file.getPath()) != null) dlc++;
        }
        if (k == FolderKinds.BUILDS) return games == 0 ? null : more(a, games == 1 ? 21 : 22).replace("{n}", String.valueOf(games));
        if (k == FolderKinds.ADDONS) {
            if (updates == 0 && dlc == 0) return games == 0 ? null : count(a, games, 16);
            return updates == 0 ? more(a, 20).replace("{n}", String.valueOf(dlc))
                    : dlc == 0 ? count(a, updates, 18)
                    : more(a, 23).replace("{a}", count(a, updates, 18)).replace("{b}", more(a, 20).replace("{n}", String.valueOf(dlc)));
        }
        return games == 0 ? null : count(a, games, 16);
    }

    /** A count from the packed texts: at is the one form's index, at + 1 the many form's ({n} filled) */
    private static String count(Activity a, int n, int at) { return n == 1 ? more(a, at) : more(a, at + 1).replace("{n}", String.valueOf(n)); }
}
