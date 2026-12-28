package dev.peanuts.mods;

import android.content.Context;

import java.util.Locale;

import dev.peanuts.app.R;

/**
 * Localized display text for the canonical English words of CheatFile, CheatStatus and MncfWords. Those classes stay
 * plain Java for their JVM tests; this boundary rebuilds the same sentences from the cheat's public fields and the
 * reason token, through string resources. Button names in a hold (ZL, Plus, Up + RS) stay as the controller names them.
 */
public final class CheatTextUi {
    private CheatTextUi() {}

    /** The kind chip's word (CheatFile.Kind.label) */
    public static String kind(Context c, CheatFile.Cheat cheat) {
        switch (cheat.kind) {
            case CODE: return c.getString(R.string.local_code_short);
            case DATA: return c.getString(R.string.cheats_kind_data);
            case VALUE: return c.getString(R.string.cheats_kind_value);
            default: return c.getString(R.string.cheats_kind_not_supported);
        }
    }

    /** The hold chip's words (CheatFile.Cheat.holdLabel); null without a key-press condition */
    public static String hold(Context c, CheatFile.Cheat cheat) {
        return cheat.hold.isEmpty() ? null : c.getString(R.string.cheats_hold, String.join(" / ", cheat.hold));
    }

    /** The status chip's word (CheatStatus.chip) */
    public static String chip(Context c, CheatStatus.Look look, CheatFile.Cheat cheat) {
        switch (look) {
            case NOT_POSSIBLE: return c.getString(R.string.cheats_not_possible_here);
            case NEXT_START: return c.getString(R.string.settings_mods_chip_next_start);
            case HOLD: return hold(c, cheat);
            case RUNNING: return c.getString(R.string.mods_running);
            default: return kind(c, cheat);
        }
    }

    /** What a cheat changes (CheatFile.describe) */
    public static String describe(Context c, CheatFile.Cheat cheat) { return describe(c, cheat, cheat.value()); }

    /** The same, a Value cheat writing value (the number set in the in-game Mods tab) */
    public static String describe(Context c, CheatFile.Cheat cheat, long value) {
        if (cheat.reason != null) return c.getString(R.string.cheats_describe_reason_off, reason(c, cheat.reason));
        String hold = cheat.hold.isEmpty() ? null : holdButtons(c, cheat);
        switch (cheat.kind) {
            case UNSUPPORTED:
                return c.getString(R.string.cheats_describe_unsupported, cheat.why);
            case CODE:
                return hold != null
                        ? c.getString(R.string.cheats_describe_code_hold, hold, places(c, cheat.codePlaces))
                        : c.getString(R.string.cheats_describe_code, places(c, cheat.codePlaces));
            case VALUE:
                if (hold != null) return c.getString(cheat.pointers ? R.string.cheats_describe_value_hold_pointer : R.string.cheats_describe_value_hold, hold, value);
                return c.getString(cheat.pointers ? R.string.cheats_describe_value_pointer : R.string.cheats_describe_value, value);
            default:
                if (hold != null) return c.getString(cheat.pointers ? R.string.cheats_describe_data_hold_pointer : R.string.cheats_describe_data_hold, hold);
                return c.getString(cheat.pointers ? R.string.cheats_describe_data_pointer : R.string.cheats_describe_data);
        }
    }

    private static String places(Context c, int n) {
        return n == 1 ? c.getString(R.string.cheats_describe_place_one) : c.getString(R.string.cheats_describe_place_many, n);
    }

    private static String holdButtons(Context c, CheatFile.Cheat cheat) {
        String out = cheat.hold.get(0);
        for (int i = 1; i < cheat.hold.size(); i++) out = c.getString(R.string.cheats_or_pair, out, cheat.hold.get(i));
        return out;
    }

    /** Why a cheat does not run on this build (MncfWords.reason), from the reason token */
    public static String reason(Context c, String reason) {
        String r = reason == null ? "" : reason;
        int colon = r.indexOf(':');
        String token = colon >= 0 ? r.substring(0, colon) : r;
        String detail = colon >= 0 ? r.substring(colon + 1) : "";
        switch (token) {
            case MncfWords.OWN_ONLY:
                return detail.isEmpty()
                        ? c.getString(R.string.cheats_reason_own_only)
                        : c.getString(R.string.cheats_reason_own_only_detail, detail);
            case "pattern-not-found": return c.getString(R.string.cheats_reason_pattern_not_found);
            case "pattern-ambiguous": return c.getString(R.string.cheats_reason_pattern_ambiguous);
            case "expect-mismatch": return c.getString(R.string.cheats_reason_expect_mismatch);
            case "build-unknown": return c.getString(R.string.cheats_reason_build_unknown);
            case "outside": return c.getString(R.string.cheats_reason_outside);
            case "module-unknown": return c.getString(R.string.cheats_reason_module_unknown);
            case "region-unknown": return c.getString(R.string.cheats_reason_region_unknown);
            case "invalid": return c.getString(R.string.cheats_reason_invalid);
            case "runtime": return runtime(c, detail);
            default: return c.getString(R.string.cheats_reason_cannot_run);
        }
    }

    private static String runtime(Context c, String why) {
        switch (why.toLowerCase(Locale.ROOT)) {
            case "rewritten": return c.getString(R.string.cheats_reason_runtime_rewritten);
            case "module": return c.getString(R.string.cheats_reason_runtime_module);
            case "region": return c.getString(R.string.cheats_reason_runtime_region);
            case "address": return c.getString(R.string.cheats_reason_runtime_address);
            case "too-long": return c.getString(R.string.cheats_reason_runtime_too_long);
            default: return c.getString(R.string.cheats_reason_cannot_run);
        }
    }

    /** A refusal in the player's words (CheatStatus.why) */
    public static String why(Context c, String reason, CheatFile.Cheat cheat) {
        if (cheat.reason != null) return reason(c, cheat.reason);
        String r = reason == null ? "" : reason;
        int colon = r.indexOf(':');
        String token = colon >= 0 ? r.substring(0, colon) : r;
        switch (token) {
            case "rewritten": return c.getString(R.string.cheats_reason_runtime_rewritten);
            case "nolist": return c.getString(R.string.cheats_why_nolist);
            case "region": return c.getString(R.string.cheats_why_region);
            case "unsupported":
                return cheat.why != null
                        ? c.getString(R.string.cheats_why_unsupported_detail, cheat.why)
                        : c.getString(R.string.cheats_why_unsupported);
            default: return c.getString(R.string.cheats_why_stopped);
        }
    }

    /** What a row says while it has the focus (CheatStatus.line) */
    public static String line(Context c, CheatFile.Cheat cheat, boolean bad, boolean inHost, String reason) {
        return line(c, cheat, bad, inHost, reason, cheat.value());
    }

    /** The same, a Value cheat writing number (the one set in the tab) */
    public static String line(Context c, CheatFile.Cheat cheat, boolean bad, boolean inHost, String reason, long number) {
        if (bad) return why(c, reason, cheat);
        String d = describe(c, cheat, number);
        if (!inHost) return c.getString(R.string.cheats_line_next_start, d);
        String r = reason == null ? "" : reason;
        if (r.startsWith("wait:")) return c.getString(R.string.cheats_line_wait, d);
        if (r.startsWith("access:")) return c.getString(R.string.cheats_line_access, d);
        return d;
    }
}
