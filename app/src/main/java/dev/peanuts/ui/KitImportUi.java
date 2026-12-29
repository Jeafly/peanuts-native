package dev.peanuts.ui;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.widget.Toast;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Locale;

import dev.peanuts.app.R;
import dev.peanuts.build.Kits;
import dev.peanuts.build.PnkStore;

/**
 * Use a kit file… (peanuts-docs/development/BUILD-KITS.md): the system's file picker for a `.pnk` kit archive or legacy build/mod kit `.zip`,
 * for a phone without internet. A `.pnk` kit goes the way of Import a file ({@link KitFile}); a `.zip` one through `Kits.importFile`. The pick comes back through MainActivity.onActivityResult → LibrarySettings.result → {@link #result}.
 */
public final class KitImportUi {
    private KitImportUi() {}

    static final int REQ_KIT = 91;
    private static Runnable after;   // what a kit that was taken goes on with (the build card's: build the game)
    private static Runnable ended;   // the end of the pick, taken or not (an install that waits for it: ModKitGet)

    public static void pick(Activity a, Runnable afterTaken) { pick(a, afterTaken, null); }

    static void pick(Activity a, Runnable afterTaken, Runnable atEnd) {
        ended = atEnd;
        Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("*/*")
                .putExtra(Intent.EXTRA_MIME_TYPES, new String[] {"application/zip", "application/x-zip-compressed", "application/octet-stream"});
        try { after = afterTaken; a.startActivityForResult(i, REQ_KIT); }
        catch (android.content.ActivityNotFoundException e) { after = null; Toasts.makeText(a, a.getString(R.string.kit_import_no_picker), Toast.LENGTH_LONG).show(); end(); }
    }

    /** Opens the file picker for a kit of one game (null: of any): Import a file's own way (KitFile) */
    public static void pickPnk(Activity a, String expectedTitleId, Runnable afterInstalled) { KitFile.pick(a, false, expectedTitleId, afterInstalled); }

    private static void end() { Runnable r = ended; ended = null; if (r != null) r.run(); }

    /** LibrarySettings.result: true when the request was this picker's */
    static boolean result(Activity a, int request, int result, Intent data) {
        if (request != REQ_KIT) return false;
        Runnable then = after;
        after = null;
        if (result != Activity.RESULT_OK || data == null || data.getData() == null) { end(); return true; }
        Uri u = data.getData();
        String file = displayName(a, u);
        if (PnkStore.isRejectedRawProfileName(file)) {
            showRawProfileRejected(a, KitImportUi::end);
            return true;
        }
        if (PnkStore.isPnkFileName(file)) {
            KitFile.take(a, u, () -> { if (then != null) then.run(); end(); });
            return true;
        }
        boolean explicitZip = file != null && file.toLowerCase(Locale.ROOT).endsWith(".zip");
        new Thread(() -> {
            String error = null;
            Kits.Taken taken = null;
            if (!explicitZip) {
                Context app = a.getApplicationContext();
                File staged = new File(PnkStore.stagingDir(app), "import-" + System.nanoTime() + ".tmp");
                try {
                    try (InputStream in = a.getContentResolver().openInputStream(u)) {
                        if (in == null) throw new IOException("This file could not be opened.");
                        PnkStore.stageStream(in, staged, PnkStore.MAX_PNK_BYTES);
                    }
                    if (PnkStore.isRawProfileMagic(staged)) {
                        PnkStore.deleteQuietly(staged);
                        a.runOnUiThread(() -> {
                            if (a.isFinishing() || a.isDestroyed()) { end(); return; }
                            showRawProfileRejected(a, KitImportUi::end);
                        });
                        return;
                    }
                    if (PnkStore.isPnkArchive(staged)) {
                        a.runOnUiThread(() -> KitFile.take(a, u, () -> { if (then != null) then.run(); end(); }));   // a .pnk under another name
                        return;
                    }
                    try (InputStream in = new FileInputStream(staged)) {
                        taken = Kits.importFile(a, in);
                    }
                } catch (IOException | SecurityException e) {
                    android.util.Log.w("peanuts", "kit import failed: " + e);
                    error = readError(a, e);
                } catch (RuntimeException e) {   // a provider's or a broken file's own failure: said, never the end of the app
                    android.util.Log.w("peanuts", "kit import failed: " + e);
                    error = a.getString(R.string.kit_import_read_failed);
                } finally {
                    PnkStore.deleteQuietly(staged);
                }
            } else {
                try (InputStream in = a.getContentResolver().openInputStream(u)) {
                    if (in == null) throw new IOException("This file could not be opened.");
                    taken = Kits.importFile(a, in);
                } catch (IOException | SecurityException e) {
                    error = readError(a, e);
                } catch (RuntimeException e) {   // a provider's or a broken file's own failure: said, never the end of the app
                    error = a.getString(R.string.kit_import_read_failed);
                }
            }
            String why = error;
            boolean checked = taken != null && taken.checked;
            Kits.Taken got = taken;
            dev.peanuts.build.ModKits.Kit mod = taken == null ? null : taken.mod;
            a.runOnUiThread(() -> {
                if (a.isFinishing() || a.isDestroyed()) { end(); return; }
                if (why != null) { Feel.refused(a); new Sheet(a).setTitle(a.getString(R.string.kit_import_kit_not_used)).setMessage(why).setPositiveButton(a.getString(R.string.common_ok), null).setOnDismissListener(d -> end()).show(); return; }
                if (got != null && got.ask != null) { ask(a, got.ask, file, then); return; }   // an unsigned kit: the player's yes first, then (end) the rest
                if (got != null && mod == null) Library.kitsChanged();   // an unsigned kit used, or a checked one that ended it: the cover's mark at once
                if (mod != null) Toasts.makeText(a, a.getString(R.string.kit_import_mod_checked, mod.version), Toast.LENGTH_LONG).show();
                else if (got != null && got.unsigned) Toasts.makeText(a, a.getString(R.string.kit_import_unsigned_before), Toast.LENGTH_LONG).show();
                else if (checked) Toasts.makeText(a, a.getString(R.string.kit_import_checked), Toast.LENGTH_LONG).show();
                else new Sheet(a).setTitle(a.getString(R.string.kit_import_not_checked))
                        .setMessage(a.getString(R.string.kit_import_not_checked_message))
                        .setPositiveButton(a.getString(R.string.common_ok), null).show();
                if (then != null) then.run();
                end();
            });
        }, "kit-import").start();
        return true;
    }

    private static void showRawProfileRejected(Activity a, Runnable onDone) {
        Feel.refused(a);
        Sheet s = new Sheet(a).setTitle(a.getString(R.string.kit_import_kit_not_used))
                .setMessage(a.getString(R.string.kit_import_pick_pnk))
                .setPositiveButton(a.getString(R.string.common_ok), null);
        if (onDone != null) s.setOnDismissListener(d -> onDone.run());
        s.show();
    }

    /** What the player reads when a kit is not used: the library's own reason (pnk's error message), with a word of what to do for the few that need one */
    static String userErrorMessage(android.content.Context c, String code, String message, Throwable error) {
        if ("native_unavailable".equals(code)) return c.getString(R.string.kit_import_native_unavailable);
        if ("tier_gate".equals(code)) return c.getString(R.string.kit_import_not_signed);
        if ("needs_newer_app".equals(code)) {
            java.util.regex.Matcher m = java.util.regex.Pattern.compile("newer app, (\\d[\\w.-]*) or later").matcher(message == null ? "" : message);   // (pnk-crates' sentence)
            return c.getString(R.string.kit_import_needs_newer_app, m.find() ? c.getString(R.string.kit_import_needs_newer_version, m.group(1)) : c.getString(R.string.kit_import_needs_newer_generic));
        }
        if (message != null && !message.trim().isEmpty()) return c.getString(R.string.kit_import_user_error, message.trim());
        if (error instanceof SecurityException) return c.getString(R.string.kit_import_read_denied);
        if (error instanceof IOException) return c.getString(R.string.kit_import_read_failed);
        return c.getString(R.string.kit_import_file_failed);
    }

    /**
     * Allow unsigned build kits is on and no release names this kit file: the question, naming the file, kit.tsv's version and source, and the game. Yes is
     * remembered for this exact file (its SHA-256, Kits.acceptUnsigned), never for every kit; No drops the file and changes nothing
     */
    private static void ask(Activity a, Kits.Unsigned u, String file, Runnable then) {
        String game = u.adds ? u.name : Upstream.profiles().getOrDefault(u.titleId, u.name);
        StringBuilder m = new StringBuilder();
        m.append(a.getString(R.string.kit_import_label_file)).append(file == null ? a.getString(R.string.kit_import_a_kit_file) : file).append('\n');
        if (!u.version.isEmpty()) m.append(a.getString(R.string.kit_import_label_version)).append(u.version).append('\n');
        if (!u.source.isEmpty()) m.append(a.getString(R.string.kit_import_label_source)).append(u.source).append('\n');
        m.append(a.getString(R.string.kit_import_label_game)).append(game).append(" (").append(u.titleId).append(")\n");
        m.append("SHA-256: ").append(u.sha256, 0, 12).append("…\n\n");
        m.append(a.getString(u.adds ? R.string.kit_import_ask_adds : R.string.kit_import_ask_replaces));
        m.append(a.getString(R.string.kit_unsigned_warning));
        android.content.Context app = a.getApplicationContext();
        new Sheet(a).setTitle(a.getString(R.string.kit_import_ask_unsigned)).setMessage(m)
                .setPositiveButton(a.getString(R.string.kit_import_use_this_kit), (d, w) -> new Thread(() -> {
                    String err = null;
                    try { Kits.acceptUnsigned(app, u.sha256); } catch (IOException e) { err = e.getMessage(); }
                    String said = err;
                    a.runOnUiThread(() -> {
                        if (a.isFinishing() || a.isDestroyed()) { end(); return; }
                        if (said != null) { Feel.refused(a); new Sheet(a).setTitle(a.getString(R.string.kit_import_kit_not_used)).setMessage(said).setPositiveButton(a.getString(R.string.common_ok), null).setOnDismissListener(x -> end()).show(); return; }
                        Library.kitsChanged();   // the game's cover says Unsigned kit at once
                        Toasts.makeText(a, u.adds ? a.getString(R.string.kit_import_unsigned_adds, game) : a.getString(R.string.kit_import_unsigned_uses, game), Toast.LENGTH_LONG).show();
                        if (then != null) then.run();
                        end();
                    });
                }, "kit-yes").start())
                .setNegativeButton(a.getString(R.string.common_cancel), (d, w) -> { Kits.declineUnsigned(app, u.sha256); end(); })
                .setOnCancelListener(d -> { Kits.declineUnsigned(app, u.sha256); end(); })
                .show();
    }

    /** A read failure for the player: the canonical open/read sentences in the app's language, anything else as it came */
    private static String readError(Activity a, Exception e) {
        String m = e.getMessage();
        if (m == null || "This file could not be read.".equals(m)) return a.getString(R.string.kit_import_read_failed);
        if ("This file could not be opened.".equals(m)) return a.getString(R.string.kit_file_could_not_open);
        return m;
    }

    /** The picked file's name as the picker shows it, null when the provider gives none */
    private static String displayName(Activity a, Uri u) {
        try (android.database.Cursor c = a.getContentResolver().query(u, new String[] {android.provider.OpenableColumns.DISPLAY_NAME}, null, null, null)) {
            return c != null && c.moveToFirst() ? c.getString(0) : null;
        } catch (RuntimeException e) { return null; }
    }
}
