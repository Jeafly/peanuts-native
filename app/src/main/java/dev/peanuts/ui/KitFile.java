package dev.peanuts.ui;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.widget.Toast;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.Enumeration;
import java.util.List;
import java.util.Locale;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

import dev.peanuts.PeanutsPrefs;
import dev.peanuts.app.R;
import dev.peanuts.build.Kits;
import dev.peanuts.build.OldKit;
import dev.peanuts.build.PnkFeedClient;
import dev.peanuts.build.PnkImporter;
import dev.peanuts.build.PnkStore;
import dev.peanuts.companion.CompanionFile;
import dev.peanuts.companion.CompanionImport;

/**
 * Import a file: a .pnk kit, an older .zip kit or a companion's .dsmod.zip from this device. What the file is, is read from what it holds, never from its name,
 * so a companion picked on the Build kits page is still installed. Each way ends in a dialog that says what is true now: in place, already here, or why the file
 * cannot be used. A kit nobody signed asks each time, and a signed one of the same game is offered first.
 */
final class KitFile {
    static final int REQ = 97;
    private static final long MAX_BYTES = 512L << 20;   // the largest companion is a few MB, a kit is refused above 64 MB by its own reader
    private static final String PREFS = "kit_file", TITLE = "title_id";
    private static Runnable after;

    private KitFile() {}

    /** Opens Android's file picker. titleId: only a kit or companion of that game (null: any); then: runs once something changed */
    static void pick(Activity a, boolean companions, String titleId, Runnable then) {
        after = then;
        a.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(TITLE, titleId).apply();   // Android may end the app while its picker shows
        Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("*/*")
                .putExtra(Intent.EXTRA_MIME_TYPES, companions ? new String[] {"application/zip", "application/x-zip-compressed", "application/x-zip", "application/octet-stream"}
                        : new String[] {"application/octet-stream", "application/zip", "*/*"});
        try { a.startActivityForResult(i, REQ); }
        catch (android.content.ActivityNotFoundException e) { Toasts.makeText(a, a.getString(R.string.kit_import_no_picker), Toast.LENGTH_LONG).show(); }
    }

    /** An activity's onActivityResult: true when the request was this picker's */
    static boolean result(Activity a, int request, int result, Intent data) {
        if (request != REQ) return false;
        Runnable then = after;
        after = null;
        String id = a.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(TITLE, null);
        if (result == Activity.RESULT_OK && data != null && data.getData() != null) new Import(a, id, then).read(data.getData());
        return true;
    }

    /** A picked file whose picker was another's (Use a kit file) */
    static void take(Activity a, Uri u, Runnable then) { new Import(a, null, then).read(u); }

    /** What a file holds */
    enum What { PNK, OLD_KIT, MOD_KIT, COMPANION, DAMAGED, OTHER }

    static What what(File f) {
        try {
            if (PnkStore.isRawProfileMagic(f)) return What.OTHER;
            if (!zip(f)) return What.OTHER;
        } catch (IOException e) { return What.DAMAGED; }
        try (ZipFile z = new ZipFile(f)) {
            boolean pnk = false, tsv = false, companion = false;
            for (Enumeration<? extends ZipEntry> en = z.entries(); en.hasMoreElements(); ) {
                String n = en.nextElement().getName();
                if (n.equals("kit.toml")) pnk = true;
                else if (n.equals("kit.tsv")) tsv = true;
                else if (n.equals("dualscreen/manifest.json")) companion = true;
            }
            return pnk ? What.PNK : companion ? What.COMPANION : !tsv ? What.OTHER : OldKit.titleId(f) != null ? What.OLD_KIT : What.MOD_KIT;
        } catch (IOException | RuntimeException e) { return What.DAMAGED; }   // RuntimeException: an entry name that is not UTF-8
    }

    private static boolean zip(File f) throws IOException {
        try (InputStream in = new java.io.FileInputStream(f)) { return in.read() == 'P' && in.read() == 'K'; }
    }

    /** One file on its way in */
    private static final class Import {
        private final Activity a;
        private final Context app;
        private final String wanted;
        private final Runnable then;
        private String fileName = "";
        private File file;
        private Steps steps;
        private volatile boolean stopped;

        Import(Activity a, String wanted, Runnable then) { this.a = a; app = a.getApplicationContext(); this.wanted = wanted; this.then = then; }

        // ---- The parts every way shares ----

        /** A question about the file: whichever way it closes without a yes, the file is dropped */
        private KitAsk ask(String icon, String title, String sub) { return new KitAsk(a, icon, title, sub).gone(this::drop); }
        private void ui(Runnable r) { a.runOnUiThread(() -> { if (a.isFinishing() || a.isDestroyed()) drop(); else r.run(); }); }
        private void drop() { File f = file; file = null; if (f != null) new Thread(() -> PnkStore.deleteQuietly(f), "kit-file-drop").start(); }
        private void step(int n) { ui(() -> { if (steps != null && !steps.closed()) steps.to(n); }); }
        private void work(Work w) {
            new Thread(() -> {
                try { w.run(); }
                catch (PnkImporter.PnkException e) { ui(() -> cannot(e)); }
                catch (IOException | RuntimeException | LinkageError e) {
                    android.util.Log.w("peanuts", "kit file " + fileName + ": " + e);
                    if (!stopped) ui(() -> { closeSteps(); drop(); Feel.refused(a); ask("warning", a.getString(R.string.kit_file_not_used), fileName).say(KitWork.words(e)).note(nothing()).show(a.getString(R.string.common_ok), null, null, null, null, null); });
                }
            }, "kit-file").start();
        }
        private interface Work { void run() throws IOException, PnkImporter.PnkException; }
        private void closeSteps() { if (steps != null) steps.close(); steps = null; }
        private void open(String icon, String title, String sub, String note, boolean cancel, String... s) { closeSteps(); steps = new Steps(a, icon, title, sub, note, cancel ? () -> { stopped = true; drop(); } : null, s); }

        private String nothing() { return a.getString(R.string.kit_file_nothing_changed); }

        private void no(String title, String sub, String say) {
            closeSteps();
            drop();
            Feel.refused(a);
            ask("warning", title, sub).say(say).note(nothing()).show(a.getString(R.string.common_ok), null, null, null, null, null);
        }

        /** The file itself is no good: another one can be picked at once */
        private void pickAnother(String title, String say) {
            closeSteps();
            drop();
            Feel.refused(a);
            ask("warning", title, fileName).say(say).note(nothing()).show(a.getString(R.string.kit_file_pick_another), () -> pick(a, false, wanted, then), null, null, a.getString(R.string.common_ok), null);
        }

        private void cannot(PnkImporter.PnkException e) {
            android.util.Log.w("peanuts", "kit file " + fileName + " [" + e.code + "]: " + e.getMessage());
            if (stopped) return;
            if ("code".equals(e.code)) no(a.getString(R.string.kit_file_kit_cannot_use), fileName, a.getString(R.string.kit_file_holds_code));
            else no(a.getString(R.string.kit_file_file_cannot_use), fileName, KitImportUi.userErrorMessage(a, e.code, e.getMessage(), e));
        }

        /** The kit or companion is in place: Home, the pages and the feed's answers are read again */
        private void changed(boolean kit) {
            if (kit) { KitsUi.kitChanged(); Library.rescan(a, then); } else if (then != null) then.run();
        }

        // ---- Reading ----

        void read(Uri u) {
            String shown = CompanionImport.displayName(a, u);
            fileName = shown == null ? a.getString(R.string.kit_file_picked_file) : shown;
            open("folder", a.getString(R.string.kit_file_checking_file), fileName, null, true, a.getString(R.string.kit_file_reading_file), a.getString(R.string.kit_file_checking_every_part), a.getString(R.string.kit_file_looking_signed));
            work(() -> {
                File f = new File(PnkStore.stagingDir(app), "import-" + System.nanoTime() + ".tmp");
                file = f;
                try (InputStream in = app.getContentResolver().openInputStream(u)) {
                    if (in == null) throw new IOException(app.getString(R.string.kit_file_could_not_open));
                    PnkStore.stageStream(in, f, MAX_BYTES);
                } catch (SecurityException e) { throw new IOException(app.getString(R.string.kit_file_may_not_read)); }
                if (stopped) { drop(); return; }
                step(1);
                What w = what(f);
                switch (w) {
                    case PNK: kit(f); break;
                    case OLD_KIT: older(f, OldKit.titleId(f)); break;
                    case MOD_KIT: mod(f); break;
                    case COMPANION: companion(f, false); break;
                    case DAMAGED: ui(() -> pickAnother(a.getString(R.string.kit_file_damaged), a.getString(R.string.kit_file_damaged_say))); break;
                    default: ui(() -> pickAnother(a.getString(R.string.kit_file_not_kit_companion), a.getString(R.string.kit_file_extensions)));
                }
            });
        }

        private boolean another(String id, String name) {
            if (wanted == null || wanted.equalsIgnoreCase(id)) return false;
            String want = name(wanted);
            ui(() -> no(a.getString(R.string.kit_file_another_game), fileName, a.getString(R.string.kit_file_for_game, name, want)));
            return true;
        }

        private static String name(String id) {
            String[] s = Library.scannedGame(id.toUpperCase(Locale.ROOT));
            return s != null && s.length > 0 && !s[0].isEmpty() ? s[0] : Upstream.profiles().getOrDefault(id.toUpperCase(Locale.ROOT), id);
        }

        // ---- A .pnk kit ----

        private void kit(File f) throws IOException, PnkImporter.PnkException {
            if (f.length() > PnkStore.MAX_PNK_BYTES) throw new IOException(app.getString(R.string.kit_file_too_large));
            PnkImporter.ProbeResult p = new PnkImporter().probeKit(f);
            String id = p.titleId.toUpperCase(Locale.ROOT);
            if (another(id, p.name)) return;
            boolean signed = p.tier.level < 2;
            if (!signed) {
                String why = Kits.pnkCodeProblem(app, f, id, p.tier.level);
                if (why != null) {
                    android.util.Log.w("peanuts", "kit file " + fileName + ": " + why);
                    ui(() -> no(a.getString(R.string.kit_file_kit_cannot_use), a.getString(R.string.kit_getting_line, p.name, p.version), a.getString(R.string.kit_file_changes_code_signed)));
                    return;
                }
            }
            step(2);
            PnkStore.InstalledKit now = PnkStore.installedMeta(app, id);
            PnkFeedClient.FeedEntry e = PnkFeedClient.entryFor(app, id);
            String sha = PnkStore.sha256File(f);
            ui(() -> { closeSteps(); ask(p, signed, now, e, sha); });
        }

        private void ask(PnkImporter.ProbeResult p, boolean signed, PnkStore.InstalledKit now, PnkFeedClient.FeedEntry e, String sha) {
            String sub = a.getString(R.string.kit_getting_line, p.name, p.version);
            if (now != null && sha.equalsIgnoreCase(now.archiveSha256)) {
                drop();
                ask("check", a.getString(R.string.kit_file_have_kit), sub).say(a.getString(R.string.kit_file_same_kit)).show(a.getString(R.string.common_ok), null, null, null, null, null);
            } else if (!p.missing.isEmpty()) {
                PnkFeedClient.KitVersion w = e == null ? null : e.waiting();
                String app = w != null && w.version.equals(p.version) ? w.minAppVersion : null;
                boolean keep = w != null && w.version.equals(p.version);
                ask("warning", a.getString(R.string.kit_file_kit_newer_app), sub).say(app == null || app.isEmpty() ? a.getString(R.string.kit_file_uses_missing) : a.getString(R.string.kit_file_works_app, app))
                        .note(keep ? a.getString(R.string.kit_file_kept_later) : nothing())
                        .show(a.getString(R.string.kit_file_update_the_app), () -> { drop(); UpdatePage.open(a); }, keep ? a.getString(R.string.kit_file_keep_later) : null, () -> { drop(); KitWork.ahead(a, e.titleId, w); if (then != null) then.run(); }, a.getString(R.string.common_cancel), null);
            } else if (signed && now != null && now.tierLevel < 2 && PnkStore.compareVersions(p.version, now.version) < 0) {
                ask("kit", a.getString(R.string.kit_file_kit_older), p.name).say(a.getString(R.string.kit_file_you_use_file, now.version, p.version))
                        .note(a.getString(R.string.kit_file_stays_versions, now.version))
                        .show(a.getString(R.string.kit_file_use_version, p.version), () -> put(p, false, now.version), null, null, a.getString(R.string.common_cancel), null);
            } else if (signed) {
                ask("kit", p.name, a.getString(R.string.kit_build_kit_version, p.version)).say(a.getString(R.string.kit_file_signature_right))
                        .card(true, a.getString(R.string.kit_file_signed_by), a.getString(R.string.kit_file_checked_unchanged)).show(a.getString(R.string.kit_import_use_this_kit), () -> put(p, false, null), null, null, a.getString(R.string.common_cancel), null);
            } else if (e != null && e.newest() != null) {
                PnkFeedClient.KitVersion v = e.newest();
                ask("kit", a.getString(R.string.kit_file_signed_kit_available), a.getString(R.string.kit_file_your_file_version, p.name, p.version)).say(a.getString(R.string.kit_file_file_not_signed_signed_available, v.version))
                        .card(true, a.getString(R.string.kit_file_signed_kit_version, v.version), a.getString(R.string.kit_file_signed_updates_itself))
                        .show(a.getString(R.string.kit_get_version, v.version), () -> signedInstead(p.name, e.titleId, v), a.getString(R.string.kit_file_use_my_file), () -> unsigned(p, a.getString(R.string.kit_file_use_your_file_question), a.getString(R.string.kit_file_signed_safer_choice), v.version), a.getString(R.string.common_cancel), null);
            } else unsigned(p, a.getString(R.string.kit_file_kit_not_signed), e == null && nothingRead() ? a.getString(R.string.kit_file_no_internet_signed_unknown)
                    : a.getString(R.string.kit_file_no_signed_kit_yet_trust), null);
        }

        /** Whether the feed was never read: a signed kit may be there all the same */
        private static boolean nothingRead() { return KitsUi.fetchedAt() <= 0; }

        private void unsigned(PnkImporter.ProbeResult p, String title, String say, String keepOver) {
            ask("warning", title, a.getString(R.string.kit_getting_line, p.name, p.version)).say(say).card(false, a.getString(R.string.kit_file_what_it_can_do), KitAsk.UNSIGNED(a)).trust()
                    .show(a.getString(R.string.kit_import_use_this_kit), () -> put(p, true, keepOver), null, null, a.getString(R.string.common_cancel), null);
        }

        private void signedInstead(String name, String id, PnkFeedClient.KitVersion v) {
            drop();
            KitWork.kit(a, id, v, x -> {
                if (a.isFinishing() || a.isDestroyed() || x instanceof KitWork.Stopped) return;
                if (x == null) done(name, id, v.version, false); else ask("warning", a.getString(R.string.kit_file_kit_not_downloaded), a.getString(R.string.kit_getting_line, name, v.version)).say(KitWork.words(x)).show(a.getString(R.string.common_ok), null, null, null, null, null);
                if (then != null) then.run();
            });
            KitAsk.fetching(a, a.getString(R.string.kit_file_getting_signed), a.getString(R.string.kit_getting_line, name, v.version), "k:" + id);
        }

        /** held: the version that is not offered again now, because the player just chose this file over it */
        private void put(PnkImporter.ProbeResult p, boolean unsigned, String held) {
            File f = file;
            if (f == null) return;
            open("kit", a.getString(R.string.kit_file_putting_kit), a.getString(R.string.kit_getting_line, p.name, p.version), a.getString(R.string.kit_ask_stays_in_use), false, a.getString(R.string.kit_file_unpacking), a.getString(R.string.kit_file_making_settings));
            work(() -> {
                String id = p.titleId.toUpperCase(Locale.ROOT);
                KitWork.put(app, f, p, unsigned);
                step(1);
                PnkFeedClient.hold(app, id, held);
                ui(() -> { closeSteps(); drop(); Feel.accepted(a); changed(true); done(p.name, id, p.version, unsigned); });
            });
        }

        private void done(String name, String id, String version, boolean file) {
            LibraryScanner.Title t = KitShelf.titleOf(app, id);
            String sub = "0.0.0".equals(version) ? a.getString(R.string.kit_file_kit_older_zip) : file ? a.getString(R.string.kit_file_kit_from_file, version) : a.getString(R.string.kit_build_kit_version, version);
            if (t == null) {
                ask("check", a.getString(R.string.kit_file_kit_waits_game), a.getString(R.string.library_cover_description, name, sub)).say(a.getString(R.string.kit_file_not_library_add, name)).show(a.getString(R.string.common_ok), null, null, null, null, null);
                return;
            }
            KitAsk q = ask("check", a.getString(R.string.kit_file_kit_ready), sub).say(file ? a.getString(R.string.kit_file_next_build_file, name) : a.getString(R.string.kit_file_next_build_kit, name, version));
            if (file) q.note(a.getString(R.string.kit_file_keeps_looking));
            q.show(a.getString(R.string.kit_ask_build_game), () -> KitAsk.build(a, id), null, null, a.getString(R.string.kit_ask_later), null);
        }

        // ---- An older .zip kit, and a mod kit ----

        private void older(File f, String id) {
            String name = name(id);
            if (another(id, name)) return;
            step(2);
            PnkFeedClient.FeedEntry e = PnkFeedClient.entryFor(app, id);
            PnkFeedClient.KitVersion v = e == null ? null : e.newest();
            ui(() -> {
                closeSteps();
                KitAsk q = ask("kit", a.getString(R.string.kit_file_older_kit_file), name);
                if (v != null) q.say(a.getString(R.string.kit_file_pnk_signed_available)).card(true, a.getString(R.string.kit_file_better_signed_kit, v.version), a.getString(R.string.kit_file_signed_checked_fixes))
                        .show(a.getString(R.string.kit_get_version, v.version), () -> signedInstead(e.name, id, v), a.getString(R.string.kit_file_change_old_file), () -> trust(f, name, v.version), a.getString(R.string.common_cancel), null);
                else if (nothingRead()) q.say(a.getString(R.string.kit_file_no_internet_try_change))
                        .show(a.getString(R.string.kit_page_try_again), () -> lookAgain(f, id, name), a.getString(R.string.kit_file_change_file), () -> trust(f, name, null), a.getString(R.string.common_cancel), null);
                else q.say(a.getString(R.string.kit_file_no_signed_change_pnk)).card(false, a.getString(R.string.kit_file_not_signed_then), KitAsk.UNSIGNED(a)).trust()
                        .note(a.getString(R.string.kit_file_zip_stays_signed_notice)).show(a.getString(R.string.kit_file_change_and_use), () -> convert(f, name, null), null, null, a.getString(R.string.common_cancel), null);
            });
        }

        private void lookAgain(File f, String id, String name) {
            open("folder", a.getString(R.string.kit_file_older_kit_file), name, null, true, a.getString(R.string.kit_file_looking_signed_game));
            work(() -> {
                PnkFeedClient.syncFeedManual(app, null);
                if (stopped) { drop(); return; }
                older(f, id);
            });
        }

        private void trust(File f, String name, String held) {
            ask("warning", a.getString(R.string.kit_file_change_old_file_question), name).say(a.getString(R.string.kit_file_makes_pnk_zip_stays)).card(false, a.getString(R.string.kit_file_not_signed_then), KitAsk.UNSIGNED(a)).trust()
                    .show(a.getString(R.string.kit_file_change_and_use), () -> convert(f, name, held), null, null, a.getString(R.string.common_cancel), null);
        }

        private void convert(File zip, String name, String held) {
            open("folder", a.getString(R.string.kit_file_changing_older_kit), name, null, true, a.getString(R.string.kit_file_reading_settings_shaders), a.getString(R.string.kit_file_checking_new_pnk), a.getString(R.string.kit_file_putting_in_place));
            work(() -> {
                File pnk;
                try { pnk = OldKit.toPnk(zip, PnkStore.stagingDir(app)); } finally { PnkStore.deleteQuietly(zip); }
                file = pnk;
                if (stopped) { drop(); return; }
                step(1);
                PnkImporter.ProbeResult p = new PnkImporter().probeKit(pnk);
                String id = p.titleId.toUpperCase(Locale.ROOT), why = Kits.pnkCodeProblem(app, pnk, id, p.tier.level);
                if (why != null) {
                    android.util.Log.w("peanuts", "kit file " + fileName + ": " + why);
                    ui(() -> {
                        closeSteps();
                        drop();
                        Feel.refused(a);
                        ask("warning", a.getString(R.string.kit_file_older_kit_cannot_use), name).say(a.getString(R.string.kit_file_changes_game_code_signed_only)).note(a.getString(R.string.kit_file_ask_signed_nothing, nothing()))
                                .show(a.getString(R.string.common_ok), null, a.getString(R.string.kit_file_open_peanuts_kits), () -> page(), null, null);
                    });
                    return;
                }
                step(2);
                KitWork.put(app, pnk, p, true);
                PnkFeedClient.hold(app, id, held);
                ui(() -> { closeSteps(); drop(); Feel.accepted(a); changed(true); done(name, id, p.version, true); });
            });
        }

        private void page() {
            try { a.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/davdxpx/peanuts-kits"))); }
            catch (android.content.ActivityNotFoundException e) { Toasts.makeText(a, a.getString(R.string.kit_file_no_web_app), Toast.LENGTH_LONG).show(); }
        }

        private void mod(File f) {
            ui(() -> {
                closeSteps();
                ask("folder", a.getString(R.string.kit_file_mod_kit), fileName).say(a.getString(R.string.kit_file_belongs_mod))
                        .show(a.getString(R.string.kit_file_add_to_mod), () -> work(() -> addMod(f)), null, null, a.getString(R.string.common_cancel), null);
            });
        }

        private void addMod(File f) throws IOException {
            Kits.Taken t;
            try (InputStream in = new java.io.FileInputStream(f)) { t = Kits.importFile(app, in); }
            ui(() -> {
                closeSteps();
                drop();
                if (t.mod == null) return;
                ask("check", a.getString(R.string.kit_file_mod_kit_added), fileName).say(a.getString(R.string.kit_file_mod_version_with, t.mod.version)).show(a.getString(R.string.common_ok), null, null, null, null, null);
                if (then != null) then.run();
            });
        }

        // ---- A companion ----

        private void companion(File f, boolean allowOlder) throws IOException {
            CompanionFile.Info info;
            try { info = CompanionFile.read(f, fileName); }
            catch (CompanionFile.Refused e) {
                boolean damaged = CompanionFile.Refused.DAMAGED.equals(e.code);
                ui(() -> { if (damaged) pickAnother(a.getString(R.string.kit_file_damaged), refusedText(e)); else if (CompanionFile.Refused.NEEDS_NEWER_APP.equals(e.code)) newerApp(fileName, refusedText(e)); else no(a.getString(R.string.kit_file_companion_cannot_use), fileName, refusedText(e)); });
                return;
            }
            String id = info.titleId.toUpperCase(Locale.ROOT);
            CompanionImport.Target t = CompanionImport.target(app, id);
            String name = t.inLibrary ? t.name : name(id);
            if (another(id, name)) return;
            step(2);
            String sha = PnkStore.sha256File(f);
            java.util.Map<String, List<CompanionPort.Item>> all = KitShelf.catalog(false);
            List<CompanionPort.Item> releases = all == null ? null : all.get(id);
            CompanionPort.Item same = null;
            if (releases != null) for (CompanionPort.Item r : releases) if (sha.equalsIgnoreCase(r.sha256)) same = r;
            CompanionPort.Item known = same;
            String newest = releases == null || releases.isEmpty() ? null : releases.get(0).version;
            ui(() -> {
                closeSteps();
                String sub = a.getString(R.string.kit_file_companion_version_line, name, info.version);
                if (known != null) ask("companion", name, a.getString(R.string.kit_file_companion_version, info.version)).say(a.getString(R.string.kit_file_same_catalog)).card(true, a.getString(R.string.kit_file_checked), a.getString(R.string.kit_file_catalog_checksum_match))
                        .show(a.getString(R.string.kit_file_install), () -> install(f, name, info.version, newest, false, known), null, null, a.getString(R.string.common_cancel), null);
                else ask("warning", a.getString(R.string.kit_file_companion_not_checked), sub).say(a.getString(R.string.kit_file_companion_not_catalog_trust)).trust()
                        .show(a.getString(R.string.kit_file_install), () -> install(f, name, info.version, newest, false, null), null, null, a.getString(R.string.common_cancel), null);
            });
        }


        /** CompanionFile.Refused's canonical English, shown localized by its code; the detail it carries (title ID, versions, runtime) is parsed out, not translated by replacement */
        private String refusedText(CompanionFile.Refused e) {
            String m = e.getMessage() == null ? "" : e.getMessage();
            java.util.regex.Matcher mt;
            if (CompanionFile.Refused.WRONG_TITLE.equals(e.code)
                    && (mt = java.util.regex.Pattern.compile("title ID ([0-9A-Fa-f]+)\\), not (.+)\\.$").matcher(m)).find())
                return a.getString(R.string.kit_file_companion_wrong_title, mt.group(1), mt.group(2));
            if (CompanionFile.Refused.NEEDS_NEWER_APP.equals(e.code)
                    && (mt = java.util.regex.Pattern.compile("companion runtime ([0-9]+), this app has ([0-9]+)").matcher(m)).find())
                return a.getString(R.string.kit_file_companion_needs_newer, mt.group(1), mt.group(2));
            if (CompanionFile.Refused.OLDER.equals(e.code)
                    && (mt = java.util.regex.Pattern.compile("^Version (.+) is older than the installed version (.+)\\.$").matcher(m)).find())
                return a.getString(R.string.kit_file_companion_older_version, mt.group(1), mt.group(2));
            if (CompanionFile.Refused.DAMAGED.equals(e.code)
                    && (mt = java.util.regex.Pattern.compile("\\((.*)\\)\\. Download it again\\.$").matcher(m)).find())
                return a.getString(R.string.kit_file_companion_damaged_detail, mt.group(1));
            if (CompanionFile.Refused.NOT_COMPANION.equals(e.code))
                return a.getString(m.contains("names no game") ? R.string.kit_file_companion_no_game : R.string.kit_file_companion_not_companion);
            return a.getString(R.string.kit_file_companion_not_companion);
        }

        private void newerApp(String sub, String say) {
            closeSteps();
            drop();
            Feel.refused(a);
            ask("warning", a.getString(R.string.kit_file_companion_needs_newer_app), sub).say(say).note(nothing()).show(a.getString(R.string.kit_file_update_the_app), () -> UpdatePage.open(a), null, null, a.getString(R.string.common_cancel), null);
        }

        /** A running game keeps its companion's files open: installed as soon as it is closed */
        private void waitForGame(Runnable then) {
            ask("warning", a.getString(R.string.settings_mods_close_game_title), fileName).say(a.getString(R.string.kit_file_game_running_companion_close)).show(a.getString(R.string.kit_file_install_when_closes), () -> {
                open("companion", a.getString(R.string.settings_mods_close_game_title), fileName, a.getString(R.string.kit_file_keep_app_open), true, a.getString(R.string.kit_file_waiting_game_close));
                work(() -> {
                    while (!stopped && dev.peanuts.companion.Installer.gameRunning(app)) try { Thread.sleep(1000); } catch (InterruptedException e) { stopped = true; }
                    if (stopped) drop(); else ui(then);
                });
            }, null, null, a.getString(R.string.common_cancel), null);
        }

        private void install(File f, String name, String version, String newest, boolean older, CompanionPort.Item known) {
            if (dev.peanuts.companion.Installer.gameRunning(app)) { waitForGame(() -> install(f, name, version, newest, older, known)); return; }
            open("companion", a.getString(R.string.build_step_6), a.getString(R.string.kit_file_companion_version_line, name, version), a.getString(R.string.kit_file_current_companion_stays), false, a.getString(R.string.kit_file_checking_every_part), a.getString(R.string.kit_file_putting_beside_game));
            work(() -> {
                CompanionImport.Done d;
                if (known != null) {   // the catalog's own release: installed as the catalog does, so it counts as checked and gets its updates
                    CompanionImport.Target t = CompanionImport.target(app, known.titleId);
                    CompanionPort.install(known, t.root, app.getCacheDir(), (what, n, total) -> { if ("extract".equals(what)) step(1); }, null, app);
                    ui(() -> installed(name, version, true, t));
                    return;
                }
                try { d = CompanionImport.install(app, f, fileName, wanted, older, (what, n, total) -> { if (!"verify".equals(what)) step(1); }); }
                catch (CompanionFile.Refused e) {
                    ui(() -> {
                        if (CompanionFile.Refused.OLDER.equals(e.code)) {
                            closeSteps();
                            ask("companion", a.getString(R.string.kit_file_companion_older), name).say(refusedText(e)).note(a.getString(R.string.kit_file_current_stays_versions))
                                    .show(a.getString(R.string.kit_install_version, version), () -> install(f, name, version, newest, true, known), null, null, a.getString(R.string.common_cancel), null);
                        } else if (CompanionFile.Refused.NEEDS_NEWER_APP.equals(e.code)) newerApp(a.getString(R.string.kit_file_companion_version_line, name, version), refusedText(e));
                        else no(a.getString(R.string.kit_file_companion_cannot_use), a.getString(R.string.kit_file_companion_version_line, name, version), refusedText(e));
                    });
                    return;
                }
                if (newest != null) PeanutsPrefs.companionKept(app, d.info.titleId.toUpperCase(Locale.ROOT), newest);   // the player just chose the file over it
                ui(() -> installed(name, version, d.result.changed(), d.target));
            });
        }

        private void installed(String name, String version, boolean changed, CompanionImport.Target t) {
            closeSteps();
            drop();
            Feel.accepted(a);
            changed(false);
            ask("check", !changed ? a.getString(R.string.kit_file_have_companion_already) : t.inLibrary && t.built ? a.getString(R.string.kit_file_companion_installed) : a.getString(R.string.kit_file_companion_waits_game), a.getString(R.string.kit_file_companion_version_line, name, version))
                    .say(!changed ? a.getString(R.string.kit_file_nothing_changed) : !t.inLibrary ? a.getString(R.string.kit_file_companion_game_not_library)
                            : !t.built ? a.getString(R.string.kit_file_companion_game_not_built, name) : a.getString(R.string.kit_file_companion_shows_next_start))
                    .show(a.getString(R.string.common_ok), null, null, null, null, null);
        }
    }
}
