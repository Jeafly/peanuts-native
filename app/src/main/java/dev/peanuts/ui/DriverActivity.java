package dev.peanuts.ui;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.RadioButton;
import android.widget.TextView;

import dev.peanuts.app.PeanutBackgroundView;
import dev.peanuts.app.R;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.ConnectException;
import java.net.SocketTimeoutException;
import java.net.URL;
import java.net.UnknownHostException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeSet;

import javax.net.ssl.HttpsURLConnection;

/**
 * Settings › GPU driver (MainActivity's row, and the Readiness check's "Pick a GPU driver"), in place of upstream's three list dialogs. One page:
 * the drivers on the phone (System and each installed one, a row to pick, Remove beside a custom one) and the ways to add one (a download source,
 * a zip in the app's folder, a zip picked anywhere). A source opens its own page: its GitHub releases, newest first, each with its date, its notes
 * (GitHubText) and its files; a file says which Adreno it is made for (DriverMatch) and installs with one tap: downloaded with its progress,
 * unpacked by upstream's GpuDriver.install (DriverPort) and picked. Nothing goes to the network before a source is opened. Back closes a source,
 * then the page; Settings' row shows the pick when it is in front again.
 */
public final class DriverActivity extends Activity {
    public static final int REQUEST_GAME = 8;
    private static final int REQ_ZIP = 1;
    private static final long MAX_ZIP = 512L << 20;   // as upstream's DriverFetch: no driver package is larger
    private static final long CACHE_MS = 10 * 60_000;
    private static final int SHOWN = 8;
    private static final String TAG = "peanuts";

    /** What a source is, in a sentence; a source upstream adds later shows its address only */
    private static final Map<String, Integer> ABOUT = new HashMap<>();
    static {
        ABOUT.put("MrPurple666/purple-turnip", R.string.driver_activity_about_purple_turnip);
        ABOUT.put("K11MCH1/AdrenoToolsDrivers", R.string.driver_activity_about_adrenotools_drivers);
        ABOUT.put("whitebelyash/freedreno_turnip-CI", R.string.driver_activity_about_whitebelyash_turnip_ci);
        ABOUT.put("Weab-chan/freedreno_turnip-CI", R.string.driver_activity_about_weab_chan_turnip_ci);
        ABOUT.put("crueter/GameHub-8Elite-Drivers", R.string.driver_activity_about_gamehub_8elite_drivers);
        ABOUT.put("StevenMXZ/Adreno-Tools-Drivers", R.string.driver_activity_about_stevenmxz_adreno_tools_drivers);
        ABOUT.put("Balemuni/Balemunis-Aurora", R.string.driver_activity_about_balemuni_aurora);
        ABOUT.put("JimVulkan/mali-panvk", R.string.driver_activity_about_mali_panvk);
        ABOUT.put("faux123/panvk-faux123-driver-rp4pro", R.string.driver_activity_about_panvk_faux123_rp4pro);
    }

    static final class Asset {
        final String name, url; final long size; TreeSet<String> gpus = new TreeSet<>();
        Asset(String name, String url, long size) { this.name = name; this.url = url; this.size = size; }
    }

    static final class Release {
        final String title, date, notes; final boolean prerelease; final List<Asset> assets = new ArrayList<>();
        Release(String title, String date, String notes, boolean prerelease) { this.title = title; this.date = date; this.notes = notes; this.prerelease = prerelease; }
    }

    /** A source's releases as last read (this process): kept a few minutes, so going back and forth reads GitHub once */
    private static final class Read { final long at = System.currentTimeMillis(); List<Release> releases; String error; }
    private static final Map<String, Read> READ = new HashMap<>();
    // Both entry points and recreated pages share the same main-thread install guard.
    private static boolean installing;
    private static DriverActivity visiblePage;

    /** A file being installed or done: its progress, then its result */
    private static final class Job { final String url; volatile long done, total; boolean finished; String result; boolean failed; Job(String url) { this.url = url; } }

    private final Handler ui = new Handler(Looper.getMainLooper());
    private LinearLayout content;
    private String gameTitleId, gameName;   // null title ID means the app-wide driver
    private String[] source;   // { owner/name, label } while a source's page shows
    private int shown = SHOWN;
    private Job job;   // one install at a time
    private ProgressBar jobBar;
    private TextView jobText;
    private String fileResult;   // the last install from a file, on the main page
    private boolean fileFailed;
    private String focusSource;   // the source row to focus when its page closes
    private final java.util.Set<String> openNotes = new java.util.HashSet<>();   // the releases whose notes are open (source, title)

    public static void open(Activity a) { a.startActivity(new Intent(a, DriverActivity.class)); }

    public static void openForGame(Activity a, String titleId, String gameName) {
        Intent intent = new Intent(a, DriverActivity.class).putExtra("title_id", titleId).putExtra("game_name", gameName);
        a.startActivityForResult(intent, REQUEST_GAME);
    }

    @Override protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        gameTitleId = getIntent().getStringExtra("title_id");
        gameName = getIntent().getStringExtra("game_name");
        FrameLayout frame = new FrameLayout(this);
        frame.setBackgroundColor(PUi.col(this, R.color.pn_bg));
        frame.addView(new PeanutBackgroundView(this), new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        setContentView(frame);
        content = PUi.page(this, frame, 760);
        ((View) content.getParent()).setFocusable(false);   // past a long text the page scrolls on; as the focus itself it would grey out whole
        try {   // a controller: Settings' focus frame (PadFocus, package-private)
            java.lang.reflect.Method m = Class.forName("dev.peanuts.app.PadFocus").getDeclaredMethod("watch", android.view.Window.class);
            m.setAccessible(true);
            m.invoke(null, getWindow());
        } catch (ReflectiveOperationException | RuntimeException e) { Log.w(TAG, "focus frame: " + e); }
    }

    @Override protected void onStart() {
        super.onStart();
        visiblePage = this;
        render();
    }

    @Override protected void onStop() {
        if (visiblePage == this) visiblePage = null;
        super.onStop();
    }

    private static void installFinished() {
        installing = false;
        if (visiblePage != null && !visiblePage.isFinishing()) visiblePage.render();
    }

    @Override public void onBackPressed() {
        if (source != null) { closeSource(); return; }
        super.onBackPressed();
    }

    @Override public boolean onKeyUp(int keyCode, android.view.KeyEvent e) {
        if (keyCode == android.view.KeyEvent.KEYCODE_BUTTON_B) { onBackPressed(); return true; }   // B is Back, as on Settings
        return super.onKeyUp(keyCode, e);
    }

    private void render() {
        content.removeAllViews();
        jobBar = null; jobText = null;
        if (source == null) main(); else sourcePage();
    }

    // ---- The main page ----

    private void main() {
        content.addView(PUi.header(this, PUi.back(this, v -> finish()), getString(R.string.home_gpu_driver), gameName, null));
        PUi.add(content, PUi.body(this, getString(gameTitleId != null ? R.string.driver_activity_intro_game : R.string.driver_activity_intro_default)), 4);

        List<DriverPort.Driver> drivers = new ArrayList<>();
        String chosen = null;
        String defaultTitle = getString(R.string.driver_activity_default_system);
        try {
            drivers = DriverPort.installed(this);
            File appDriver = DriverPort.selected(this);
            String appChoice = appDriver == null ? null : appDriver.getName();
            if (gameTitleId == null) {
                chosen = appChoice;
            } else {
                chosen = DriverPort.gameChoice(this, gameTitleId);
                String recommended = DriverPort.gameRecommendation(this, gameTitleId);
                defaultTitle = recommended == null ? getString(R.string.game_settings_default_paren, driverName(drivers, appChoice))
                        : getString(R.string.game_settings_rec_paren, driverName(drivers, recommended));
            }
        }
        catch (ReflectiveOperationException | RuntimeException e) { Log.w(TAG, "gpu drivers: " + e); }
        String gpu = DriverPort.gpu();

        PUi.add(content, PUi.section(this, getString(R.string.driver_activity_on_this_phone)), PUi.SECTION_GAP);
        LinearLayout list = PUi.add(content, PUi.listCard(this), 8);
        boolean useDefault = gameTitleId != null && chosen == null;
        if (gameTitleId != null)
            list.addView(choice(defaultTitle, getString(R.string.driver_activity_follow_recommendation), useDefault, null, true));
        boolean useSystem = !useDefault && pickedDriver(drivers, chosen) == null;
        list.addView(choice(getString(R.string.home_section_system), gpu != null ? getString(R.string.driver_activity_system_line_gpu, gpu) : getString(R.string.driver_activity_phone_own_driver), useSystem, null, false));
        for (DriverPort.Driver d : drivers) list.addView(choice(d.name, withProblem(about(d), problem(d)), d.dir.getName().equals(chosen), d, false));

        PUi.add(content, PUi.section(this, getString(R.string.driver_activity_add_driver)), PUi.SECTION_GAP);
        String family = DriverMatch.family(gpu);
        if (gpu != null) PUi.add(content, PUi.small(this, family != null && !family.equals(DriverMatch.MALI)
                ? getString(R.string.driver_activity_phone_gpu_adreno, gpu, family)
                : getString(R.string.driver_activity_phone_gpu, gpu, family == null ? getString(R.string.driver_activity_check_supported_gpus) : MaliDriver.hint())), 8);
        LinearLayout sources = PUi.add(content, PUi.listCard(this), 8);
        String[][] all = new String[0][];
        try { all = DriverPort.sources(); } catch (ReflectiveOperationException | RuntimeException e) { Log.w(TAG, "driver sources: " + e); }
        View focus = null;
        for (String[] s : all) {
            Integer aboutRes = ABOUT.get(s[0]);
            String about = aboutRes == null ? null : getString(aboutRes);
            LinearLayout r = row(s[1], (about != null ? about + "\n" : "") + "github.com/" + s[0], v -> openSource(s));
            r.addView(chevron());
            sources.addView(r);
            if (s[0].equals(focusSource)) focus = r;
        }

        PUi.add(content, PUi.section(this, getString(R.string.driver_activity_from_file)), PUi.SECTION_GAP);
        LinearLayout files = PUi.add(content, PUi.listCard(this), 8);
        List<File> zips = new ArrayList<>();
        try { zips = DriverPort.zips(this); } catch (ReflectiveOperationException | RuntimeException e) { Log.w(TAG, "driver zips: " + e); }
        for (File z : zips) {
            LinearLayout r = row(z.getName(), getString(R.string.driver_activity_in_driver_folder), null);
            Button b = PUi.button(this, getString(R.string.kit_file_install), PUi.Kind.TONAL, v -> installFile(z.getName(), () -> DriverPort.install(this, z)));
            b.setEnabled(!installing);
            r.addView(b);
            files.addView(r);
        }
        LinearLayout pick = row(getString(R.string.driver_activity_pick_zip_file), getString(R.string.driver_activity_pick_zip_line), v -> pickZip());
        pick.addView(chevron());
        files.addView(pick);
        if (installing) {
            ProgressBar bar = Strip.card(this);
            bar.setIndeterminate(true);
            PUi.add(content, bar, 12);
        } else if (fileResult != null) {
            PUi.add(content, PUi.status(this, fileResult, fileFailed ? R.color.pn_danger : R.color.pn_leaf), 12);
        }
        if (focus != null) { View f = focus; f.post(f::requestFocus); focusSource = null; }
    }

    private static DriverPort.Driver pickedDriver(List<DriverPort.Driver> drivers, String folder) {
        for (DriverPort.Driver d : drivers) if (d.dir.getName().equals(folder)) return d;
        return null;
    }

    private String driverName(List<DriverPort.Driver> drivers, String folder) {
        DriverPort.Driver d = pickedDriver(drivers, folder);
        return d == null ? getString(R.string.home_section_system) : d.name;
    }

    /** A known bad build's line for this phone (KnownDrivers through DriverPort.problem), null for none */
    private String problem(DriverPort.Driver d) {
        try { return DriverPort.problem(this, d); } catch (ReflectiveOperationException | RuntimeException e) { Log.w(TAG, "driver problem: " + e); return null; }
    }

    /** The line under a driver's name with a known problem after it, in the danger colour */
    private CharSequence withProblem(String about, String problem) {
        if (problem == null) return about;
        android.text.SpannableStringBuilder s = new android.text.SpannableStringBuilder(about);
        if (s.length() > 0) s.append('\n');
        int from = s.length();
        s.append(problem);
        s.setSpan(new android.text.style.ForegroundColorSpan(getColor(R.color.pn_danger)), from, s.length(), android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        return s;
    }

    /** A driver's line under its name: version and author, and the app's recommendation */
    private String about(DriverPort.Driver d) {
        StringBuilder s = new StringBuilder();
        if (!d.version.isEmpty()) s.append(getString(R.string.kit_row_version, d.version));
        if (!d.author.isEmpty()) {
            String by = getString(R.string.driver_activity_by_author, d.author);
            s.append(s.length() > 0 ? ", " + by : Character.toUpperCase(by.charAt(0)) + by.substring(1));
        }
        if (s.length() > 0) s.append('.');
        if (d.recommended) s.append(s.length() > 0 ? " " : "").append(getString(R.string.game_settings_rec_title)).append('.');
        return s.toString();
    }

    /** A driver to pick: a radio, its name over its line, Remove beside a custom one */
    private LinearLayout choice(String title, CharSequence line, boolean on, DriverPort.Driver d, boolean useDefault) {
        LinearLayout r = row(title, line, v -> pick(d, useDefault));
        RadioButton radio = new RadioButton(this);
        radio.setChecked(on);
        radio.setClickable(false);
        radio.setFocusable(false);
        radio.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        r.addView(radio, 0);
        r.setContentDescription(on ? getString(R.string.driver_activity_title_in_use, title) : title);
        if (d != null) r.addView(PUi.button(this, getString(R.string.cheats_remove), PUi.Kind.QUIET, v -> remove(d)));
        return r;
    }

    private void select(Context c, DriverPort.Driver d, boolean useDefault) throws ReflectiveOperationException {
        if (gameTitleId == null) {
            DriverPort.select(c, d);
        } else {
            String value = useDefault ? null : d == null ? DriverPort.systemChoice() : d.dir.getName();
            DriverPort.gameChoice(c, gameTitleId, value);
        }
    }

    private void pick(DriverPort.Driver d, boolean useDefault) {
        if (installing) return;
        try { select(this, d, useDefault); } catch (ReflectiveOperationException | RuntimeException e) { Log.w(TAG, "pick driver: " + e); }
        Haptics.quiet(150);
        render();
    }

    private void remove(DriverPort.Driver d) {
        if (installing) return;
        PUi.confirmDanger(this, getString(R.string.amiibo_remove_ask, d.name), getString(R.string.driver_activity_remove_message), getString(R.string.gpu_driver_remove), () -> {
            if (installing) return;
            try { DriverPort.remove(this, d); } catch (ReflectiveOperationException | RuntimeException e) { Log.w(TAG, "remove driver: " + e); }
            render();
        });
    }

    private void pickZip() {
        if (installing) return;
        startActivityForResult(new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("*/*")   // some providers label zips otherwise
                .putExtra(Intent.EXTRA_MIME_TYPES, new String[] {"application/zip", "application/x-zip-compressed", "application/octet-stream"}), REQ_ZIP);
    }

    @Override protected void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request, result, data);
        if (request != REQ_ZIP || result != RESULT_OK || data == null || data.getData() == null) return;
        Uri u = data.getData();
        String name = u.getLastPathSegment() == null ? "the zip" : u.getLastPathSegment().replaceAll(".*[/:]", "");
        installFile(name, () -> DriverPort.install(this, u));
    }

    private interface Install { DriverPort.Driver run() throws IOException; }

    /** A zip from the phone: installed and picked off the main thread, the result on the main page */
    private void installFile(String name, Install install) {
        if (installing) return;
        installing = true;
        fileResult = null;
        render();
        new Thread(() -> {
            String msg; boolean failed = false;
            try { DriverPort.Driver d = install.run(); select(this, d, false); msg = installedMessage(d); }
            catch (Throwable e) { failed = true; msg = getString(R.string.driver_activity_not_installed, reason(e)); Log.w(TAG, "driver " + name + ": " + e); }
            String m = msg; boolean f = failed;
            ui.post(() -> { fileResult = m; fileFailed = f; installFinished(); });
        }, "peanuts-driver-file").start();
    }

    // ---- A source's page ----

    private void openSource(String[] s) { source = s; shown = SHOWN; render(); content.post(() -> { View b = content.findFocus(); if (b == null) content.requestFocus(); }); }

    private void closeSource() { focusSource = source[0]; source = null; render(); }

    private void sourcePage() {
        String repo = source[0];
        content.addView(PUi.header(this, PUi.back(this, v -> closeSource()), source[1], "github.com/" + repo, null));
        Integer aboutRes = ABOUT.get(repo);
        String about = aboutRes == null ? null : getString(aboutRes);
        if (about != null) PUi.add(content, PUi.body(this, about), 4);
        Read r = READ.get(repo);
        if (r == null || System.currentTimeMillis() - r.at > CACHE_MS) { load(repo); r = null; }
        if (r == null) {
            ProgressBar bar = Strip.card(this);
            bar.setIndeterminate(true);
            PUi.add(content, bar, 20);
            return;
        }
        if (r.error != null) {
            PUi.add(content, PUi.body(this, getString(R.string.driver_activity_releases_not_loaded, r.error)), 16);
            LinearLayout row = PUi.row(this);
            row.addView(PUi.button(this, getString(R.string.home_try_again_row), PUi.Kind.TONAL, v -> { READ.remove(repo); render(); }), PUi.wrap());
            PUi.add(content, row, 10);
            return;
        }
        if (r.releases.isEmpty()) { PUi.add(content, PUi.body(this, getString(R.string.driver_activity_no_driver_zips)), 16); return; }
        String phone = DriverMatch.family(DriverPort.gpu());
        Map<String, String> from = installedFrom();
        for (int i = 0; i < r.releases.size() && i < shown; i++) PUi.add(content, release(r.releases.get(i), phone, from), i == 0 ? 16 : 12);
        if (r.releases.size() > shown) {
            LinearLayout row = PUi.row(this);
            row.addView(PUi.button(this, getString(R.string.driver_activity_show_older_releases), PUi.Kind.TONAL, v -> { shown += SHOWN; render(); }), PUi.wrap());
            PUi.add(content, row, 12);
        }
    }

    /** A release, short: its name and date, Notes and Install on the right (with several files: Notes there, the files below, each with Install); the
     *  notes open under it */
    private View release(Release r, String phone, Map<String, String> from) {
        LinearLayout card = PUi.card(this);
        card.setPadding(PUi.dp(this, 18), PUi.dp(this, 12), PUi.dp(this, 12), PUi.dp(this, 12));
        String when = r.prerelease ? getString(R.string.driver_activity_pre_release, day(r.date)) : day(r.date);
        TextView notes = null;
        Button toggle = null;
        if (!r.notes.trim().isEmpty()) {
            String key = source[0] + "\n" + r.title;
            TextView n = notes = GitHubTextStyle.view(this, r.notes);
            n.setFocusable(false);   // the buttons are the stops; the page scrolls with them
            n.setPadding(0, 0, 0, 0);
            n.setVisibility(openNotes.contains(key) ? View.VISIBLE : View.GONE);
            String notesLabel = getString(R.string.driver_activity_notes), hideLabel = getString(R.string.library_hide) + " " + notesLabel;
            Button t = toggle = PUi.button(this, openNotes.contains(key) ? hideLabel : notesLabel, PUi.Kind.QUIET, null);
            t.setOnClickListener(v -> {
                boolean open = !openNotes.remove(key);
                if (open) openNotes.add(key);
                n.setVisibility(open ? View.VISIBLE : View.GONE);
                t.setText(open ? hideLabel : notesLabel);
            });
        }
        if (r.assets.size() == 1) card.addView(file(r.assets.get(0), r.title, when, phone, from, toggle));
        else {
            LinearLayout head = PUi.row(this);
            LinearLayout col = new LinearLayout(this);
            col.setOrientation(LinearLayout.VERTICAL);
            col.addView(PUi.text(this, r.title, 17, R.color.pn_text, 700));
            col.addView(PUi.small(this, when + ", " + getString(R.string.mods_count_file_many, r.assets.size()) + "."));
            head.addView(col, PUi.weight());
            if (toggle != null) head.addView(toggle);
            card.addView(head);
        }
        if (notes != null) PUi.add(card, notes, 10);
        if (r.assets.size() > 1) for (Asset a : r.assets) PUi.add(card, file(a, null, null, phone, from, null), 12);
        return card;
    }

    /** A file's row: its name over its size and GPUs (a release's only file: the release's name, and its date first), Install on the right; under it,
     *  its progress or its result */
    private View file(Asset a, String title, String when, String phone, Map<String, String> from, View beside) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        LinearLayout top = PUi.row(this);
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.addView(title != null ? PUi.text(this, title, 17, R.color.pn_text, 700) : PUi.text(this, a.name, 15, R.color.pn_text, 600));
        String gpus = DriverMatch.words(a.gpus);
        boolean other = DriverMatch.otherGpu(a.gpus, phone);
        col.addView(PUi.small(this, (when != null ? when + ", " : "") + mb(a.size) + (gpus.isEmpty() ? "." : getString(R.string.driver_activity_for_gpus, gpus))));
        boolean installed = from.containsKey(a.url);
        boolean mine = job != null && job.url.equals(a.url);
        if (other) PUi.add(col, PUi.status(this, getString(R.string.driver_activity_not_made_for_phone, DriverPort.gpu()), R.color.pn_danger), 2);
        else if (installed && !(mine && job.finished)) PUi.add(col, PUi.status(this, getString(R.string.driver_activity_installed_from_file), R.color.pn_leaf), 2);   // else the install's own line says it
        top.addView(col, PUi.weight());
        Button b = PUi.button(this, installed ? getString(R.string.driver_activity_install_again) : getString(R.string.kit_file_install), other || installed ? PUi.Kind.TONAL : PUi.Kind.PRIMARY, v -> {
            if (!other) { download(a); return; }
            new Sheet(this).setTitle(getString(R.string.driver_activity_install_name, a.name)).setMessage(getString(R.string.driver_activity_install_message, gpus, DriverPort.gpu())).setPositiveButton(getString(R.string.kit_file_install), (d, w) -> download(a)).setNegativeButton(getString(R.string.common_cancel), null).show();
        });
        b.setEnabled(!installing);
        if (beside != null) top.addView(beside);
        top.addView(b);
        box.addView(top);
        if (mine) {
            if (!job.finished) {
                jobBar = Strip.card(this);
                jobText = PUi.small(this, "");
                PUi.add(box, jobBar, 8);
                PUi.add(box, jobText, 4);
                progress();
            } else {
                PUi.add(box, PUi.status(this, job.result, job.failed ? R.color.pn_danger : R.color.pn_leaf), 8);
            }
        }
        return box;
    }

    private void progress() {
        if (jobBar == null || job == null) return;
        jobBar.setIndeterminate(job.total <= 0);
        if (job.total > 0) { jobBar.setMax(1000); jobBar.setProgress((int) (job.done * 1000 / job.total)); }
        jobText.setText(job.done >= job.total && job.total > 0 ? getString(R.string.kit_file_install) + "…" : getString(R.string.kit_getting_download, mb(job.done), mb(job.total)));
    }

    /** Downloads a file into the cache with its progress, installs it through upstream and picks it */
    private void download(Asset a) {
        if (installing) return;
        installing = true;
        Job j = job = new Job(a.url);
        j.total = a.size;
        render();
        Context app = getApplicationContext();
        new Thread(() -> {
            String msg; boolean failed = false;
            File tmp = null;
            try {
                if (a.size > MAX_ZIP) throw new IOException(getString(R.string.driver_activity_error_file_too_large));
                tmp = File.createTempFile("driver-", ".zip", app.getCacheDir());
                HttpsURLConnection c = open(a.url, "application/octet-stream");
                long last = 0;
                try (InputStream in = c.getInputStream(); OutputStream out = new FileOutputStream(tmp)) {
                    byte[] buf = new byte[1 << 16];
                    int k;
                    while ((k = in.read(buf)) > 0) {
                        j.done += k;
                        if (j.done > MAX_ZIP) throw new IOException(getString(R.string.driver_activity_error_download_too_large));
                        out.write(buf, 0, k);
                        long now = System.currentTimeMillis();
                        if (now - last > 250) { last = now; ui.post(this::progress); }
                    }
                } finally { c.disconnect(); }
                ui.post(this::progress);
                DriverPort.Driver d;
                try (InputStream in = new FileInputStream(tmp)) { d = DriverPort.install(app, in, a.name.replaceAll("(?i)(\\.adpkg)?\\.zip$", "")); }
                select(app, d, false);
                prefs().edit().putString(a.url, d.dir.getName()).apply();
                msg = installedMessage(d);
            } catch (Throwable e) {
                failed = true;
                msg = getString(R.string.driver_activity_not_installed, reason(e));
                Log.w(TAG, "driver download " + a.url + ": " + e);
            } finally { if (tmp != null && !tmp.delete()) tmp.deleteOnExit(); }
            String m = msg; boolean f = failed;
            ui.post(() -> { j.finished = true; j.result = m; j.failed = f; installFinished(); });
        }, "peanuts-driver-download").start();
    }

    private String installedMessage(DriverPort.Driver d) {
        return getString(R.string.driver_activity_installed_picked, d.name);
    }

    private void load(String repo) {
        new Thread(() -> {
            Read r = new Read();
            try { r.releases = releases(repo); }
            catch (Throwable e) { r.error = reason(e); r.releases = new ArrayList<>(); Log.w(TAG, "driver releases " + repo + ": " + e); }
            ui.post(() -> { READ.put(repo, r); if (source != null && source[0].equals(repo) && !isFinishing() && !isDestroyed()) render(); });
        }, "peanuts-driver-releases").start();
    }

    /** A source's releases with .zip files, newest first (GitHub's order); network, off the main thread */
    private List<Release> releases(String repo) throws Exception {
        HttpsURLConnection c = open("https://api.github.com/repos/" + repo + "/releases?per_page=30", "application/vnd.github+json");
        String body;
        try (InputStream in = c.getInputStream()) { body = new String(dev.peanuts.app.Streams.readAll(in), StandardCharsets.UTF_8); }
        finally { c.disconnect(); }
        List<Release> out = new ArrayList<>();
        JSONArray rel = new JSONArray(body);
        for (int k = 0; k < rel.length(); k++) {
            JSONObject o = rel.getJSONObject(k);
            if (o.optBoolean("draft")) continue;
            String tag = o.optString("tag_name", ""), name = o.optString("name", "").trim(), notes = o.isNull("body") ? "" : o.optString("body", "");
            String title = name.isEmpty() ? tag : name;
            if (!title.contains(" ")) title = title.replaceAll("(?i)(\\.adpkg)?(\\.zip)?$", "").replace('_', ' ');   // a file's name as the release's: "turnip mrpurple T30-toasted"
            Release r = new Release(title, o.optString("published_at", ""), notes, o.optBoolean("prerelease"));
            JSONArray as = o.optJSONArray("assets");
            for (int j = 0; as != null && j < as.length(); j++) {
                JSONObject a = as.getJSONObject(j);
                String n = a.optString("name", ""), url = a.optString("browser_download_url", "");
                if (n.toLowerCase(Locale.ROOT).endsWith(".zip") && url.startsWith("https://")) r.assets.add(new Asset(n, url, a.optLong("size", 0)));
            }
            if (r.assets.isEmpty()) continue;
            List<String> names = new ArrayList<>();
            for (Asset a : r.assets) names.add(a.name);
            for (Asset a : r.assets) a.gpus = DriverMatch.forFile(a.name, names, r.title + " " + tag, notes, repo);
            out.add(r);
        }
        return out;
    }

    private HttpsURLConnection open(String url, String accept) throws IOException {
        URL u = new URL(url);
        if (!"https".equals(u.getProtocol())) throw new IOException(getString(R.string.driver_activity_error_not_https));
        HttpsURLConnection c = (HttpsURLConnection) u.openConnection();
        c.setRequestProperty("User-Agent", "PeanutsNative-driver-page");
        c.setRequestProperty("Accept", accept);
        c.setConnectTimeout(15000);
        c.setReadTimeout(30000);
        c.setInstanceFollowRedirects(true);   // a release file redirects to GitHub's storage (https to https)
        int code = c.getResponseCode();
        if (code == 403 || code == 429) { c.disconnect(); throw new IOException(getString(R.string.driver_activity_error_github_limit)); }
        if (code != 200) { c.disconnect(); throw new IOException(getString(R.string.driver_activity_error_github_answered, code)); }
        return c;
    }

    /** A failure for the page: what went wrong in a few words (the details go to the log) */
    private String reason(Throwable e) {
        if (e instanceof UnknownHostException || e instanceof ConnectException) return getString(R.string.driver_activity_no_github_connection);
        if (e instanceof SocketTimeoutException) return getString(R.string.update_problem_github_no_answer);
        String m = e.getMessage();
        return m != null && !m.isEmpty() ? m : e.getClass().getSimpleName();
    }

    // ---- small parts ----

    /** Which release file each installed driver came from (its address → the driver's folder), as long as the driver is still installed */
    private Map<String, String> installedFrom() {
        Map<String, String> out = new HashMap<>();
        List<String> dirs = new ArrayList<>();
        try { for (DriverPort.Driver d : DriverPort.installed(this)) dirs.add(d.dir.getName()); } catch (ReflectiveOperationException | RuntimeException e) { return out; }
        for (Map.Entry<String, ?> e : prefs().getAll().entrySet()) if (e.getValue() instanceof String && dirs.contains(e.getValue())) out.put(e.getKey(), (String) e.getValue());
        return out;
    }

    private SharedPreferences prefs() { return getSharedPreferences("peanuts_drivers", MODE_PRIVATE); }

    /** A list row: a title over a line or two; with l, the whole row is the target */
    private LinearLayout row(CharSequence title, CharSequence line, View.OnClickListener l) {
        LinearLayout r = PUi.row(this);
        r.setPadding(PUi.dp(this, 12), PUi.dp(this, 10), PUi.dp(this, 12), PUi.dp(this, 10));
        r.setMinimumHeight(PUi.dp(this, 60));
        if (l != null) {
            r.setBackground(PUi.ripple(this, PUi.round(Color.TRANSPARENT, PUi.dp(this, 14), 0, 0)));
            r.setOnClickListener(Haptics.on(Haptics.Word.TICK, l));
            r.setFocusable(true);
        }
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setPadding(PUi.dp(this, 6), 0, PUi.dp(this, 8), 0);
        col.addView(PUi.text(this, title, 16, R.color.pn_text, 600));
        if (line != null && line.length() > 0) col.addView(PUi.small(this, line));
        r.addView(col, PUi.weight());
        return r;
    }

    private View chevron() {
        android.widget.ImageView ch = new android.widget.ImageView(this);
        ch.setImageDrawable(PUi.icon(this, R.drawable.ic_chevron, R.color.pn_text_2));
        ch.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        ch.setLayoutParams(new LinearLayout.LayoutParams(PUi.dp(this, 20), PUi.dp(this, 20)));
        return ch;
    }

    private static String mb(long bytes) { return bytes >= 1 << 20 ? String.format(Locale.US, "%.1f MB", bytes / 1048576.0) : String.format(Locale.US, "%.0f KB", bytes / 1024.0); }

    /** "2026-08-17T12:38:01Z" → "17 Aug 2026" */
    private static String day(String date) {
        try { return java.time.LocalDate.parse(date.substring(0, 10)).format(java.time.format.DateTimeFormatter.ofPattern("d MMM yyyy", Locale.getDefault())); }
        catch (RuntimeException e) { return date; }
    }

}
