package dev.peanuts.ui;

import android.app.Activity;
import android.app.ActivityManager;
import android.app.ActivityOptions;
import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.ClipData;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import dev.peanuts.app.R;
import dev.peanuts.build.BuildLog;
import dev.peanuts.build.BuildLogBundle;
import dev.peanuts.build.BuildLogProvider;
import dev.peanuts.build.BuildLogShare;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TimeZone;
import java.util.function.Supplier;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Share build log's screens: the sheet that makes one game's bundle ({@link BuildLogShare#make}) and offers Share or Save to a folder, Share log's choice
 * between the newest game run and the newest build ({@link #shareLog}, its words in {@link LogChoice}), and the button on upstream's Prepare card. Every place
 * that shares a log asks which when there are both: Settings › Share log and the game's Storage tab (MainActivity), Home's build card (Library), the Prepare
 * card and its Manage sheet (Ondevice), the "Game stopped" notice (ExitWatch), each one hook line in an upstream file. The control interface's share_build_log
 * makes the same bundle (no screen).
 */
public final class BuildLogUi {
    /** Save to a folder's file picker; its result comes through LibrarySettings.result (MainActivity's one hook line for every picker) */
    public static final int REQ_SAVE = 71;
    private static final String TAG = "peanuts.build", PREFS = "peanuts_buildlog", SAVE = "_save";
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private BuildLogUi() {}

    /**
     * The game's bundle, made now, in a sheet: what is in it, then Share or Save to a folder. name: the game's name as the caller knows it, or null (the
     * bundle then finds it); gameName: the name for the sheet's title, looked up on Share log's worker (BuildLogShare.gameName reads the launcher's list)
     */
    private static void share(Activity a, String titleId, String name, String gameName) {
        Context app = a.getApplicationContext();
        String shown = gameName != null && !gameName.isEmpty() ? gameName : String.valueOf(titleId);
        Sheet.Body box = new Sheet.Body(a);
        ProgressBar bar = Strip.card(a);
        bar.setIndeterminate(true);
        box.group(bar);
        TextView text = PUi.body(a, "");
        text.setVisibility(View.GONE);
        box.add(text, 0);   // in the bar's place: the bar goes when it shows
        AlertDialog d = PUi.sheet(a, a.getString(R.string.build_log_title, shown), box).setPositiveButton(a.getString(R.string.build_log_share_button), null).setNeutralButton(a.getString(R.string.build_log_save_to_folder), null).setNegativeButton(a.getString(R.string.common_cancel), null).show();
        Button share = d.getButton(AlertDialog.BUTTON_POSITIVE), save = d.getButton(AlertDialog.BUTTON_NEUTRAL);
        share.setEnabled(false);
        save.setEnabled(false);
        new Thread(() -> {
            BuildLogShare.Made m = null;
            String error = null;
            try { m = BuildLogShare.make(app, titleId, name, BuildLogShare.outDir(app)); }
            catch (IOException | RuntimeException e) { error = e.getMessage() == null ? e.toString() : e.getMessage(); Log.w(TAG, "build log of " + titleId, e); }
            BuildLogShare.Made fm = m;
            String fe = error;
            MAIN.post(() -> {
                if (a.isFinishing() || a.isDestroyed() || !d.isShowing()) return;
                bar.setVisibility(View.GONE);
                text.setVisibility(View.VISIBLE);
                if (fm == null || !fm.anything) {
                    text.setText(fm == null ? a.getString(R.string.build_log_state_failed, sentence(a, fe)) : a.getString(R.string.build_log_none, shown));
                    share.setVisibility(View.GONE);
                    save.setVisibility(View.GONE);
                    d.getButton(AlertDialog.BUTTON_NEGATIVE).setText(a.getString(R.string.common_ok));
                    return;
                }
                text.setText(contents(a, fm));
                share.setEnabled(true);
                save.setEnabled(true);
                share.setOnClickListener(v -> { d.dismiss(); send(a, fm.zip, fm.name); });
                save.setOnClickListener(v -> { d.dismiss(); saveTo(a, fm.zip); });
            });
        }, "peanuts-build-log").start();
    }

    /** What the sheet says the bundle holds */
    static String contents(Activity a, BuildLogShare.Made m) {
        return a.getString(R.string.build_log_contents, m.files, BuildLogBundle.size(m.bytes), m.cut ? a.getString(R.string.build_log_contents_cut) : "");
    }

    /** A reason in a sentence, for the error lines */
    private static String sentence(Context c, String s) {
        if (s == null || s.isEmpty()) return c.getString(R.string.build_log_unknown_reason);
        return s.endsWith(".") ? s : s + ".";
    }

    /** ACTION_SEND of the zip, read-only, on the display the app is on (the Thor's two screens: the chooser comes up where the player tapped) */
    static void send(Activity a, File zip, String name) {
        Uri uri = BuildLogProvider.uri(a, zip);
        Intent send = new Intent(Intent.ACTION_SEND).setType("application/zip").putExtra(Intent.EXTRA_STREAM, uri)
                .putExtra(Intent.EXTRA_SUBJECT, a.getString(R.string.build_log_share_subject, name)).putExtra(Intent.EXTRA_TITLE, zip.getName());
        send.setClipData(ClipData.newRawUri(zip.getName(), uri));
        send.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        Intent chooser = Intent.createChooser(send, a.getString(R.string.build_log_share_chooser));
        try {
            a.startActivity(chooser, onThisDisplay(a));
        } catch (ActivityNotFoundException | SecurityException e) {
            Log.w(TAG, "share build log: " + e);
            new Sheet(a).setMessage(a.getString(R.string.build_log_no_share_app))
                    .setPositiveButton(a.getString(R.string.build_log_save_folder), (x, w) -> saveTo(a, zip)).setNegativeButton(a.getString(R.string.common_cancel), null).show();
        }
    }

    private static android.os.Bundle onThisDisplay(Activity a) {
        try { return a.getDisplay() == null ? null : ActivityOptions.makeBasic().setLaunchDisplayId(a.getDisplay().getDisplayId()).toBundle(); }
        catch (RuntimeException e) { return null; }
    }

    /** Save to a folder: the system's file picker makes the file, the zip is copied into it ({@link #result}) */
    static void saveTo(Activity a, File zip) {
        a.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(SAVE, zip.getPath()).apply();   // the picker may outlive this process
        Intent i = new Intent(Intent.ACTION_CREATE_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("application/zip").putExtra(Intent.EXTRA_TITLE, zip.getName());
        try { a.startActivityForResult(i, REQ_SAVE, onThisDisplay(a)); }
        catch (ActivityNotFoundException e) { Toasts.makeText(a, a.getString(R.string.build_log_no_picker), Toast.LENGTH_LONG).show(); }
    }

    /** The file picker's answer (LibrarySettings.result asks here first); true when it was Save to a folder's */
    public static boolean result(Activity a, int request, int result, Intent data) {
        if (request != REQ_SAVE) return false;
        String p = a.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(SAVE, null);
        a.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().remove(SAVE).apply();
        if (result != Activity.RESULT_OK || data == null || data.getData() == null || p == null) return true;
        File zip = new File(p);
        Uri to = data.getData();
        Context app = a.getApplicationContext();
        new Thread(() -> {
            String msg;
            if (!zip.isFile()) msg = app.getString(R.string.build_log_gone);
            else try (InputStream in = new FileInputStream(zip); OutputStream out = app.getContentResolver().openOutputStream(to, "w")) {
                if (out == null) throw new IOException("the folder took no file");
                byte[] b = new byte[64 << 10];
                for (int n; (n = in.read(b)) > 0; ) out.write(b, 0, n);
                msg = app.getString(R.string.build_log_saved, zip.getName());
            } catch (IOException | RuntimeException e) {
                Log.w(TAG, "save build log: " + e);
                msg = app.getString(R.string.build_log_not_saved, sentence(app, e.getMessage()));
            }
            String fm = msg;
            MAIN.post(() -> Toasts.makeText(app, fm, Toast.LENGTH_LONG).show());
        }, "peanuts-build-log-save").start();
        return true;
    }

    // ---- Share log: a game run or a build ----

    /**
     * What Share log needs to know before it can ask: the newest run log, the build's log and jobs, the game's name in the launcher's list, the exit record
     * and the running processes. All of it is read on a worker ({@link #anyPick}, {@link #gamePick}): on an SD card or a USB drive that can take seconds, and
     * the tap's screen would stall that long. A second tap meanwhile starts nothing (OffMain)
     */
    private static final OffMain LOOK = new OffMain(java.util.concurrent.Executors.newSingleThreadExecutor(r -> new Thread(r, "peanuts-share-log")), MAIN::post);

    /** What a Share log tap found: what to share, and the words of the choice */
    private static final class Pick {
        int what = LogChoice.NONE;
        CharSequence title, run, build;   // the choice's title and its two lines (ASK only)
        File runLog, digest;              // the run to share, and the digest the "Game stopped" notice wrote beside it (or null)
        String buildTitle, buildName;     // the build's game: its title ID, and its name for the sheet
    }

    /**
     * Settings › Share log: the newest run of any game and the newest build of any game. With both, the player picks one (each says when it happened and how it
     * ended, LogChoice); with one, it is shared at once. runLog: MainActivity's own Share log of the newest run (also its "No log yet." when there is none)
     */
    public static void shareLog(Activity a, Runnable runLog) {
        Context app = a.getApplicationContext();
        LOOK.run(() -> anyPick(app), () -> alive(a), p -> {
            if (p.what == LogChoice.BUILD) { share(a, p.buildTitle, null, p.buildName); return; }
            if (p.what != LogChoice.ASK) { runLog.run(); return; }
            ask(a, p.title, p.run, runLog, p.build, () -> share(a, p.buildTitle, null, p.buildName));
        }, e -> notRead(a, e));
    }

    /** Settings' choice, read on the worker */
    private static Pick anyPick(Context c) {
        Pick p = new Pick();
        File run = newestRunLog(c, null);
        BuildLogShare.Found b = BuildLogShare.found(c, null);
        p.what = LogChoice.choose(run != null, b != null);
        if (b == null) return p;
        p.buildTitle = b.titleId;
        p.buildName = BuildLogShare.gameName(c, b.titleId);
        if (p.what != LogChoice.ASK) return p;
        String rt = run.getName().length() > 16 ? run.getName().substring(0, 16) : "";
        if (rt.equalsIgnoreCase(b.titleId)) {   // both of one game: its name in the title, so each line has room for when and how
            p.title = c.getString(R.string.build_log_share_title, p.buildName);
            p.run = runLine(c, run);
            p.build = buildLine(c, b);
            return p;
        }
        String rn = run.getName().startsWith("selftest") ? c.getString(R.string.build_log_graphics_selftest) : BuildLogShare.gameName(c, rt);
        p.title = c.getString(R.string.library_share_log);
        p.run = PUi.joined(rn, runLine(c, run));
        p.build = PUi.joined(p.buildName, buildLine(c, b));
        return p;
    }

    /**
     * A game's Share log (its page's Storage tab, its build card on Home, the Prepare card and its menu, the "Game stopped" notice): its newest run and its build.
     * With both, the player picks one; with one, it is shared at once. run: the run to offer (the notice's), null for the game's newest; shareRun: how the caller
     * shares that run (upstream's own Share log, with its "No log of this game yet." when there is none), null for MainActivity's shareLog(log, digest)
     */
    public static void shareLog(Activity a, String titleId, String name, File run, Runnable shareRun) {
        Context app = a.getApplicationContext();
        LOOK.run(() -> gamePick(app, titleId, name, run), () -> alive(a), p -> {
            Runnable runShare = shareRun != null ? shareRun : () -> shareRun(a, p.runLog, p.digest);
            switch (p.what) {
                case LogChoice.ASK: ask(a, p.title, p.run, runShare, p.build, () -> share(a, titleId, name, p.buildName)); return;
                case LogChoice.RUN: runShare.run(); return;
                case LogChoice.BUILD: share(a, titleId, name, p.buildName); return;
                default:
                    if (shareRun != null) shareRun.run();   // the caller's own sentence for no log
                    else share(a, titleId, name, p.buildName);   // the sheet's "No build log of ... yet"
            }
        }, e -> notRead(a, e));
    }

    /** A game's choice, read on the worker */
    private static Pick gamePick(Context c, String titleId, String name, File run) {
        Pick p = new Pick();
        p.runLog = run != null && run.isFile() ? run : newestRunLog(c, titleId);
        p.digest = p.runLog == null ? null : digestOf(p.runLog);
        BuildLogShare.Found b = titleId == null ? null : BuildLogShare.found(c, titleId);
        p.what = LogChoice.choose(p.runLog != null, b != null);
        p.buildTitle = titleId;
        p.buildName = name != null && !name.isEmpty() ? name : BuildLogShare.gameName(c, titleId);
        if (p.what == LogChoice.ASK) {
            p.title = c.getString(R.string.build_log_share_title, p.buildName);
            p.run = runLine(c, p.runLog);
            p.build = buildLine(c, b);
        }
        return p;
    }

    /** The tap's screen is still there for the answer */
    private static boolean alive(Activity a) { return !a.isFinishing() && !a.isDestroyed(); }

    /** The worker could not read what Share log needs (no access to a folder, an unreadable file): said, nothing shared */
    private static void notRead(Activity a, Exception e) {
        Log.w(TAG, "share log: " + e);
        Toasts.makeText(a, a.getString(R.string.build_log_could_not_read, sentence(a, e.getMessage())), Toast.LENGTH_LONG).show();
    }

    /** The choice: two rows, the game run and the build, each with its line */
    private static void ask(Activity a, CharSequence title, CharSequence run, Runnable shareRun, CharSequence build, Runnable shareBuild) {
        Sheet.Body box = new Sheet.Body(a);
        AlertDialog[] d = new AlertDialog[1];
        PUi.Setting r = new PUi.Setting(a, "", a.getString(R.string.build_log_newest_run), v -> { d[0].dismiss(); shareRun.run(); }).value(run).chevron(a);
        Icons.tile((TextView) r.view.getChildAt(0), "log-run");
        box.row(r.view);
        PUi.Setting b = new PUi.Setting(a, "", a.getString(R.string.build_log_newest_build), v -> { d[0].dismiss(); shareBuild.run(); }).value(build).chevron(a);
        Icons.tile((TextView) b.view.getChildAt(0), "log-build");
        box.row(b.view);
        d[0] = PUi.sheet(a, title, box).setNegativeButton(a.getString(R.string.common_cancel), null).show();
    }

    /** The newest run log (&lt;app files&gt;/logs/&lt;title ID&gt;-&lt;time&gt;.log, LogProvider) of one game, or of any run (titleId null: the self-test's too); null when there is none */
    static File newestRunLog(Context c, String titleId) {
        File ext = c.getExternalFilesDir(null);
        String t = titleId == null ? null : titleId.trim().toUpperCase(Locale.ROOT) + "-";
        File[] l = ext == null ? null : new File(ext, "logs").listFiles((d, n) -> n.endsWith(".log") && (t == null || n.toUpperCase(Locale.ROOT).startsWith(t)));
        if (l == null || l.length == 0) return null;
        File best = l[0];
        for (File f : l) if (f.lastModified() > best.lastModified()) best = f;
        return best;
    }

    /** The run's line (LogChoice.runLine): its exit record (ExitWatch's last-exit.txt in the app's files) when it is that run's, else the end of its log */
    private static String runLine(Context c, File run) {
        Map<String, String> rec = LogChoice.record(BuildLog.tail(new File(c.getFilesDir(), "last-exit.txt"), 16 << 10));
        boolean alive = false;
        if (run.getName().equals(rec.get("log"))) {
            int pid = -1;
            try { pid = Integer.parseInt(String.valueOf(rec.get("pid"))); } catch (NumberFormatException e) { /* no pid: not running */ }
            ActivityManager am = c.getSystemService(ActivityManager.class);
            List<ActivityManager.RunningAppProcessInfo> ps = am == null ? null : am.getRunningAppProcesses();
            if (ps != null) for (ActivityManager.RunningAppProcessInfo p : ps) if (p.pid == pid && p.processName != null && p.processName.endsWith(":game")) alive = true;
        }
        return localize(c, LogChoice.runLine(run.getName(), run.lastModified(), BuildLog.tail(run, 32 << 10), rec, alive, System.currentTimeMillis(), TimeZone.getDefault()));
    }

    /** The build's line: its job's when the job changed after the build log, else the build log's newest run */
    private static String buildLine(Context c, BuildLogShare.Found b) {
        long now = System.currentTimeMillis();
        TimeZone z = TimeZone.getDefault();
        String fromLog = b.log == null ? null : LogChoice.buildLine(b.log, buildsNow(b.titleId), now, z);
        boolean job = b.jobState != null && !b.jobState.isEmpty();
        if (job && (fromLog == null || Math.max(b.jobUpdated, b.jobCreated) > b.logChanged)) return localize(c, LogChoice.jobLine(b.jobState, b.jobStep, b.jobCreated, b.jobUpdated, now, z));
        return fromLog != null ? localize(c, fromLog) : c.getString(R.string.build_log_oldest_build);
    }

    // ---- LogChoice's lines as the player reads them ----
    // LogChoice stays plain Java and returns its canonical English sentence (a closed set: how it ended, when, how long); here that
    // sentence is parsed back and rebuilt from localized words, reusing existing keys. A part with no existing word (Crashed, a bare
    // Failed/Not started yet, the finishing-graphics-setup step, a month's abbreviation, s/h units) stays as LogChoice wrote it.

    private static final Pattern LOG_RUNNING = Pattern.compile("^(Running now|Building now), started (.+)$");
    private static final Pattern LOG_DAY = Pattern.compile("^(.+?) (today|yesterday) at (\\d{2}:\\d{2})(?: after (.+))?$");
    private static final Pattern LOG_DATE = Pattern.compile("^(.+?) on (\\d{1,2} [A-Z][a-z]{2}(?: \\d{4})?) at (\\d{2}:\\d{2})(?: after (.+))?$");
    private static final Pattern LOG_WHILE = Pattern.compile("^(.+?) while (.+)$");
    private static final Pattern LOG_MINUTES = Pattern.compile("^(\\d+) min$");

    /** One LogChoice line (runLine/buildLine/jobLine) in the player's language; an unrecognized sentence is shown as it came */
    private static String localize(Context c, String line) {
        if (line == null) return null;
        Matcher m = LOG_RUNNING.matcher(line);
        if (m.matches()) return joined(c, c.getString(m.group(1).startsWith("Running") ? R.string.mods_running : R.string.build_page_building), whenText(c, m.group(2)));
        m = LOG_DAY.matcher(line);
        if (m.matches()) return ended(c, m.group(1), c.getString("today".equals(m.group(2)) ? R.string.online_last_today : R.string.online_last_yesterday) + " " + m.group(3), m.group(4));
        m = LOG_DATE.matcher(line);
        if (m.matches()) return ended(c, m.group(1), dateText(c, m.group(2)) + " " + m.group(3), m.group(4));
        if (line.equals("Finished")) return c.getString(R.string.build_page_day_ready);
        if (line.equals("Failed")) return c.getString(R.string.build_log_state_failed);
        if (line.equals("Not started yet")) return c.getString(R.string.build_log_not_started);
        if (line.equals("Crashed")) return c.getString(R.string.build_log_crashed);
        return line;
    }

    /** "{how}, {when}[, {took}]"; a bare Failed (or Ended with an error) takes the when as its fact instead */
    private static String ended(Context c, String how, String when, String took) {
        String main = how.equals("Failed") || how.equals("Ended with an error") ? c.getString(R.string.settings_mods_failed, when) : joined(c, howText(c, how), when);
        return took == null ? main : joined(c, main, tookText(c, took));
    }

    private static String joined(Context c, String first, String second) { return c.getString(R.string.build_page_history_accessibility, first, second); }

    /** The "today at 14:32" / "on 12 Nov at 09:10" part of a running line, as in {@link #localize} */
    private static String whenText(Context c, String when) {
        Matcher m = Pattern.compile("^(today|yesterday) at (\\d{2}:\\d{2})$").matcher(when);
        if (m.matches()) return c.getString("today".equals(m.group(1)) ? R.string.online_last_today : R.string.online_last_yesterday) + " " + m.group(2);
        m = Pattern.compile("^on (\\d{1,2} [A-Z][a-z]{2}(?: \\d{4})?) at (\\d{2}:\\d{2})$").matcher(when);
        return m.matches() ? dateText(c, m.group(1)) + " " + m.group(2) : when;
    }

    /** How it ended, in the player's words; the build failures reuse BuildSteps' short words for the same causes */
    private static String howText(Context c, String how) {
        Matcher m = LOG_WHILE.matcher(how);
        if (m.matches()) {
            String step = stepText(c, m.group(2));
            switch (m.group(1)) {
                case "Failed": return c.getString(R.string.settings_mods_failed, step);
                case "Paused": return c.getString(R.string.settings_fact_pair, c.getString(R.string.build_steps_paused_word), step);
                case "Stopped responding": return c.getString(R.string.settings_fact_pair, c.getString(R.string.build_steps_short_stalled), step);
                case "Ran out of space": return c.getString(R.string.settings_fact_pair, c.getString(R.string.build_steps_short_space), step);
                default: return how;
            }
        }
        switch (how) {
            case "Stopped": case "Stopped when the app closed": return c.getString(R.string.build_page_day_stopped);
            case "Ended": return c.getString(R.string.home_done);
            case "Closed": return c.getString(R.string.settings_close);
            case "Finished": return c.getString(R.string.build_page_day_ready);
            case "Paused": return c.getString(R.string.build_steps_paused_word);
            case "Stopped responding": return c.getString(R.string.build_steps_short_stalled);
            case "Ran out of space": return c.getString(R.string.build_steps_short_space);
            case "Stopped at an untested game version": return c.getString(R.string.build_steps_short_version);
            case "Stopped because it needs the DLC": return c.getString(R.string.build_steps_short_addon);
            case "Failed because a game file is missing": return c.getString(R.string.build_steps_short_file);
            case "Failed because a game file cannot be read": return c.getString(R.string.build_steps_short_damaged);
            case "Failed because the game files cannot be used": return c.getString(R.string.build_steps_short_invalid);
            case "Crashed": return c.getString(R.string.build_log_crashed);
            case "Failed": return c.getString(R.string.build_log_state_failed);
            case "Not started yet": return c.getString(R.string.build_log_not_started);
            default: return how;
        }
    }

    /** A build step as a sentence names it (LogChoice's step words), reusing the build steps' own words */
    private static String stepText(Context c, String step) {
        switch (step) {
            case "checking the game files": return c.getString(R.string.home_checking);
            case "converting the game's code": return c.getString(R.string.build_step_2);
            case "finding the shaders": return c.getString(R.string.build_step_3);
            case "making shaders for this phone": return c.getString(R.string.build_step_4);
            case "finishing up": return c.getString(R.string.build_step_5);
            case "importing the game files": return c.getString(R.string.build_step_1);
            case "installing the dual-screen companion": return c.getString(R.string.library_step_installing_companion);
            case "building the game": return c.getString(R.string.build_page_building);
            case "finishing graphics setup": return c.getString(R.string.build_log_finishing_graphics);
            default: return step;
        }
    }

    /** How long it took: minutes in the player's word, s/h units as they are */
    private static String tookText(Context c, String took) {
        Matcher m = LOG_MINUTES.matcher(took);
        if (m.matches()) return c.getString(R.string.build_steps_minutes, Integer.parseInt(m.group(1)));
        m = Pattern.compile("^(\\d+) s$").matcher(took);
        if (m.matches()) return c.getString(R.string.build_log_took_seconds, Integer.parseInt(m.group(1)));
        m = Pattern.compile("^(\\d+) h(?: (\\d+) min)?$").matcher(took);
        if (m.matches()) return m.group(2) == null ? c.getString(R.string.build_log_took_hours, Integer.parseInt(m.group(1)))
                : c.getString(R.string.build_log_took_hours_minutes, Integer.parseInt(m.group(1)), Integer.parseInt(m.group(2)));
        return took;
    }

    /** "12 Nov" / "12 Nov 2026" with the month in the player's language (LogChoice writes English abbreviations) */
    private static String dateText(Context c, String date) {
        Matcher m = Pattern.compile("^(\\d{1,2}) ([A-Z][a-z]{2})(?: (\\d{4}))?$").matcher(date);
        if (!m.matches()) return date;
        String[] en = {"Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"};
        String[] months = c.getString(R.string.build_log_months).split("\\|");
        int i = java.util.Arrays.asList(en).indexOf(m.group(2));
        if (i < 0 || months.length != 12) return date;
        return m.group(3) == null ? c.getString(R.string.build_log_date, Integer.parseInt(m.group(1)), months[i])
                : c.getString(R.string.build_log_date_year, Integer.parseInt(m.group(1)), months[i], Integer.parseInt(m.group(3)));
    }

    /** A build of this game runs in this process now (BuildPipeline) */
    private static boolean buildsNow(String titleId) {
        Map<String, Object> s = dev.peanuts.build.BuildPipeline.snapshot();
        return s != null && Boolean.TRUE.equals(s.get("running")) && titleId.equalsIgnoreCase(String.valueOf(s.get("title_id")));
    }

    /** The digest the "Game stopped" notice wrote beside a run's log (ExitWatch.digestOf), or null when there is none. Reads the folder: on the worker */
    private static File digestOf(File log) {
        File digest = new File(log.getParentFile(), log.getName().replaceFirst("\\.log$", "") + ".digest.txt");
        return digest.isFile() ? digest : null;
    }

    /** A run's log through MainActivity's own Share log, with its digest (digestOf) when there is one */
    static void shareRun(Activity a, File log, File digest) {
        try {
            Method m = a.getClass().getDeclaredMethod("shareLog", File.class, File.class);
            m.setAccessible(true);
            m.invoke(a, log, digest);
        } catch (ReflectiveOperationException | RuntimeException e) {
            Log.w(TAG, "share log: " + e);
            Toasts.makeText(a, a.getString(R.string.build_log_share_failed), Toast.LENGTH_LONG).show();
        }
    }

    // ---- The Prepare card (Ondevice, one hook line) ----

    /**
     * Share log under upstream's Prepare card, shown while its job has failed or is paused. job gives {title ID, name, state} of the card's job, or null
     * without one; the button reads it again every second while it is attached (the card itself is upstream's and draws on its own tick)
     */
    public static void card(Activity a, LinearLayout card, Supplier<String[]> job) {
        Button b = PUi.button(a, a.getString(R.string.library_share_log), PUi.Kind.QUIET, v -> {
            String[] j = job.get();
            if (j != null) shareLog(a, j[0], j[1], null, null);
        });
        b.setVisibility(View.GONE);
        PUi.add(card, b, 8, PUi.wrap());   // as on Home's build card: a quiet action under the card's own buttons
        Runnable[] tick = new Runnable[1];
        tick[0] = () -> {
            if (!b.isAttachedToWindow()) return;
            String[] j = job.get();
            b.setVisibility(j != null && ("failed".equals(j[2]) || "paused".equals(j[2])) ? View.VISIBLE : View.GONE);
            b.postDelayed(tick[0], 1000);
        };
        b.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override public void onViewAttachedToWindow(View v) { v.removeCallbacks(tick[0]); tick[0].run(); }
            @Override public void onViewDetachedFromWindow(View v) { v.removeCallbacks(tick[0]); }
        });
    }

    /** The control interface's share_build_log: the bundle into &lt;app files&gt;/ctl/build-logs (adb pulls it), no screen. Throws with a sentence */
    public static BuildLogShare.Made forCtl(Context c, String titleId) throws IOException {
        File ext = c.getExternalFilesDir(null);
        if (ext == null) throw new IOException("The app's folder on shared storage is not there.");
        return BuildLogShare.make(c, titleId, null, new File(new File(ext, "ctl"), "build-logs"));
    }
}
