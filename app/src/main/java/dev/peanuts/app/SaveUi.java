package dev.peanuts.app;

import android.app.AlertDialog;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Environment;
import android.provider.DocumentsContract;
import android.widget.Toast;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * A game's Back up saves / Restore saves… / Import save… (its Manage sheet), over SaveStore. The save folder is the one the game's next start uses (Folders.save:
 * the app's saves/&lt;id&gt;, the old default beside the game until it is copied in, or the picked one). Each refuses while a game runs (the :game process is
 * alive): the host may be writing the save. While one works, Play waits for it (busy). Nothing here deletes a backup.
 * <ul>
 * <li><b>Back up</b>: to &lt;Switch2&gt;/save-backups/&lt;id&gt;/ on shared storage when the app may write there (All files access), so backups outlive an uninstall.
 *     Otherwise, or when that folder is in app storage (a game copied into the app, a .nup used where it is), the verified backup is made in the app's own
 *     save-backups/&lt;id&gt; and exported as one .zip to a place the user picks (ACTION_CREATE_DOCUMENT), read back and checked (SaveZip).</li>
 * <li><b>Restore</b> lists the backups the app can see: the shared folder's (with All files access) and the app's own; Import save… is offered there too.</li>
 * <li><b>Import</b> takes a .zip (from Back up saves, or a zip of a save folder) or a folder, both through the provider (ContentResolver streams, no /storage path),
 *     unpacked or copied into a staging folder in app storage (zip slip refused), then restored from as a backup is (SaveStore.restore: its manifest checked when
 *     it has one, the current save backed up first, the swap); the staging folder is removed afterwards.</li>
 * </ul>
 */
final class SaveUi {
    static final int PICK_IMPORT_ZIP = 30, PICK_IMPORT_DIR = 31, CREATE_EXPORT = 32;
    private static final Set<String> busy = new HashSet<>();
    private static Game pendingFor;

    private SaveUi() {}

    /** Whether a save operation of this game is running (MainActivity.launch waits) */
    static synchronized boolean busy(String titleId) { return busy.contains(titleId); }

    private static synchronized boolean take(String titleId) { return busy.add(titleId); }

    private static synchronized void give(String titleId) { busy.remove(titleId); }

    /**
     * Whether the game of this save runs now: its process holds the save's lock (GameActivity takes &lt;save&gt;.lock before the save is used and keeps it while the
     * process lives, and the kernel lets it go when the process ends, also after a crash). A :game process left idle, or another game's, does not count
     */
    static boolean gameRunning(Context c, Game g) { return SaveStore.inUse(Folders.save(c, g)); }

    static String stamp() { return new SimpleDateFormat("yyyyMMdd-HHmmss", Locale.ROOT).format(new Date()); }

    /** The shared backups folder: &lt;Switch2 root&gt;/save-backups/&lt;id&gt; (Prefs.backupsDir) */
    static File backups(Game g) { return Prefs.backupsDir(new File(g.gameDir), g.titleId); }

    /** The app's own backups folder (SaveZip.appBackups) */
    static File appBackups(Context c, Game g) { return SaveZip.appBackups(AppStorage.root(c), g.titleId); }

    /** Whether Back up saves exports a zip (SaveZip.export: no shared folder the app may write, or it is inside app storage) */
    static boolean exports(Context c, Game g) {
        File s = backups(g);
        return SaveZip.export(s, AppStorage.root(c), Environment.isExternalStorageManager() && SaveZip.writable(s));
    }

    /** Where backups go and where a restore's automatic backup goes: the shared folder, or the app's own when the backup is exported */
    static File target(Context c, Game g) { return exports(c, g) ? appBackups(c, g) : backups(g); }

    /** The Manage sheet's line under Back up saves */
    static String backupLine(Context c, Game g) { return exports(c, g) ? c.getString(R.string.save_ui_backup_line_zip) : c.getString(R.string.save_ui_backup_line_to, backups(g)); }

    static boolean ready(MainActivity a, Game g, String what) {   // not private (UserSaves.copy)
        File save = UserSaves.save(a, g);   // the picked user's save (UserSaves), the game's own save folder for the first user
        if (!UserSaves.ready(a, g, what)) return false;   // a removed user's save is not restored or imported into
        if (save != null && !CopyPlan.inApp(AppStorage.root(a), save.getPath()) && a.needAccess()) return false;   // a save folder on shared storage (picked in Folders)
        if (busy(g.titleId)) { a.error(a.getString(R.string.save_ui_backup_restore_busy, g.name)); return false; }
        if (gameRunning(a, g)) { a.error(a.getString(R.string.save_ui_game_running, g.name, actionWord(a, what))); return false; }
        return true;
    }

    /** The display words for ready's canonical action (UserSaves.ready compares the canonical value) */
    private static String actionWord(Context c, String what) {
        switch (what) {
            case "back up": return c.getString(R.string.home_back_up_saves);
            case "delete the save": return c.getString(R.string.home_delete_save_data);
            case "restore": return c.getString(R.string.home_restore_saves);
            case "import": return c.getString(R.string.amiibo_import);
            case "copy the save": return c.getString(R.string.user_saves_copy_to_another_user);
            default: return what;
        }
    }

    /** Runs work off the main thread with a wait dialog; done gets null or the error */
    static void run(MainActivity a, Game g, String wait, Work work, Done done) {   // not private (UserSaves.copy)
        if (!take(g.titleId)) return;
        AlertDialog w = new dev.peanuts.ui.Sheet(a).setMessage(wait).setCancelable(false).show();
        new Thread(() -> {
            String err = null;
            Object r = null;
            try { r = work.run(); } catch (IOException | RuntimeException e) { err = e.getMessage(); }
            String fe = err;
            Object fr = r;
            a.runOnUiThread(() -> {
                give(g.titleId);
                w.dismiss();
                done.done(fr, fe);
                UserSaves.changed(a, g);   // the Saves tab's user cards again (their sizes)
            });
        }, "nx-save").start();
    }

    interface Work { Object run() throws IOException; }
    interface Done { void done(Object result, String error); }

    private static boolean hasSave(File save) {
        for (File p : SaveStore.parts(save).values()) if (SaveStore.hasFiles(p)) return true;   // folders without a file are no save
        return false;
    }

    static void backup(MainActivity a, Game g) {
        if (!ready(a, g, "back up")) return;
        File save = UserSaves.save(a, g);   // the picked user's save
        if (!hasSave(save)) { a.error(a.getString(R.string.save_ui_no_save_nothing_backup, UserSaves.noSave(a, g))); return; }   // UserSaves.noSave (upstream: g.name + " has no save")
        if (exports(a, g)) {   // the picker first: the backup is made when the user has said where its zip goes
            pendingFor = g;
            Intent i = new Intent(Intent.ACTION_CREATE_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("application/zip")
                    .putExtra(Intent.EXTRA_TITLE, UserSaves.zipName(a, g, stamp()));   // the user's name in it (upstream: SaveZip.zipName(g.titleId, stamp()))
            dev.peanuts.ui.Toasts.makeText(a, a.getString(R.string.save_ui_pick_backup_place), Toast.LENGTH_LONG).show();
            a.startActivityForResult(i, CREATE_EXPORT);
            return;
        }
        File to = backups(g);
        run(a, g, a.getString(R.string.save_ui_backing_up, UserSaves.saveOf(a, g, "save")), () -> UserSaves.locked(a, g, save, () -> SaveStore.backup(save, to, stamp())), (r, err) -> {   // whose; the game's lock for another user's
            if (err != null) { Ui.explain(a, a.getString(R.string.save_ui_no_backup), a.getString(R.string.save_ui_no_backup_text), err + "\n" + a.getString(R.string.home_the_save, save)).setPositiveButton(a.getString(R.string.common_ok), null).show(); return; }
            SaveStore.Backup b = (SaveStore.Backup) r;
            Ui.explain(a, a.getString(R.string.save_ui_backed_up), a.getString(R.string.save_ui_files_line, b.files, SaveStore.size(b.bytes), b.device ? a.getString(R.string.save_ui_with_device) : "") + a.getString(R.string.save_ui_checked_never_deleted), b.dir.getPath()).setPositiveButton(a.getString(R.string.common_ok), null).show();
        });
    }

    // Delete save data (the game page's Saves tab). The save is backed up first, checked, where Back up saves puts its copies (or in app
    // storage when backups go out as a .zip), so Restore saves can bring it back; then every file of the save's parts is deleted and the game starts as new.
    // With users it is the picked user's save (UserSaves, #422); the device save, every user's, stays then
    static void delete(MainActivity a, Game g) {
        if (!ready(a, g, "delete the save")) return;
        File save = UserSaves.save(a, g);   // the picked user's save (UserSaves)
        boolean keepDevice = save != null && UserSaves.several(a, g) && SaveStore.hasFiles(SaveStore.device(save));   // with users the device save is every user's: it stays
        if (save == null || !(keepDevice ? SaveStore.hasFiles(save) : hasSave(save))) { a.error(a.getString(R.string.save_ui_no_save_nothing_delete, UserSaves.noSave(a, g))); return; }
        String st = stamp();
        File to = target(a, g);
        String whom = UserSaves.forWhom(a, g);   // taken now: a removed user's save, once deleted, is no longer on the tab
        Ui.confirmDanger(a, a.getString(R.string.touch_colors_delete_ask, UserSaves.saveOf(a, g, "save data")), (UserSaves.removed(a, g) ? "" : a.getString(R.string.save_ui_delete_starts_again, whom)) + a.getString(R.string.save_ui_delete_confirm, UserSaves.deleteNote(a, g), Folders.sharedNote(a, g), keepDevice ? a.getString(R.string.save_ui_delete_device_stays) : "", save, new File(to, st)),
                a.getString(R.string.touch_colors_delete), () -> {
                    if (!ready(a, g, "delete the save")) return;
                    run(a, g, a.getString(R.string.save_ui_backing_up_deleting, UserSaves.saveOf(a, g, "save")), () -> UserSaves.locked(a, g, save, () -> {
                        SaveStore.Backup b = SaveStore.backup(save, to, st);
                        try (SaveStore.Lock l = SaveStore.lock(save)) {   // the save's lock again for the delete (a game started since the backup holds it: nothing is deleted then)
                            for (java.util.Map.Entry<String, File> part : SaveStore.parts(save).entrySet()) {
                                if (keepDevice && part.getKey().equals(SaveStore.DEVICE)) continue;
                                File[] kids = part.getValue().listFiles(); if (kids != null) for (File k : kids) wipe(a, k);
                            }
                        }
                        return b;
                    }), (r, err) -> {
                        if (err != null) {
                            Ui.explain(a, a.getString(R.string.save_ui_not_deleted), r == null && !hasSave(save) ? a.getString(R.string.save_ui_delete_gone_wrong) : a.getString(R.string.save_ui_delete_wrong), err + "\n" + a.getString(R.string.home_the_save, save)).setPositiveButton(a.getString(R.string.common_ok), null).show();
                            return;
                        }
                        SaveStore.Backup b = (SaveStore.Backup) r;
                        Ui.explain(a, a.getString(R.string.save_ui_deleted), a.getString(R.string.save_ui_deleted_starts, g.name, whom, b.files, SaveStore.size(b.bytes)), b.dir.getPath()).setPositiveButton(a.getString(R.string.common_ok), null).show();
                    });
                });
    }

    private static void wipe(Context c, File f) throws IOException {
        File[] kids = f.listFiles();
        if (kids != null) for (File k : kids) wipe(c, k);
        if (!f.delete() && f.exists()) throw new IOException(c.getString(R.string.settings_could_not_delete, f));
    }


    /** The backup made in app storage, then written as a zip to the picked document, read back and checked */
    private static void exportTo(MainActivity a, Game g, Uri doc) {
        if (!ready(a, g, "back up")) return;
        File save = UserSaves.save(a, g);   // the picked user's save
        ContentResolver cr = a.getContentResolver();
        run(a, g, a.getString(R.string.save_ui_backing_up, UserSaves.saveOf(a, g, "save")), () -> {   // whose
            SaveStore.Backup b = (SaveStore.Backup) UserSaves.locked(a, g, save, () -> SaveStore.backup(save, appBackups(a, g), stamp()));   // the game's lock for another user's
            try (OutputStream o = cr.openOutputStream(doc, "wt")) {
                if (o == null) throw new IOException(a.getString(R.string.save_ui_error_no_write_place));
                SaveZip.write(b.dir, o);
            }
            String bad;
            try (InputStream in = cr.openInputStream(doc)) {
                if (in == null) throw new IOException(a.getString(R.string.save_ui_error_zip_unreadable_back));
                bad = SaveZip.check(in, b.dir);
            }
            if (bad != null) throw new IOException(a.getString(R.string.save_ui_error_zip_mismatch, bad));
            return b;
        }, (r, err) -> {
            if (err != null) {
                Ui.explain(a, a.getString(R.string.save_ui_not_exported), a.getString(R.string.save_ui_not_exported_text), err + "\nZip: " + doc)
                        .setPositiveButton(a.getString(R.string.common_ok), null).show();
                return;
            }
            SaveStore.Backup b = (SaveStore.Backup) r;
            Ui.explain(a, a.getString(R.string.save_ui_backed_up), a.getString(R.string.save_ui_files_line, b.files, SaveStore.size(b.bytes), b.device ? a.getString(R.string.save_ui_with_device) : "") + a.getString(R.string.save_ui_export_checked), "Zip: " + doc + "\nIn the app: " + b.dir)
                    .setPositiveButton(a.getString(R.string.common_ok), null).show();
        });
    }

    /** Restore saves…: the backups the app can see (the shared folder's with All files access, the app's own), newest first, and Import save… */
    static void restoreList(MainActivity a, Game g) {
        if (!ready(a, g, "restore")) return;
        List<SaveStore.Backup> l = new ArrayList<>();
        if (Environment.isExternalStorageManager()) l.addAll(SaveStore.list(backups(g)));
        if (!SaveStore.same(appBackups(a, g), backups(g))) l.addAll(SaveStore.list(appBackups(a, g)));
        String id = Folders.saveId(g);
        if (!id.equals(g.titleId)) {   // a game of a collection: the backups made before the first start of a new build are under the collection's ID (GameActivity.beforeNewBuild)
            File shared = Prefs.backupsDir(new File(g.gameDir), id), own = SaveZip.appBackups(AppStorage.root(a), id);
            if (Environment.isExternalStorageManager()) l.addAll(SaveStore.list(shared));
            if (!SaveStore.same(own, shared)) l.addAll(SaveStore.list(own));
        }
        l.sort(UserSaves.order(a, g));   // the picked user's backups first, each part newest first (upstream: newest first)
        String[] labels = new String[l.size() + 1];
        for (int i = 0; i < l.size(); i++) {
            SaveStore.Backup b = l.get(i);
            String from = b.source.isEmpty() ? "" : "\n" + a.getString(R.string.settings_firmware_added_from_label, new File(b.source).getParentFile().getName() + "/" + new File(b.source).getName());
            labels[i] = UserSaves.label(a, g, b) + SaveStore.when(b.name) + "\n" + a.getString(R.string.save_ui_files_line, b.files, SaveStore.size(b.bytes), b.device ? a.getString(R.string.save_ui_with_device) : "") + from
                    + (!id.equals(g.titleId) && new File(b.source).getName().startsWith(g.titleId) ? a.getString(R.string.save_ui_not_this_game_backup) : "");   // whose save it is (UserSaves.label)
        }
        labels[l.size()] = a.getString(R.string.save_ui_import_item);
        new dev.peanuts.ui.Sheet(a).setTitle(l.isEmpty() ? a.getString(R.string.save_ui_no_backups, g.name) : a.getString(R.string.save_ui_restore_from, UserSaves.saveOf(a, g, "save")))   // whose
                .setItems(labels, (d, w) -> {
                    if (w == l.size()) importPick(a, g);
                    else if (l.get(w).files == 0) a.error(a.getString(R.string.save_ui_backup_empty));
                    else confirm(a, g, l.get(w).dir, SaveStore.when(l.get(w).name), null);
                })
                .setNegativeButton(a.getString(R.string.common_cancel), null).show();
    }

    /** Import save…: a .zip or a folder, through the system picker */
    static void importPick(MainActivity a, Game g) {
        if (!ready(a, g, "import")) return;
        new dev.peanuts.ui.Sheet(a).setTitle(a.getString(R.string.save_ui_import_from, UserSaves.saveOf(a, g, "save")))   // whose
                .setItems(new String[] {a.getString(R.string.save_ui_import_zip_item), a.getString(R.string.save_ui_import_folder_item)}, (d, w) -> {
                    pendingFor = g;
                    if (w == 0) {
                        Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("*/*");
                        a.startActivityForResult(i, PICK_IMPORT_ZIP);
                    } else {
                        dev.peanuts.ui.Toasts.makeText(a, a.getString(R.string.save_ui_pick_save_folder), Toast.LENGTH_LONG).show();
                        a.startActivityForResult(new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE), PICK_IMPORT_DIR);
                    }
                })
                .setNegativeButton(a.getString(R.string.common_cancel), null).show();
    }

    /** MainActivity.onActivityResult: the documents of Back up saves (export) and Import save… */
    static boolean documentResult(MainActivity a, int request, Uri doc) {
        if (request != PICK_IMPORT_ZIP && request != PICK_IMPORT_DIR && request != CREATE_EXPORT) return false;
        Game g = pendingFor;
        pendingFor = null;
        if (g == null) return true;
        if (request == CREATE_EXPORT) exportTo(a, g, doc);
        else stage(a, g, doc, request == PICK_IMPORT_DIR);
        return true;
    }

    /** The picked zip unpacked (or folder copied) into a staging folder in app storage, then restored from (confirm); the staging folder goes afterwards */
    private static void stage(MainActivity a, Game g, Uri doc, boolean tree) {
        if (!ready(a, g, "import")) return;
        ContentResolver cr = a.getContentResolver();
        File base = new File(AppStorage.root(a), "save-import"), st = new File(base, stamp());
        run(a, g, a.getString(R.string.save_ui_reading_save), () -> {
            SaveStore.deleteTree(base);   // an import left there when its question was cancelled
            if (tree) emulatorCopy(a, cr, doc, new File(st, name(cr, DocumentsContract.buildDocumentUriUsingTree(doc, DocumentsContract.getTreeDocumentId(doc)), "save")), Folders.saveId(g));   // of an emulator's tree, this game's folders alone (#375)
            else try (InputStream in = cr.openInputStream(doc)) {
                if (in == null) throw new IOException(a.getString(R.string.save_ui_error_zip_unopenable));
                SaveZip.unpack(in, st);
            }
            return SaveZip.importRoot(st);
        }, (r, err) -> {
            if (err != null) {
                SaveStore.deleteTree(st);
                Ui.explain(a, a.getString(R.string.save_ui_not_imported), a.getString(tree ? R.string.save_ui_unreadable_folder : R.string.save_ui_unreadable_zip), err + "\n" + doc).setPositiveButton(a.getString(R.string.common_ok), null).show();
                return;
            }
            emulator(a, g, (File) r, a.getString(tree ? R.string.settings_folder : R.string.settings_zip_file), () -> SaveStore.deleteTree(st));   // this game's save inside an emulator's save folder (#375)
        });
    }

    // Import save… from a Switch emulator's save folder (issue #375, EmulatorSave). The picked folder (or zip) may be the emulator's tree of every
    // game and user, not one save: this game's folder inside it is what is restored from, the player picking the user when several have one. A folder of other
    // games alone is refused, where it was restored as it is and the game then found no save.
    // The picked folder listed where it is (EmulatorSave.scan: no file is read), then copied: whole when it may be the save itself, as before; of an emulator's
    // tree only this game's folders, the folders on the way and the other games' made empty, so the copy says what the tree would (EmulatorSave.look, refuse)
    // without the other games' saves and the firmware being copied into the app.
    private static final class DocNode implements EmulatorSave.Node {
        final Context ctx; final ContentResolver cr; final Uri tree; final String doc, name; final boolean dir;
        DocNode(Context ctx, ContentResolver cr, Uri tree, String doc, String name, boolean dir) { this.ctx = ctx; this.cr = cr; this.tree = tree; this.doc = doc; this.name = name; this.dir = dir; }
        @Override public String name() { return name; }
        @Override public boolean dir() { return dir; }
        @Override public List<DocNode> children() throws IOException {
            List<DocNode> out = new ArrayList<>();
            String[] cols = {DocumentsContract.Document.COLUMN_DOCUMENT_ID, DocumentsContract.Document.COLUMN_DISPLAY_NAME, DocumentsContract.Document.COLUMN_MIME_TYPE};
            try (Cursor c = cr.query(DocumentsContract.buildChildDocumentsUriUsingTree(tree, doc), cols, null, null, null)) {
                if (c == null) throw new IOException(ctx.getString(R.string.save_ui_error_cannot_list, name));
                while (c.moveToNext()) out.add(new DocNode(ctx, cr, tree, c.getString(0), c.getString(1) == null ? "" : c.getString(1), DocumentsContract.Document.MIME_TYPE_DIR.equals(c.getString(2))));
            } catch (RuntimeException e) {
                throw new IOException(ctx.getString(R.string.save_ui_error_cannot_list_detail, name, String.valueOf(e)));
            }
            return out;
        }
    }

    private static void emulatorCopy(Context ctx, ContentResolver cr, Uri tree, File to, String titleId) throws IOException {
        EmulatorSave.Scan s = EmulatorSave.scan(new DocNode(ctx, cr, tree, DocumentsContract.getTreeDocumentId(tree), to.getName(), true), titleId);
        if (!s.narrow()) { copyTree(ctx, cr, tree, to); return; }
        if (!to.isDirectory() && !to.mkdirs()) throw new IOException(ctx.getString(R.string.save_ui_error_cannot_make, to));
        List<List<EmulatorSave.Node>> empty = new ArrayList<>(s.ways);
        empty.addAll(s.others);
        for (List<EmulatorSave.Node> p : empty) { File d = under(ctx, to, p); if (!d.isDirectory() && !d.mkdirs()) throw new IOException(ctx.getString(R.string.save_ui_error_cannot_make, d)); }
        long[] left = {SaveZip.MAX_FILES, SaveZip.MAX_BYTES};
        for (List<EmulatorSave.Node> p : s.found) copyTree(ctx, cr, tree, ((DocNode) p.get(p.size() - 1)).doc, under(ctx, to, p), left);
    }

    private static File under(Context ctx, File to, List<EmulatorSave.Node> path) throws IOException {
        File f = to;
        for (EmulatorSave.Node n : path) {
            String safe = CopyPlan.safeName(n.name());
            if (safe == null) throw new IOException(ctx.getString(R.string.save_ui_error_bad_folder_name, f.getName(), n.name()));
            f = new File(f, safe);
        }
        return f;
    }

    private static void emulator(MainActivity a, Game g, File from, String what, Runnable after) {
        String id = Folders.saveId(g);   // an emulator keeps a collection's save under the collection's ID
        EmulatorSave.Look look = EmulatorSave.look(from, id);
        String why = EmulatorSave.refuse(from, look, id);
        if (why != null) {
            after.run();
            Ui.explain(a, a.getString(R.string.save_ui_not_imported), a.getString(R.string.save_ui_not_save_of, g.name), why).setPositiveButton(a.getString(R.string.common_ok), null).show();
            return;
        }
        if (look.found.isEmpty()) { confirm(a, g, from, what, after); return; }
        if (look.found.size() == 1) { confirm(a, g, look.found.get(0).dir, a.getString(R.string.save_ui_found_in, g.name, what), after); return; }
        String[] labels = new String[look.found.size()];
        for (int i = 0; i < labels.length; i++) labels[i] = EmulatorSave.label(look.found.get(i));
        boolean[] picked = {false};
        new dev.peanuts.ui.Sheet(a).setTitle(a.getString(R.string.save_ui_users_have_save, look.found.size(), g.name))
                .setItems(labels, (d, w) -> { picked[0] = true; confirm(a, g, look.found.get(w).dir, a.getString(R.string.save_ui_found_in, g.name, what), after); })
                .setNegativeButton(a.getString(R.string.common_cancel), null).setOnDismissListener(d -> { if (!picked[0]) after.run(); }).show();
    }


    private static String name(ContentResolver cr, Uri u, String or) {
        try (Cursor c = cr.query(u, new String[] {DocumentsContract.Document.COLUMN_DISPLAY_NAME}, null, null, null)) {
            String n = c != null && c.moveToFirst() ? CopyPlan.safeName(c.getString(0)) : null;
            return n != null ? n : or;
        } catch (RuntimeException e) {
            return or;
        }
    }

    /** A picked folder's files copied through the provider into to (names checked: a name with a path separator is refused); at most SaveZip's limits */
    private static void copyTree(Context ctx, ContentResolver cr, Uri tree, File to) throws IOException {
        long[] left = {SaveZip.MAX_FILES, SaveZip.MAX_BYTES};
        copyTree(ctx, cr, tree, DocumentsContract.getTreeDocumentId(tree), to, left);
    }

    private static void copyTree(Context ctx, ContentResolver cr, Uri tree, String doc, File to, long[] left) throws IOException {
        if (!to.isDirectory() && !to.mkdirs()) throw new IOException(ctx.getString(R.string.save_ui_error_cannot_make, to));
        String[] cols = {DocumentsContract.Document.COLUMN_DOCUMENT_ID, DocumentsContract.Document.COLUMN_DISPLAY_NAME, DocumentsContract.Document.COLUMN_MIME_TYPE,
                         DocumentsContract.Document.COLUMN_LAST_MODIFIED};   // a file keeps its time, which tells one user's save from another's (EmulatorSave.label)
        try (Cursor c = cr.query(DocumentsContract.buildChildDocumentsUriUsingTree(tree, doc), cols, null, null, null)) {
            if (c == null) throw new IOException(ctx.getString(R.string.save_ui_error_cannot_list, to.getName()));
            byte[] buf = new byte[1 << 16];
            while (c.moveToNext()) {
                String n = CopyPlan.safeName(c.getString(1));
                if (n == null) throw new IOException(ctx.getString(R.string.save_ui_error_bad_file_name, to.getName(), c.getString(1)));
                File f = new File(to, n);
                if (DocumentsContract.Document.MIME_TYPE_DIR.equals(c.getString(2))) { copyTree(ctx, cr, tree, c.getString(0), f, left); continue; }
                if (--left[0] < 0) throw new IOException(ctx.getString(R.string.save_ui_error_too_many_files, SaveZip.MAX_FILES));
                try (InputStream in = cr.openInputStream(DocumentsContract.buildDocumentUriUsingTree(tree, c.getString(0))); OutputStream o = new FileOutputStream(f)) {
                    if (in == null) throw new IOException(ctx.getString(R.string.save_ui_error_cannot_open, n));
                    for (int k; (k = in.read(buf)) > 0; ) {
                        if ((left[1] -= k) < 0) throw new IOException(ctx.getString(R.string.save_ui_error_too_large, (SaveZip.MAX_BYTES >> 30)));
                        o.write(buf, 0, k);
                    }
                }
                if (!c.isNull(3) && c.getLong(3) > 0) f.setLastModified(c.getLong(3));   // the file's own time (EmulatorSave.label)
            }
        }
    }

    private static void confirm(MainActivity a, Game g, File from, String what, Runnable after) {
        File save = UserSaves.save(a, g);   // the picked user's save
        String why = SaveStore.refuseSource(from, save);
        if (why != null) { if (after != null) after.run(); a.error(a.getString(R.string.save_ui_not_restored_reason, why)); return; }
        String st = stamp();
        File to = target(a, g);
        Ui.confirmDanger(a, a.getString(R.string.save_ui_restore_question, UserSaves.saveOf(a, g, "save")), a.getString(R.string.save_ui_restore_confirm, UserSaves.yours(a, g), what, UserSaves.restoreNote(a, g, from), Folders.sharedNote(a, g), save, new File(to, st + SaveStore.BEFORE_RESTORE)),   // whose, restoreNote
                a.getString(R.string.home_restore_saves), () -> {
                    if (!ready(a, g, "restore")) { if (after != null) after.run(); return; }
                    run(a, g, a.getString(R.string.save_ui_restoring, UserSaves.saveOf(a, g, "save")), () -> UserSaves.locked(a, g, save, () -> SaveStore.restore(from, save, to, st)), (r, err) -> {   // whose; the game's lock for another user's
                        if (after != null) after.run();
                        if (err != null) {
                            Ui.explain(a, a.getString(R.string.save_ui_not_restored), a.getString(SaveStore.pending(save) ? R.string.save_ui_save_as_was_pending : R.string.save_ui_save_as_was), err + "\n" + a.getString(R.string.home_the_save, save)).setPositiveButton(a.getString(R.string.common_ok), null).show();
                            return;
                        }
                        SaveStore.Restored x = (SaveStore.Restored) r;
                        dev.peanuts.ui.Toasts.makeText(a, a.getString(R.string.save_ui_restored_files, x.now.files, SaveStore.size(x.now.bytes), x.parts.contains(SaveStore.DEVICE) ? a.getString(R.string.save_ui_with_device) : "", x.before != null ? a.getString(R.string.save_ui_restored_old_suffix, x.before.dir) : ""),
                                Toast.LENGTH_LONG).show();
                    });
                });
    }
}
