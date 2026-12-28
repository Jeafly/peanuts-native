package dev.peanuts.ui;

import android.app.Activity;
import android.content.Context;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.widget.ImageView;

import dev.peanuts.app.R;
import dev.peanuts.update.Offer;
import dev.peanuts.update.Problem;
import dev.peanuts.update.Updates;

/** A newer version of the app on Home (a button in its bar, its word says where the download is) and in Settings (App › Updates › App update) */
final class UpdateHint {
    private UpdateHint() {}

    /** Runs now and at every change of the update while v is in a window */
    static void follow(View v, Runnable r) {
        r.run();
        v.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override public void onViewAttachedToWindow(View x) { Updates.listen(r); r.run(); }
            @Override public void onViewDetachedFromWindow(View x) { Updates.unlisten(r); }
        });
    }

    /** Home's button in its bar (HomeBar): the download's icon with its word beside it (not on a phone upright); hidden while there is nothing newer or the player skipped it */
    static View button(Activity a) {
        HomeBar.Item b = HomeBar.item(a, R.drawable.ic_build, a.getString(R.string.game_sheet_update), a.getString(R.string.game_sheet_update), null, Haptics.on(Haptics.Word.CLICK, v -> UpdatePage.open(a)));
        Drawable d = Icons.get(a, "download", Icons.Ink.NORMAL);
        if (d != null) ((ImageView) b.getChildAt(0)).setImageDrawable(d);
        android.content.res.Configuration cf = a.getResources().getConfiguration();   // the page is built anew when the screen turns
        b.word.setVisibility(HomeViews.dock(cf.screenWidthDp, cf.screenHeightDp, cf.smallestScreenWidthDp) ? View.GONE : View.VISIBLE);   // a phone upright: the icon alone, Home's name keeps its room
        b.word.setText(a.getString(R.string.game_sheet_update));
        follow(b, () -> {
            b.setVisibility(Updates.hint(a) ? View.VISIBLE : View.GONE);
            Offer o = Updates.offer();
            if (o != null) {
                b.word.setText(word(a));
                b.setContentDescription("Update " + UpdatePage.offered(o.version) + ". " + line());
            }
        });
        return b;
    }

    private static String word(Context c) {
        switch (Updates.phase()) {
            case RUNNING: return Updates.done() * 100 / Math.max(1, Updates.total()) + "%";
            case PAUSED: return c.getString(R.string.build_steps_paused_word);
            case READY: case INSTALLING: return c.getString(R.string.kit_file_install);
            default: return c.getString(R.string.game_sheet_update);
        }
    }

    /** Where the update is, as a row's value */
    static String line(Context c) {
        Offer o = Updates.offer();
        if (o == null) return "";
        String v = "Version " + UpdatePage.offered(o.version) + (o.beta ? " (beta)" : ""), part = Math.round(Updates.done() / 1048576.0) + " of " + Problem.mb(Updates.total());
        switch (Updates.phase()) {
            case RUNNING: return v + ", downloading, " + part;
            case PAUSED: return v + ", paused at " + part;
            case READY: return v + " is downloaded and ready to install";
            case INSTALLING: return v + " is being installed";
            case FAILED: return v + ". " + ProblemText.title(c, Updates.problem().why);
            default: return v + " is available, " + Problem.mb(o.apk.size);
        }
    }
}
