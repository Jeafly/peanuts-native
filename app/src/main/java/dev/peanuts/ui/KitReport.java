package dev.peanuts.ui;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.widget.Toast;

import dev.peanuts.app.BuildConfig;
import dev.peanuts.app.GpuHere;
import dev.peanuts.app.R;
import dev.peanuts.build.KitRun;
import dev.peanuts.build.KitTestReport;
import dev.peanuts.build.PnkStore;
import dev.peanuts.launch.PlayLedger;
import dev.peanuts.launch.PlayTime;

/** "Report how it runs…" in a game's Help: one question, and the app writes the test report for the game's build kit. The player sends it; the app sends nothing itself */
public final class KitReport {
    private KitReport() {}

    /** peanuts-kits' form for it; the report's text goes into its field "report" */
    private static final String FORM = "https://github.com/davdxpx/peanuts-kits/issues/new?template=8_test_report.yml";

    public static void open(Activity a, String titleId, String name) {
        String[] words = new String[KitTestReport.ANSWERS.length];
        for (int i = 0; i < words.length; i++) words[i] = answerWord(a, KitTestReport.ANSWERS[i][1], KitTestReport.ANSWERS[i][0]);   // the display word; the status code sent stays ANSWERS[k][1]
        new Sheet(a).setTitle(a.getString(R.string.site_send_how_runs)).setItems(words, (d, k) -> {
            Context c = a.getApplicationContext();
            new Thread(() -> {
                String text = text(c, titleId, name, KitTestReport.ANSWERS[k][1]);
                a.runOnUiThread(() -> { if (!a.isFinishing() && !a.isDestroyed()) show(a, name, text); });
            }, "kit-report").start();
        }).setNegativeButton(a.getString(R.string.common_cancel), null).show();
    }

    /** An answer's display word by its status code (KitTestReport.ANSWERS' English stays canonical; the code itself is never localized) */
    private static String answerWord(Context c, String status, String fallback) {
        switch (status) {
            case "playable": return c.getString(R.string.kit_report_answer_playable);
            case "ingame": return c.getString(R.string.kit_report_answer_ingame);
            case "menus": return c.getString(R.string.kit_report_answer_menus);
            case "broken": return c.getString(R.string.kit_report_answer_broken);
            default: return fallback;
        }
    }

    private static String text(Context c, String titleId, String name, String status) {
        LibraryScanner.Title t = KitShelf.titleOf(c, titleId);
        KitRun.Phone me = KitPhone.of(c, titleId);
        PlayLedger.Entry played = PlayTime.of(c, titleId);
        return KitTestReport.block(name, titleId, GpuHere.device(), me.gpu, KitTestReport.driver(me.driver, GpuHere.label(c, titleId)), KitShelf.gameVersion(t),
                KitTestReport.kitVersion(PnkStore.builtWith(t == null ? null : t.packDir)), BuildConfig.VERSION_NAME, status, played == null ? 0 : played.lastRun,
                new java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.ROOT).format(new java.util.Date(played == null || played.last <= 0 ? System.currentTimeMillis() : played.last)));
    }

    private static void show(Activity a, String name, String text) {
        new Sheet(a).icon("share").setTitle(a.getString(R.string.kit_report_your_test_report)).setMessage(a.getString(R.string.kit_report_message)
                        + (text.contains("status = \"playable\"") ? "" : a.getString(R.string.kit_report_notes)) + "\n\n" + text)
                .setPositiveButton(a.getString(R.string.kit_report_open_form), (d, w) -> {
                    copy(a, text);
                    Uri u = Uri.parse(FORM).buildUpon().appendQueryParameter("title", "Test report: " + name).appendQueryParameter("report", text).build();
                    try { a.startActivity(new Intent(Intent.ACTION_VIEW, u)); }
                    catch (android.content.ActivityNotFoundException e) { Toasts.makeText(a, R.string.kit_report_no_browser, Toast.LENGTH_LONG).show(); }
                })
                .setNeutralButton(a.getString(R.string.kit_report_copy), (d, w) -> { copy(a, text); Toasts.makeText(a, R.string.kit_report_copied, Toast.LENGTH_SHORT).show(); })
                .setNegativeButton(a.getString(R.string.settings_close), null).show();
    }

    private static void copy(Context c, String text) { c.getSystemService(ClipboardManager.class).setPrimaryClip(ClipData.newPlainText("Test report", text)); }
}
