package dev.peanuts.update;

import android.content.Context;

import dev.peanuts.app.R;

/**
 * Display text for Problem's canonical English Why table and dynamic space/busy messages.
 * Problem.java stays Android-free for UpdateJvmTest; this is the boundary where its text becomes localized resources.
 */
public final class ProblemText {
    private static final String[] TITLES = {
        R.string.update_problem_no_internet,           // OFFLINE
        R.string.update_problem_no_internet,           // CHECK_OFFLINE
        R.string.update_problem_github_no_answer,      // SLOW
        R.string.update_problem_no_secure,             // SECURE
        R.string.update_problem_redirected,            // HOST
        R.string.update_problem_rate_limited,          // BUSY
        R.string.update_problem_github_broken,         // SERVER
        R.string.update_problem_version_gone,          // GONE
        R.string.update_problem_bad_answer,            // LIST
        R.string.update_problem_metered,               // METERED
        R.string.update_problem_no_space,              // NO_SPACE
        R.string.update_problem_save_failed,           // NOT_WRITTEN
        R.string.update_problem_damaged,               // MISMATCH
        R.string.update_problem_no_checksum,           // NO_CHECKSUM
        R.string.update_problem_too_big,               // TOO_BIG
        R.string.update_problem_stopped,               // CANCELLED
        R.string.update_problem_not_peanuts,           // OTHER_APP
        R.string.update_problem_wrong_key,             // OTHER_SIGNER
        R.string.update_problem_not_newer,             // OLDER
        R.string.update_problem_wrong_device,          // ANDROID
        R.string.update_problem_game_running,          // GAME_RUNS
        R.string.update_problem_build_running,         // BUILD_RUNS
        R.string.update_problem_permission,            // NOT_ALLOWED
        R.string.update_problem_not_installed,         // ABORTED
        R.string.update_problem_blocked,               // BLOCKED
        R.string.update_problem_mismatch,              // CONFLICT
        R.string.update_problem_read_failed,           // INVALID
        R.string.update_problem_timeout,               // TIMEOUT
        R.string.update_problem_not_installed          // INSTALLER
    };

    private static final String[] TEXTS = {
        R.string.update_problem_no_internet_resume,    // OFFLINE
        R.string.update_problem_no_internet_check,     // CHECK_OFFLINE
        R.string.update_problem_github_no_answer_text, // SLOW
        R.string.update_problem_no_secure_text,        // SECURE
        R.string.update_problem_redirected_text,       // HOST
        R.string.update_problem_rate_limited_text,     // BUSY
        R.string.update_problem_github_broken_text,    // SERVER
        R.string.update_problem_version_gone_text,     // GONE
        R.string.update_problem_bad_answer_text,       // LIST
        R.string.update_problem_metered_text,          // METERED
        R.string.update_problem_no_space_text,         // NO_SPACE
        R.string.update_problem_save_failed_text,      // NOT_WRITTEN
        R.string.update_problem_damaged_text,          // MISMATCH
        R.string.update_problem_no_checksum_text,      // NO_CHECKSUM
        R.string.update_problem_too_big_text,          // TOO_BIG
        R.string.update_problem_stopped_text,          // CANCELLED
        R.string.update_problem_not_peanuts_text,      // OTHER_APP
        R.string.update_problem_wrong_key_text,        // OTHER_SIGNER
        R.string.update_problem_not_newer_text,        // OLDER
        R.string.update_problem_wrong_device_text,     // ANDROID
        R.string.update_problem_game_running_text,     // GAME_RUNS
        R.string.update_problem_build_running_text,    // BUILD_RUNS
        R.string.update_problem_permission_text,       // NOT_ALLOWED
        R.string.update_problem_cancelled_text,        // ABORTED
        R.string.update_problem_blocked_text,          // BLOCKED
        R.string.update_problem_mismatch_text,         // CONFLICT
        R.string.update_problem_read_failed_text,      // INVALID
        R.string.update_problem_timeout_text,          // TIMEOUT
        R.string.update_problem_no_reason_text         // INSTALLER
    };

    private ProblemText() {}

    /** Display title for a Problem's canonical Why. */
    public static String title(Context c, Problem.Why w) {
        int i = w.ordinal();
        return i < TITLES.length ? c.getString(TITLES[i]) : w.title;
    }

    /** Display body for a Problem's canonical Why, without dynamic numbers or wait times. */
    public static String canonicalText(Context c, Problem.Why w) {
        int i = w.ordinal();
        return i < TEXTS.length ? c.getString(TEXTS[i]) : w.text;
    }

    /** Display body for a Problem, including localized dynamic NO_SPACE and BUSY messages. */
    public static String text(Context c, Problem p) {
        if (p.why == Problem.Why.NO_SPACE) {
            String[] bytes = p.detail == null ? null : p.detail.split(" needed, ");
            if (bytes != null && bytes.length == 2 && bytes[1].endsWith(" free")) {
                try {
                    long need = Long.parseLong(bytes[0]);
                    long free = Long.parseLong(bytes[1].substring(0, bytes[1].length() - 5));
                    return space(c, need, free);
                } catch (NumberFormatException ignored) {
                }
            }
        } else if (p.why == Problem.Why.BUSY && p.text != null && !p.text.equals(p.why.text) && p.detail != null) {
            String s = p.text;
            long min = 0;
            if (s.startsWith("Try again in a minute,")) min = 1;
            else if (s.startsWith("Try again in an hour,")) min = 60;
            else if (s.startsWith("Try again in ") && s.contains(" minutes,")) {
                try { min = Long.parseLong(s.substring(13, s.indexOf(" minutes,"))); }
                catch (NumberFormatException ignored) { min = 0; }
            } else if (s.startsWith("Try again in ") && s.contains(" hours,")) {
                try { min = Long.parseLong(s.substring(13, s.indexOf(" hours,"))) * 60; }
                catch (NumberFormatException ignored) { min = 0; }
            }
            if (min > 0 && min <= 24 * 60) return busy(c, min);
        }
        return canonicalText(c, p.why);
    }

    /** Full "not enough space" sentence, with MB formatted by Problem.mb. */
    public static String space(Context c, long need, long free) {
        return c.getString(R.string.update_problem_space_detail, Problem.mb(need), Problem.mb(free), Problem.mb(Math.max(1 << 20, need - free)));
    }

    /** Short "needed / free" summary, with MB formatted by Problem.mb. */
    public static String spaceShort(Context c, long need, long free) {
        return c.getString(R.string.update_problem_space_short, Problem.mb(need), Problem.mb(free));
    }

    /** Full "try again in ..." sentence, with the localized duration. */
    public static String busy(Context c, long min) {
        String span = min == 1 ? c.getString(R.string.update_problem_busy_minute)
                : min < 60 ? c.getString(R.string.update_problem_busy_minutes, min)
                : min < 90 ? c.getString(R.string.update_problem_busy_hour)
                : c.getString(R.string.update_problem_busy_hours, (min + 30) / 60);
        return c.getString(R.string.update_problem_busy_detail, span);
    }
}
