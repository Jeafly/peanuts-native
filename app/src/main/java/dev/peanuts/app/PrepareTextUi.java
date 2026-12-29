package dev.peanuts.app;

import android.content.Context;

import java.util.Locale;

/**
 * Displays PrepareText's canonical player-facing text from string resources. PrepareText itself stays
 * pure Java for its JVM test; this bridge reads the current locale for the cards and pages that
 * already have a Context or Activity.
 */
public final class PrepareTextUi {
    private PrepareTextUi() {}

    private static String s(Context c, int id, Object... args) {
        return c.getString(id, args);
    }

    private static String n(Context c, long v) {
        return String.format(Locale.getDefault(), "%,d", v);
    }

    private static String count(Context c, long done, long total) {
        return String.format(Locale.getDefault(), "%,d of %,d", done, total);
    }

    private static String forGame(String name, String version) {
        return name + (version == null || version.isEmpty() ? "" : ", " + version);
    }

    static String withNote(Context c, String step, String note, String count) {
        String s = step;
        if (note != null && !note.isEmpty()) s = s(c, R.string.prepare_text_step_colon, s, note);
        if (count != null && !count.isEmpty()) s = s(c, R.string.prepare_text_step_comma, s, count);
        return s;
    }

    static String quietText(Context c, long seconds) {
        if (seconds < 60) return "";
        long m = seconds / 60;
        return m < 60 ? s(c, R.string.prepare_text_quiet_minutes, m)
                : s(c, R.string.prepare_text_quiet_hours, m / 60, m % 60);
    }

    static String keepText(Context c, long done, long total) {
        return s(c, R.string.prepare_text_keep) + (total > 0
                ? String.format(Locale.getDefault(), s(c, R.string.prepare_text_keep_count), Math.min(done, total), total) : "");
    }

    static String countText(Context c, boolean files, long done, long total, String part) {
        String f = total > 0 ? String.format(Locale.getDefault(),
                c.getString(files ? (total == 1 ? R.string.prepare_text_count_files_one : R.string.prepare_text_count_files_many)
                        : R.string.prepare_text_count), done, total) : "";
        String p = part != null && part.matches("\\d+%") ? s(c, R.string.prepare_text_large_file_part, part.replace("%", " %")) : "";
        return f.isEmpty() ? p : p.isEmpty() ? f : s(c, R.string.prepare_text_join_comma, f, p);
    }

    static String needsPreparing(Context c, boolean packThere, boolean unfinished, boolean jobStopped) {
        if (jobStopped) return s(c, R.string.prepare_text_needs_continue);
        if (unfinished) return s(c, R.string.prepare_text_needs_unfinished);
        if (packThere) return s(c, R.string.prepare_text_needs_unreadable);
        return s(c, R.string.prepare_text_needs_not_built);
    }

    static String missingShadersText(Context c, long n, long of, String supported) {
        return String.format(Locale.US, s(c, R.string.prepare_text_missing_shaders_text), n, of, supported);
    }

    static String toolStopped(Context c, String step, int code, String lastRed, String log) {
        PrepareText.Failure f = PrepareText.toolStopped(step, code, lastRed, log);
        return message(c, step, f);
    }

    static String blocksEmpty(Context c, String step, String file, int n, String detail) {
        return message(c, step, PrepareText.blocksEmpty(step, file, n, detail));
    }

    static String crashed(Context c, String step, String exception) {
        return message(c, step, PrepareText.crashed(step, exception));
    }

    static String killed(Context c, String step, int times) {
        return message(c, step, PrepareText.killed(step, times));
    }

    static String shadersDiffer(Context c, String name, String version, String detail) {
        return s(c, R.string.prepare_text_shaders_differ, forGame(name, version));
    }

    static String shadersDiffer(Context c, String name, String version, long missing, long total, String example, String detail) {
        String v = version == null || version.isEmpty() ? "" : ",";
        String ex = example.startsWith("/") ? s(c, R.string.prepare_text_shaders_missing_example_path, PrepareText.shown(example)) : "";
        return s(c, R.string.prepare_text_shaders_missing_example, n(c, missing), n(c, total), forGame(name, version), v, ex);
    }

    static String shadersDifferUnread(Context c, String name, String version, String detail) {
        return shadersDiffer(c, name, version, detail) + s(c, R.string.prepare_text_dlc_maybe_missing);
    }

    static String addonNotImported(Context c, String name, long absent, long total, String file, boolean nup, String detail) {
        String kind = nup ? s(c, R.string.prepare_text_addon_import) : s(c, R.string.prepare_text_addon_dump);
        return s(c, R.string.prepare_text_addon_absent, n(c, absent), n(c, total), name,
                PrepareText.shown(file), nup ? s(c, R.string.prepare_text_addon_import_kind) : s(c, R.string.prepare_text_addon_dump_kind), kind);
    }

    static String noShadersRead(Context c, String name, String detail) {
        return s(c, R.string.prepare_text_no_shaders, name);
    }

    static String failedText(Context c, String step, String error, boolean structured) {
        if (structured && !error.isEmpty()) return error;
        return s(c, R.string.prepare_text_failed_step, PrepareText.lower(step));
    }

    public static String failureSummary(Context c, String step, String error, String detail) {
        String summary = error.split("\n", 2)[0].trim();
        return s(c, R.string.prepare_text_xlate_mismatch, summary.isEmpty()
                ? s(c, R.string.prepare_text_stopped, step) + " " + s(c, R.string.prepare_text_retry_share) : summary, "");
    }

    /** The localized card text for a canonical PrepareText.Failure */
    static String message(Context c, String step, PrepareText.Failure f) {
        if (f == null) return "";
        String text = f.text;
        if (f.id.equals(PrepareText.ID_XLATE)) return s(c, R.string.prepare_text_xlate_mismatch,
                s(c, R.string.prepare_text_stopped, step), s(c, R.string.prepare_text_xlate_mismatch_text));
        if (f.id.equals(PrepareText.ID_SPACE)) return s(c, R.string.prepare_text_xlate_mismatch,
                s(c, R.string.prepare_text_stopped, step), s(c, R.string.prepare_text_storage_full));
        if (f.id.equals(PrepareText.ID_DAMAGED)) {
            int open = text.indexOf(": "), close = text.indexOf(" (", open + 2);
            if (open >= 0 && close > open) {
                String excerpt = text.substring(open + 2, close);
                int paren = text.indexOf('(', close), end = text.indexOf(')', paren + 1);
                if (paren >= 0 && end > paren) {
                    String inside = text.substring(paren + 1, end);
                    int sp = inside.indexOf(' ');
                    long parts = sp > 0 ? Long.parseLong(inside.substring(0, sp).replace(",", "")) : 1;
                    return s(c, parts == 1 ? R.string.prepare_text_damaged_parts_one : R.string.prepare_text_damaged_parts_many,
                            step, excerpt, parts);
                }
                return s(c, R.string.prepare_text_damaged, s(c, R.string.prepare_text_stopped, step), excerpt);
            }
        }
        if (f.id.equals(PrepareText.ID_GUEST_VULKAN)) {
            int at = text.indexOf(PrepareText.GUEST_VULKAN_ONLY), comma = text.lastIndexOf(", ", at);
            if (at >= 0 && comma >= 0) return s(c, R.string.prepare_text_guest_vulkan,
                    s(c, R.string.prepare_text_stopped, step), text.substring(comma + 2, at));
        }
        if (f.id.equals(PrepareText.ID_MEMORY)) return s(c, R.string.prepare_text_memory, s(c, R.string.prepare_text_stopped, step));
        if (f.id.equals(PrepareText.ID_SHADERS_FAILED)) return s(c, R.string.prepare_text_shaders_failed, s(c, R.string.prepare_text_stopped, step));
        if (f.id.equals(PrepareText.ID_SHADERS_ABSENT)) return s(c, R.string.prepare_text_shaders_absent, s(c, R.string.prepare_text_stopped, step));
        if (f.id.equals(PrepareText.ID_KILLED)) return s(c, R.string.prepare_text_killed, s(c, R.string.prepare_text_stopped, step));
        if (f.id.equals(PrepareText.ID_PROFILE_KEY)) {
            int a = text.indexOf("'"), b = text.indexOf("'", a + 1);
            if (a >= 0 && b > a) return s(c, R.string.prepare_text_profile_key, step, text.substring(a + 1, b));
        }
        if (f.id.equals(PrepareText.ID_TOOL_BUG)) {
            int a = text.indexOf("("), b = text.indexOf(")", a + 1);
            if (a >= 0 && b > a) return s(c, R.string.prepare_text_tool_bug, step, text.substring(a + 1, b));
        }
        if (f.id.equals(PrepareText.ID_READ)) {
            int a = text.indexOf("("), b = text.indexOf(")", a + 1);
            if (a >= 0 && b > a) return s(c, R.string.prepare_text_read_error, step, text.substring(a + 1, b), s(c, R.string.prepare_text_retry_share));
        }
        if (f.id.equals(PrepareText.ID_EXCEPTION)) return s(c, R.string.prepare_text_unexpected_error, step, s(c, R.string.prepare_text_retry_share));
        if (f.id.equals(PrepareText.ID_KILLED_AGAIN)) {
            int a = text.indexOf(' '), b = text.indexOf(" times while "), end = text.indexOf(". Close other apps");
            if (a >= 0 && b > a && end > b) return s(c, R.string.prepare_text_killed_again, text.substring(a, b), text.substring(b + 13, end));
        }
        if (f.id.equals(PrepareText.ID_APP)) return s(c, R.string.prepare_text_app_problem, step, s(c, R.string.prepare_text_retry_share));
        if (f.id.equals(PrepareText.ID_STOPPED)) return s(c, R.string.prepare_text_stopped, step) + " " + s(c, R.string.prepare_text_retry_share);
        return s(c, R.string.prepare_text_xlate_mismatch, text.isEmpty() ? s(c, R.string.prepare_text_stopped, step) : text, "");
    }
}
