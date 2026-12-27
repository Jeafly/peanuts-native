package dev.peanuts.ui;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.widget.Button;
import android.widget.LinearLayout;

import dev.peanuts.PeanutsPrefs;
import dev.peanuts.app.R;
import dev.peanuts.build.PnkFeedClient;
import dev.peanuts.build.PnkStore;

/**
 * The questions about a build kit or a companion, all of one shape: an icon and a title, the game and version it is about, a sentence, a card for what matters
 * most, a switch where the player vouches for a file, and up to three buttons with the safe choice in yellow.
 */
final class KitAsk {
    private final Activity a;
    private final Sheet sheet;
    private final Sheet.Body box;
    private PUi.Setting trust;
    private Runnable gone;

    KitAsk(Activity a, String icon, String title, CharSequence sub) {
        this.a = a;
        box = new Sheet.Body(a);
        if (sub != null) box.group(PUi.small(a, sub));
        sheet = new Sheet(a).icon(icon).setTitle(title).setView(box);
    }

    KitAsk say(CharSequence s) { box.add(PUi.body(a, s), 8); return this; }
    KitAsk note(CharSequence s) { box.add(PUi.small(a, s), 12); return this; }

    /** good: a head in green, else a warning's in yellow on the warning tint */
    KitAsk card(boolean good, String head, CharSequence text) {
        LinearLayout c = PUi.inner(a, good ? R.color.pn_tint : R.color.pn_warn_tint);
        c.addView(PUi.text(a, head, 13, good ? R.color.pn_leaf : R.color.pn_accent, 700));
        PUi.add(c, PUi.body(a, text), 2);
        box.add(c, 12);
        return this;
    }

    /** What the versions after `from` changed, newest first, each kind under its heading */
    KitAsk changes(PnkFeedClient.FeedEntry e, String from) {
        java.util.List<dev.peanuts.build.KitNotes.Note> notes = new java.util.ArrayList<>();
        for (PnkFeedClient.KitVersion v : e.versions)
            if (v.usable && (from == null || PnkStore.compareVersions(v.version, from) > 0)) notes.addAll(v.notes);
        if (!notes.isEmpty()) box.add(KitsUi.version(a, null, null, notes, false), 12);
        return this;
    }

    /** The player vouches for the file: the yes stays off until this is on */
    KitAsk trust() {
        trust = new PUi.Setting(a, "", a.getString(R.string.kit_ask_trust), null).value(a.getString(R.string.kit_ask_trust_note)).toggle(a, false, (b, on) -> Feel.toggled(b, on));
        trust.view.setOnClickListener(v -> trust.toggle.toggle());
        Icons.tile((android.widget.TextView) trust.view.getChildAt(0), "info");
        box.row(trust.view);
        return this;
    }

    /** Runs when the dialog goes without its yes or its middle button: by the no, by Back or a tap beside it */
    KitAsk gone(Runnable r) { gone = r; return this; }

    /** Each button's word and what it does (null: only closes). Back and a tap beside the dialog do nothing but close it */
    AlertDialog show(String yes, Runnable r, String mid, Runnable m, String no, Runnable n) {
        boolean[] answered = {false};
        sheet.setPositiveButton(yes, (d, w) -> { answered[0] = true; if (r != null) r.run(); });
        if (mid != null) sheet.setNeutralButton(mid, (d, w) -> { answered[0] = true; if (m != null) m.run(); });
        if (no != null) sheet.setNegativeButton(no, n == null ? null : (d, w) -> n.run());
        sheet.setOnDismissListener(d -> { if (!answered[0] && gone != null) gone.run(); });
        AlertDialog d = sheet.show();
        if (trust != null) {
            Button b = d.getButton(AlertDialog.BUTTON_POSITIVE);
            enable(b, false);
            trust.toggle.setOnCheckedChangeListener((x, on) -> { Feel.toggled(x, on); enable(b, on); });
        }
        return d;
    }

    private static void enable(Button b, boolean on) { b.setEnabled(on); b.setAlpha(on ? 1f : 0.42f); }

    static String UNSIGNED(android.content.Context c) { return c.getString(R.string.kit_unsigned_warning); }

    /** The player-facing reading of a build kit's canonical stage */
    static String stageWords(android.content.Context c, dev.peanuts.build.KitStage stage) {
        if (stage == null) return "";
        switch (stage) {
            case VERIFIED: return c.getString(R.string.kit_ask_stage_verified_words);
            case SUPPORTED: return c.getString(R.string.kit_ask_stage_supported_words);
            case EXPERIMENTAL: return c.getString(R.string.kit_ask_stage_experimental_words);
            case UNTESTED: return c.getString(R.string.kit_ask_stage_untested_words);
            case BROKEN: return c.getString(R.string.kit_ask_stage_broken_words);
            default: return "";
        }
    }

    static String stageWord(android.content.Context c, dev.peanuts.build.KitStage stage) {
        if (stage == null) return "";
        switch (stage) {
            case VERIFIED: return c.getString(R.string.kit_ask_stage_verified_word);
            case SUPPORTED: return c.getString(R.string.kit_ask_stage_supported_word);
            case EXPERIMENTAL: return c.getString(R.string.kit_ask_stage_experimental_word);
            case UNTESTED: return c.getString(R.string.kit_ask_stage_untested_word);
            case BROKEN: return c.getString(R.string.kit_ask_stage_broken_word);
            default: return "";
        }
    }

    /** A kit that was hardly tried says so before it is put in place; go runs at once for any other */
    static void get(Activity a, KitShelf.Item i, dev.peanuts.build.KitRun.Says says, String version, Runnable go) {
        if (i.companion || says == null || !says.asks()) { go.run(); return; }
        dev.peanuts.build.KitStage stage = says.stage;
        boolean broken = stage == dev.peanuts.build.KitStage.BROKEN;
        new KitAsk(a, "kit", broken ? says.here() ? a.getString(R.string.kit_ask_broken_here) : a.getString(R.string.kit_ask_broken) : stage == dev.peanuts.build.KitStage.UNTESTED ? a.getString(R.string.kit_ask_untested) : a.getString(R.string.kit_ask_experimental), a.getString(R.string.kit_getting_line, i.name, a.getString(R.string.kit_ask_build_kit_label) + version))
                .say(broken && says.here() ? a.getString(R.string.kit_ask_tried_here, says.run.where()) + (says.instead == null ? "" : a.getString(R.string.kit_ask_runs_with, dev.peanuts.build.KitRun.driverWord(says.instead.driver))) : stageWords(a, stage))
                .card(false, a.getString(R.string.kit_ask_what_can_happen), a.getString(R.string.kit_ask_may_happen))
                .show(a.getString(R.string.kit_ask_not_now), null, null, null, a.getString(R.string.kit_ask_get_anyway), go);
    }

    // ---- A file's kit or companion, and the project's own is there now ----

    static void signed(Activity a, KitShelf.Item i, Runnable again) {
        Context c = a.getApplicationContext();
        if (i.companion) {
            new KitAsk(a, "companion", a.getString(R.string.kit_ask_companion_here), a.getString(R.string.kit_getting_line, i.name, a.getString(R.string.kit_ask_companion_label) + i.next))
                    .say(a.getString(R.string.kit_ask_companion_from_file))
                    .card(true, a.getString(R.string.kit_ask_if_switch), a.getString(R.string.kit_ask_companion_updates))
                    .show(a.getString(R.string.kit_ask_switch), () -> KitRow.start(a, i, null), null, null, a.getString(R.string.kit_ask_keep_my_file), () -> { PeanutsPrefs.companionKept(c, i.titleId, i.next); if (again != null) again.run(); });
            return;
        }
        boolean higher = i.have != null && PnkStore.compareVersions(i.have, i.next) > 0;
        new KitAsk(a, "kit", a.getString(R.string.kit_ask_signed_here), a.getString(R.string.kit_getting_line, i.name, a.getString(R.string.kit_ask_build_kit_label) + i.next))
                .say(higher ? a.getString(R.string.kit_ask_version_higher, i.have, i.next)
                        : a.getString(R.string.kit_ask_signed_from_file))
                .card(true, a.getString(R.string.kit_ask_if_switch), a.getString(R.string.kit_ask_updates_come))
                .card(false, a.getString(R.string.kit_ask_if_keep), a.getString(R.string.kit_ask_newer_signed))
                .show(a.getString(R.string.kit_ask_switch), () -> { KitRow.start(a, i, e -> { if (e == null) switched(a, i); }); fetching(a, a.getString(R.string.kit_ask_switching), a.getString(R.string.kit_getting_line, i.name, a.getString(R.string.kit_ask_build_kit_label) + i.next), i.key()); }, null, null, a.getString(R.string.kit_ask_keep_my_file), () -> keep(a, i, again));
    }

    /** The steps of a signed kit on its way in, as KitWork says them; they close with it, and what comes after says how it ended */
    static void fetching(Activity a, String title, String sub, String key) {
        if (KitWork.of(key) == null) return;
        Steps s = new Steps(a, "kit", title, sub, a.getString(R.string.kit_ask_stays_in_use), () -> { KitWork.Step w = KitWork.of(key); if (w != null) w.stop = true; }, a.getString(R.string.kit_ask_downloading), a.getString(R.string.kit_ask_checking_signature));
        Runnable[] on = new Runnable[1];
        on[0] = () -> {
            KitWork.Step w = KitWork.of(key);
            if (w == null || !w.runs() || s.closed()) { KitWork.unlisten(on[0]); s.close(); } else if (w.checking) s.to(1);
        };
        KitWork.listen(on[0]);
        on[0].run();
    }

    private static void keep(Activity a, KitShelf.Item i, Runnable again) {
        Context c = a.getApplicationContext();
        new Thread(() -> {
            PnkFeedClient.hold(c, i.titleId, i.next);
            a.runOnUiThread(() -> { KitsUi.kitChanged(); if (again != null) again.run(); });
        }, "kit-keep").start();
    }

    /** After the switch: the build is asked for only when the signed kit is another than the file */
    private static void switched(Activity a, KitShelf.Item i) {
        if (a.isFinishing() || a.isDestroyed()) return;
        LibraryScanner.Title t = KitShelf.titleOf(a, i.titleId);
        boolean built = t != null && t.status == LibraryScanner.Status.READY && t.packDir != null, changed = built && PnkStore.changedSince(a, i.titleId, t.packDir);
        KitAsk q = new KitAsk(a, "check", built && !changed ? a.getString(R.string.kit_ask_signed_now) : a.getString(R.string.kit_ask_use_signed_now), a.getString(R.string.kit_getting_line, i.name, a.getString(R.string.kit_ask_build_kit_label) + i.next));
        if (!changed) q.say(built ? a.getString(R.string.kit_ask_same_as_file) : a.getString(R.string.kit_ask_next_build_uses)).show(a.getString(R.string.common_ok), null, null, null, null, null);
        else q.say(a.getString(R.string.kit_ask_different_build)).show(a.getString(R.string.kit_ask_build_game), () -> build(a, i.titleId), null, null, a.getString(R.string.kit_ask_later), null);
    }

    /** The game's own page, at its Build area */
    static void build(Activity a, String titleId) {
        if (a instanceof KitsPage) ((KitsPage) a).build(titleId); else dev.peanuts.app.GamePagePort.openBuild(a, titleId);
    }

    // ---- Remove ----

    static void remove(Activity a, KitShelf.Item i, Runnable again) {
        Context c = a.getApplicationContext();
        KitAsk q = new KitAsk(a, "trash", i.companion ? a.getString(R.string.kit_ask_remove_companion) : a.getString(R.string.kit_ask_remove_kit), a.getString(R.string.kit_getting_line, i.name, a.getString(i.companion ? R.string.kit_ask_companion_label : R.string.kit_ask_build_kit_label) + KitShelf.number(i.have)));
        if (i.companion) q.say(a.getString(R.string.kit_ask_deleted_stays)).note(a.getString(R.string.kit_ask_catalog_reinstall));
        else {
            boolean own = Upstream.profiles().containsKey(i.titleId) && ("\n" + dev.peanuts.app.BuildConfig.NX_PROFILES).contains("\n" + i.titleId + "\t");
            q.say(a.getString(R.string.kit_ask_built_keeps_working) + (own ? a.getString(R.string.kit_ask_next_own) : a.getString(R.string.kit_ask_next_need_kit)))
                    .note(i.file() ? a.getString(R.string.kit_ask_file_gone) : a.getString(R.string.kit_ask_download_again));
        }
        q.show(a.getString(R.string.kit_ask_remove), () -> new Thread(() -> {
            String failed = null;
            try {
                if (i.companion) CompanionPort.remove(i.root, i.pack, c);
                else if (!KitWork.remove(c, i.titleId)) failed = a.getString(R.string.kit_ask_could_not_remove);
            } catch (java.io.IOException | RuntimeException e) { failed = KitWork.words(e); }
            String why = failed;
            a.runOnUiThread(() -> {
                if (a.isFinishing() || a.isDestroyed()) return;
                if (why != null) { Feel.refused(a); new Sheet(a).setTitle(a.getString(R.string.kit_ask_not_removed)).setMessage(why).setPositiveButton(a.getString(R.string.common_ok), null).show(); }
                if (!i.companion) KitsUi.kitChanged();
                if (again != null) again.run();
            });
        }, "kit-remove").start(), null, null, a.getString(R.string.common_cancel), null);
    }
}
