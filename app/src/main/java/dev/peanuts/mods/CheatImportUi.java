package dev.peanuts.mods;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.net.Uri;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import dev.peanuts.app.CheatsBridge;
import dev.peanuts.app.R;
import dev.peanuts.ui.Feel;
import dev.peanuts.ui.Icons;
import dev.peanuts.ui.PUi;
import dev.peanuts.ui.Sheet;

/**
 * Mods &amp; Cheats › Add (SPEC-mod-menu.md, Package B 2): a file (.zip or .txt) or a folder from this device, read off the UI thread
 * (CheatImport), then one dialog in the app's AlertDialog look: the cheats for the game's version ("Add cheats"), or why not (another version, another game, no
 * build named, nothing found). A pick with romfs or exefs folders, or with files and no cheats at all, is a mod: it goes to the mod import (ModsSection) on the page's Mods tab. Nothing is downloaded.
 * The pickers' results come back through MainActivity.onActivityResult → dev.peanuts.ui.LibrarySettings.result → {@link #result}.
 */
public final class CheatImportUi {
    private CheatImportUi() {}

    public static final int REQ_FILE = CheatsBridge.REQ_FILE, REQ_FOLDER = CheatsBridge.REQ_FOLDER;   // the cheat rows' codes: this page replaces those rows
    private static final int REQ_SAVE = 93;
    private static boolean waiting;   // a pick of this page is open (the rows' sheet uses the same codes)
    private static String saving;     // the source whose zip the open picker is for

    /** Add: a file or a folder */
    public static void add(Activity a, String titleId) {
        Sheet.Body box = new Sheet.Body(a);
        AlertDialog[] d = new AlertDialog[1];
        box.text(a.getString(R.string.cheats_import_intro));
        PUi.Setting file = new PUi.Setting(a, "", a.getString(R.string.game_sheet_add_a_file), Feel.row(v -> { d[0].dismiss(); pick(a, false); })).value(".zip / .txt").chevron(a);
        Icons.tile((TextView) file.view.getChildAt(0), "list");
        box.row(file.view);
        PUi.Setting folder = new PUi.Setting(a, "", a.getString(R.string.amiibo_folder), Feel.row(v -> { d[0].dismiss(); pick(a, true); })).value(a.getString(R.string.cheats_import_folder_value)).chevron(a);
        Icons.tile((TextView) folder.view.getChildAt(0), "folder");
        box.row(folder.view);
        d[0] = PUi.sheet(a, a.getString(R.string.cheats_import_add_title), box).setNegativeButton(a.getString(R.string.common_cancel), null).create();
        Feel.dialog(d[0]);
        d[0].show();
    }

    private static void pick(Activity a, boolean folder) {
        Intent i = folder ? new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE) : new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("*/*")
                .putExtra(Intent.EXTRA_MIME_TYPES, new String[] {"application/zip", "application/x-zip-compressed", "text/plain", "application/octet-stream"});
        i.putExtra(android.provider.DocumentsContract.EXTRA_INITIAL_URI, Uri.parse("content://com.android.externalstorage.documents/document/primary%3A"));
        try { waiting = true; a.startActivityForResult(i, folder ? REQ_FOLDER : REQ_FILE); }
        catch (android.content.ActivityNotFoundException e) { dev.peanuts.ui.Toasts.makeText(a, a.getString(R.string.kit_import_no_picker), Toast.LENGTH_LONG).show(); }
    }

    /** A source's sheet › Save as a ZIP: the system's file picker makes the file, named as the source so an import names it the same ({@link #save}) */
    static void saveZip(Activity a, CheatSources.Source s) {
        saving = s.id;
        Intent i = new Intent(Intent.ACTION_CREATE_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("application/zip")
                .putExtra(Intent.EXTRA_TITLE, s.name.replaceAll("[\\\\/:*?\"<>|\\p{Cntrl}]", "-") + ".zip");
        try { a.startActivityForResult(i, REQ_SAVE); }
        catch (android.content.ActivityNotFoundException e) { dev.peanuts.ui.Toasts.makeText(a, a.getString(R.string.kit_import_no_picker), Toast.LENGTH_LONG).show(); }
    }

    /** The zip is made whole before the picked file is opened, so a source that cannot be read leaves no half zip */
    private static void save(Activity a, Uri to) {
        CheatsPage.Game g = CheatsPage.shown();
        CheatSources.Source s = g == null || saving == null ? null : CheatSources.find(CheatsBridge.folder(a, g.titleId), saving);
        saving = null;
        if (s == null) { dev.peanuts.ui.Toasts.makeText(a, a.getString(R.string.cheats_import_not_saved_reopen), Toast.LENGTH_LONG).show(); return; }
        android.content.Context app = a.getApplicationContext();
        new Thread(() -> {
            String msg;
            ByteArrayOutputStream zip = new ByteArrayOutputStream();
            try {
                int n = CheatSources.exportSource(zip, g.titleId, s);
                try (OutputStream os = app.getContentResolver().openOutputStream(to, "wt")) {
                    if (os == null) throw new IOException("the folder took no file");
                    zip.writeTo(os);
                }
                msg = app.getString(R.string.cheats_import_saved, CheatsPage.count(app, n, "file"), s.name);
            } catch (IOException | RuntimeException e) {
                android.util.Log.w("peanuts", "cheats: save a source: " + e);
                msg = app.getString(R.string.cheats_import_not_saved_write, s.name);
            }
            String fm = msg;
            new android.os.Handler(android.os.Looper.getMainLooper()).post(() -> dev.peanuts.ui.Toasts.makeText(app, fm, Toast.LENGTH_LONG).show());
        }, "peanuts-cheats-save").start();
    }

    /** LibrarySettings.result (Mods & Cheats' pickers, asked before CheatsBridge's): true when the request was Add's or Save's, the ones this page started */
    public static boolean result(Activity a, int request, int result, Intent data) {
        if (request == REQ_SAVE) {
            if (result == Activity.RESULT_OK && data != null && data.getData() != null) save(a, data.getData());
            return true;
        }
        if (request != REQ_FILE && request != REQ_FOLDER || !waiting) return false;
        waiting = false;
        if (result != Activity.RESULT_OK || data == null || data.getData() == null) return true;
        CheatsPage.Game g = CheatsPage.shown();
        if (g == null) { dev.peanuts.ui.Toasts.makeText(a, a.getString(R.string.cheats_import_open_again_add), Toast.LENGTH_LONG).show(); return true; }
        Uri u = data.getData();
        boolean folder = request == REQ_FOLDER;
        CheatPick.read(a, u, folder, g.titleId, CheatsBridge.builds(g.titleId, g.packDir), a.getString(R.string.cheats_import_add_title), r -> {
            if (r.error != null) { Feel.refused(a); message(a, a.getString(R.string.mods_not_added), r.error); return; }
            decide(a, g, r.found, r.name == null ? a.getString(R.string.cheats_import_it) : r.name, r.from, u, r.display, folder);
        });
        return true;
    }

    /** One dialog for what the pick holds */
    static void decide(Activity a, CheatsPage.Game g, CheatImport.Found f, String what, String from, Uri u, String display, boolean folder) {
        String build = CheatsBridge.builds(g.titleId, g.packDir).stream().findFirst().orElse(null);
        String version = build == null ? null : CheatsBridge.version(g.titleId, build);
        String yours = version != null ? version : a.getString(R.string.mods_your_version);
        if (!CheatSources.FROM_FILE.equals(from) && f.noCheatsButFiles()) f.mod = true;   // the mod import says what it can take ("No cheats in it" did not, #3373)
        String kind = folder ? a.getString(R.string.settings_folder) : CheatSources.FROM_ZIP.equals(from) ? a.getString(R.string.cheat_import_ui_kind_zip) : a.getString(R.string.cheats_import_kind_file);
        if (f.mod) {   // romfs or exefs: the mod import, which takes a mod's cheats along
            if (!CheatsPage.showMods() || !dev.peanuts.settings.ModsSection.installPicked(a, u, display, folder)) dev.peanuts.ui.Toasts.makeText(a, a.getString(R.string.cheats_import_open_again_install_mod), Toast.LENGTH_LONG).show();
            return;
        }
        if (build == null) { message(a, a.getString(R.string.settings_mods_build_first), a.getString(R.string.cheats_build_unknown_note)); return; }
        File folderOf = CheatsBridge.folder(a, g.titleId);
        if (!f.forGame.isEmpty()) {
            for (CheatImport.Hit h : f.forGame) {
                CheatSources.Source same = CheatSources.sameAs(folderOf, h.bid, h.text);
                if (same != null && f.forGame.size() == 1) { message(a, a.getString(R.string.cheats_import_added_already), a.getString(R.string.cheats_import_same_cheats, same.name)); return; }
            }
            int n = f.cheats();
            List<String[]> lines = new ArrayList<>();
            lines.add(new String[] {"check", a.getString(R.string.cheats_count_for_version, CheatsPage.count(a, n, "cheat"), yours),
                    f.groups() > 0 ? a.getString(R.string.kit_download_stop_lead, a.getString(R.string.cheats_import_build_built_from, CheatsPage.shortBuild(build)), a.getString(R.string.library_sentence, CheatsPage.count(a, f.groups(), "group"))) : a.getString(R.string.cheats_import_build_built_from, CheatsPage.shortBuild(build))});
            if (f.unsupported() > 0) lines.add(new String[] {"info", a.getString(R.string.cheats_unsupported_not_supported, CheatsPage.count(a, f.unsupported(), "cheat")),
                    a.getString(R.string.cheats_import_unsupported_note)});
            if (f.restores()) lines.add(new String[] {"info", a.getString(R.string.cheats_restore_left_out), a.getString(R.string.cheats_import_restore_note)});
            if (!f.otherVersion.isEmpty()) lines.add(new String[] {"info", a.getString(R.string.cheats_import_files_another_version, CheatsPage.count(a, f.otherVersion.size(), "file")),
                    a.getString(R.string.cheats_import_kept_note)});
            if (!folder && CheatSources.FROM_ZIP.equals(from)) lines.add(new String[] {"info", a.getString(R.string.cheats_import_no_mods_zip), a.getString(R.string.cheats_import_no_mods_zip_note)});
            dialog(a, a.getString(R.string.cheats_import_add_cheats_title), a.getString(R.string.library_sentence, version != null ? a.getString(R.string.kit_download_stop_lead, a.getString(R.string.cheats_import_lead, what, g.name), version) : a.getString(R.string.cheats_import_lead, what, g.name)), lines,
                    a.getString(R.string.common_cancel), null, a.getString(R.string.cheats_import_add_count, CheatsPage.count(a, n, "cheat")), () -> take(a, f, from, n));
            return;
        }
        if (!f.otherVersion.isEmpty()) {
            List<String> theirs = new ArrayList<>();
            int n = 0;
            for (CheatImport.Hit h : f.otherVersion) { if (!theirs.contains(CheatsPage.shortBuild(h.bid))) theirs.add(CheatsPage.shortBuild(h.bid)); n += h.cheats(); }
            List<String[]> lines = new ArrayList<>();
            lines.add(new String[] {"warning", a.getString(R.string.cheats_import_in_kind_build, kind, String.join(", ", theirs)),
                    a.getString(R.string.cheats_import_your_game_none, yours, CheatsPage.shortBuild(build), CheatsPage.count(a, n, "cheat"))});
            lines.add(new String[] {"info", a.getString(R.string.cheats_import_look_for, yours), a.getString(R.string.cheats_import_file_named, build)});
            dialog(a, a.getString(R.string.cheats_import_other_version_title), a.getString(R.string.cheats_import_other_version_lead), lines,
                    a.getString(R.string.cheats_import_keep_anyway), () -> take(a, f, from, 0), a.getString(R.string.common_ok), null);
            return;
        }
        if (!f.otherGame.isEmpty()) {
            message(a, a.getString(R.string.cheats_import_other_game_title), a.getString(R.string.cheats_import_other_game_message, kind, f.otherGame.get(0).tid));
            return;
        }
        if (!f.noBuild.isEmpty()) {
            List<String[]> lines = new ArrayList<>();
            lines.add(new String[] {"info", a.getString(R.string.cheats_import_name_it, build), a.getString(R.string.cheats_import_name_it_note, build, yours)});
            dialog(a, a.getString(R.string.cheats_import_no_version_title), a.getString(R.string.cheats_import_no_version_lead), lines, null, null, a.getString(R.string.common_ok), null);
            return;
        }
        message(a, a.getString(R.string.cheats_import_no_cheats_title), a.getString(R.string.cheats_import_no_cheats_message, kind));
    }

    /** The pick's sources added (one per Eden or Ryujinx set, else one), on; n: the game's cheats, for the line after */
    private static void take(Activity a, CheatImport.Found f, String from, int n) {
        CheatsPage.Game g = CheatsPage.shown();
        if (g == null) return;
        File folder = CheatsBridge.folder(a, g.titleId);
        List<String> added = new ArrayList<>();
        try {
            long now = System.currentTimeMillis();
            for (Map.Entry<String, Map<String, String>> e : f.sources().entrySet()) added.add(CheatSources.add(folder, e.getKey(), from, e.getValue(), now++).name);
        } catch (IOException | RuntimeException e) {
            Feel.refused(a);
            android.util.Log.w("peanuts", "cheats: adding a source: " + e);
            message(a, a.getString(R.string.mods_not_added), added.isEmpty() ? a.getString(R.string.cheats_import_storage_failed) : a.getString(R.string.cheats_import_storage_failed_some, String.join(", ", added)));
            CheatsPage.rebuild();
            return;
        }
        Feel.accepted(a);
        dev.peanuts.ui.Toasts.makeText(a, n > 0 ? a.getString(R.string.cheats_import_added_count, CheatsPage.count(a, n, "cheat")) : a.getString(R.string.cheats_import_kept_another_version), Toast.LENGTH_LONG).show();
        CheatsPage.rebuild();
    }

    // ---- The dialogs, in the app's AlertDialog look ----

    private static void message(Activity a, String title, String text) {
        AlertDialog d = new dev.peanuts.ui.Sheet(a).setTitle(title).setMessage(text).setPositiveButton(a.getString(R.string.common_ok), null).create();
        Feel.dialog(d);
        d.show();
    }

    /** A dialog with a lead and lines of an icon, a heading and a line under it (icon: check, info, warning) */
    private static void dialog(Activity a, String title, String lead, List<String[]> lines, String negative, Runnable onNegative, String positive, Runnable onPositive) {
        Sheet.Body box = new Sheet.Body(a);
        box.text(lead).setLineSpacing(0, 1.15f);
        for (String[] line : lines) {
            LinearLayout r = PUi.row(a);
            r.setGravity(android.view.Gravity.TOP);
            TextView tile = PUi.text(a, "", 12, R.color.pn_text, 400);
            tile.setBackground(PUi.round(PUi.col(a, R.color.pn_tint), PUi.dp(a, 10), 0, 0));
            r.addView(tile, new LinearLayout.LayoutParams(PUi.dp(a, 32), PUi.dp(a, 32)));
            Icons.tile(tile, line[0]);
            LinearLayout col = new LinearLayout(a);
            col.setOrientation(LinearLayout.VERTICAL);
            col.setPadding(PUi.dp(a, 12), PUi.dp(a, 1), 0, 0);
            col.addView(PUi.text(a, line[1], 15, R.color.pn_text, 600));
            TextView sub = PUi.small(a, line[2]);
            sub.setLineSpacing(0, 1.1f);
            col.addView(sub);
            r.addView(col, PUi.weight());
            box.group(r);   // a line, not a pressable row: no inner room of its own to stand on
        }
        AlertDialog.Builder b = PUi.sheet(a, title, box);
        if (positive != null) b.setPositiveButton(positive, onPositive == null ? null : Feel.confirm((x, w) -> onPositive.run()));
        if (negative != null) b.setNegativeButton(negative, onNegative == null ? null : (x, w) -> onNegative.run());
        AlertDialog d = b.create();
        Feel.dialog(d);
        d.show();
    }

}
