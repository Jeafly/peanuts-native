package dev.peanuts.online;

import android.content.Context;

import dev.peanuts.app.R;

/**
 * Localized display text for NextendoText's canonical English constants. The canonical class stays plain Java for its JVM tests;
 * Android UI calls go through this boundary. A string absent from the map stays as it is.
 */
public final class NextendoTextUi {
    private NextendoTextUi() {}

    private static final java.util.Map<String, Integer> TEXT = new java.util.HashMap<>();
    static {
        int[] notice = {
            R.string.online_notice_0,
            R.string.online_notice_1,
            R.string.online_notice_2,
            R.string.online_notice_3,
            R.string.online_notice_4,
            R.string.online_notice_5,
        };
        for (int i = 0; i < NextendoText.NOTICE.length; i++) TEXT.put(NextendoText.NOTICE[i], notice[i]);
        TEXT.put(NextendoText.ACCEPT, R.string.online_accept);
        TEXT.put(NextendoText.ACCEPT_TITLE, R.string.online_accept_title);
        TEXT.put(NextendoText.ACCOUNT, R.string.settings_section_account);
        TEXT.put(NextendoText.ADD_FRIEND, R.string.online_add_friend);
        TEXT.put(NextendoText.ASK_SMALL, R.string.online_ask_small);
        TEXT.put(NextendoText.ASK_TEXT, R.string.online_ask_text);
        TEXT.put(NextendoText.ASK_TITLE, R.string.online_ask_title);
        TEXT.put(NextendoText.BACK, R.string.online_back);
        TEXT.put(NextendoText.BLOCK, R.string.online_block);
        TEXT.put(NextendoText.BLOCK_TEXT, R.string.online_block_text);
        TEXT.put(NextendoText.BLOCK_TITLE, R.string.online_block_title);
        TEXT.put(NextendoText.CANCEL, R.string.online_cancel);
        TEXT.put(NextendoText.CANCEL_SPOKEN, R.string.online_cancel_spoken);
        TEXT.put(NextendoText.CARD_OFF, R.string.online_card_off);
        TEXT.put(NextendoText.CARD_ON, R.string.online_card_on);
        TEXT.put(NextendoText.CHANGE, R.string.online_change);
        TEXT.put(NextendoText.CHANGE_FLAG, R.string.online_change_flag);
        TEXT.put(NextendoText.CODE_FORM, R.string.online_code_form);
        TEXT.put(NextendoText.CONNECT, R.string.online_connect);
        TEXT.put(NextendoText.CONNECTED_DEFAULT, R.string.online_connected_default);
        TEXT.put(NextendoText.CONNECTED_NOTE, R.string.online_connected_note);
        TEXT.put(NextendoText.CONNECTED_NOTE_AS, R.string.online_connected_note_as);
        TEXT.put(NextendoText.CONNECTED_NOTE_DOT, R.string.online_connected_note_dot);
        TEXT.put(NextendoText.CONNECTED_PREFIX, R.string.online_connected_prefix);
        TEXT.put(NextendoText.CONN_CONNECTED_LINE, R.string.online_conn_connected_line);
        TEXT.put(NextendoText.CONN_CONNECTED_PILL, R.string.online_conn_connected_pill);
        TEXT.put(NextendoText.CONN_NO_ANSWER_LINE, R.string.online_conn_no_answer_line);
        TEXT.put(NextendoText.CONN_NO_ANSWER_PILL, R.string.online_conn_no_answer_pill);
        TEXT.put(NextendoText.CONN_PLAYING_LINE, R.string.online_conn_playing_line);
        TEXT.put(NextendoText.CONN_PLAYING_PILL, R.string.online_conn_playing_pill);
        TEXT.put(NextendoText.CONN_WAITING_LINE, R.string.online_conn_waiting_line);
        TEXT.put(NextendoText.CONN_WAITING_PILL, R.string.online_conn_waiting_pill);
        TEXT.put(NextendoText.CONTINUE, R.string.online_continue);
        TEXT.put(NextendoText.DECLINE, R.string.online_decline);
        TEXT.put(NextendoText.DECLINE_TITLE, R.string.online_decline_title);
        TEXT.put(NextendoText.DISCONNECT, R.string.online_disconnect);
        TEXT.put(NextendoText.DISCONNECT_TEXT_SHARED, R.string.online_disconnect_text_shared);
        TEXT.put(NextendoText.DISCONNECT_TEXT_SINGLE, R.string.online_disconnect_text_single);
        TEXT.put(NextendoText.DISCONNECT_TITLE, R.string.online_disconnect_title);
        TEXT.put(NextendoText.FAIL_BUSY, R.string.online_fail_busy);
        TEXT.put(NextendoText.FAIL_DENIED, R.string.online_fail_denied);
        TEXT.put(NextendoText.FAIL_NO_GAME_TOKEN, R.string.online_fail_no_game_token);
        TEXT.put(NextendoText.FAIL_OTHER, R.string.online_fail_other);
        TEXT.put(NextendoText.FAIL_TIMEOUT, R.string.online_fail_timeout);
        TEXT.put(NextendoText.FAIL_TITLE, R.string.online_fail_title);
        TEXT.put(NextendoText.FAIL_WAIT, R.string.online_fail_wait);
        TEXT.put(NextendoText.FAVORITE, R.string.online_favorite);
        TEXT.put(NextendoText.FAVORITE_TITLE_OFF, R.string.online_favorite_title_off);
        TEXT.put(NextendoText.FAVORITE_TITLE_ON, R.string.online_favorite_title_on);
        TEXT.put(NextendoText.FLAG_HELP, R.string.online_flag_help);
        TEXT.put(NextendoText.FLAG_NONE, R.string.online_flag_none);
        TEXT.put(NextendoText.FLAG_NONE_SHORT, R.string.online_flag_none_short);
        TEXT.put(NextendoText.FLAG_PICK, R.string.online_flag_pick);
        TEXT.put(NextendoText.FLAG_TITLE, R.string.online_flag_title);
        TEXT.put(NextendoText.FRIENDS, R.string.online_friends);
        TEXT.put(NextendoText.FRIENDS_AND_ACTIVITY, R.string.online_friends_and_activity);
        TEXT.put(NextendoText.FRIENDS_BLOCKED, R.string.online_friends_blocked);
        TEXT.put(NextendoText.FRIENDS_PLAYING, R.string.online_friends_playing);
        TEXT.put(NextendoText.FRIENDS_REQUESTS, R.string.online_friends_requests);
        TEXT.put(NextendoText.FRIENDS_SENT, R.string.online_friends_sent);
        TEXT.put(NextendoText.FRIEND_CODE, R.string.online_friend_code);
        TEXT.put(NextendoText.FRIEND_CODE_HINT, R.string.online_friend_code_hint);
        TEXT.put(NextendoText.FRIEND_CODE_LINE, R.string.online_friend_code_line);
        TEXT.put(NextendoText.GAMES, R.string.online_games);
        TEXT.put(NextendoText.GAMES_NONE, R.string.online_games_none);
        TEXT.put(NextendoText.GAME_COMMON_TURN_ON, R.string.game_common_turn_on);
        TEXT.put(NextendoText.INTRO, R.string.online_intro);
        TEXT.put(NextendoText.LAST_DAYS_AGO, R.string.online_last_days_ago);
        TEXT.put(NextendoText.LAST_ON, R.string.online_last_on);
        TEXT.put(NextendoText.LAST_TODAY, R.string.online_last_today);
        TEXT.put(NextendoText.LAST_YESTERDAY, R.string.online_last_yesterday);
        TEXT.put(NextendoText.LATER, R.string.online_later);
        TEXT.put(NextendoText.LIST_CUT, R.string.online_list_cut);
        TEXT.put(NextendoText.MAKE_FAVORITE, R.string.online_make_favorite);
        TEXT.put(NextendoText.NEEDS_SIGN_IN, R.string.online_needs_sign_in);
        TEXT.put(NextendoText.NEEDS_SIGN_IN_TEXT, R.string.online_needs_sign_in_text);
        TEXT.put(NextendoText.NEXTENDO, R.string.online_open_nextendo);
        TEXT.put(NextendoText.NEXTENDO_NAME, R.string.online_nextendo_name);
        TEXT.put(NextendoText.NOTICE_SUBTITLE, R.string.online_notice_subtitle);
        TEXT.put(NextendoText.NOTICE_TITLE, R.string.online_section);
        TEXT.put(NextendoText.NOT_CONNECTED, R.string.online_not_connected);
        TEXT.put(NextendoText.NOT_CONNECTED_SHORT, R.string.online_not_connected_short);
        TEXT.put(NextendoText.NOT_FAVORITE, R.string.online_not_favorite);
        TEXT.put(NextendoText.NOT_KEPT, R.string.online_not_kept);
        TEXT.put(NextendoText.NOT_NOW, R.string.online_not_now);
        TEXT.put(NextendoText.NOT_TESTED, R.string.online_not_tested_yet);
        TEXT.put(NextendoText.NO_ACCOUNT, R.string.online_no_account);
        TEXT.put(NextendoText.NO_APPLICATION, R.string.online_no_application);
        TEXT.put(NextendoText.NO_FRIENDS, R.string.online_no_friends);
        TEXT.put(NextendoText.NO_FRIENDS_PLAYING, R.string.online_no_friends_playing);
        TEXT.put(NextendoText.NO_HISTORY, R.string.online_no_history);
        TEXT.put(NextendoText.OFF, R.string.online_off);
        TEXT.put(NextendoText.OFFLINE_NOW, R.string.online_offline_now);
        TEXT.put(NextendoText.ON, R.string.online_on);
        TEXT.put(NextendoText.ONLINE_NOW, R.string.online_online_now);
        TEXT.put(NextendoText.ONLINE_PLAY, R.string.online_switch);
        TEXT.put(NextendoText.ON_NEXTENDO_LINE, R.string.online_on_nextendo_line);
        TEXT.put(NextendoText.OPEN_ACCOUNT, R.string.online_account);
        TEXT.put(NextendoText.PEANUTS_ONLINE, R.string.online_peanuts_online);
        TEXT.put(NextendoText.PHONE_FLAG, R.string.online_flag_help);
        TEXT.put(NextendoText.PHONE_OWN, R.string.online_phone_own);
        TEXT.put(NextendoText.PLAYED_HOURS, R.string.online_played_hours);
        TEXT.put(NextendoText.PLAYED_LAST, R.string.online_played_last);
        TEXT.put(NextendoText.PLAYED_ONE_HOUR, R.string.online_played_one_hour);
        TEXT.put(NextendoText.PLAYED_UNDER_HOUR, R.string.online_played_under_hour);
        TEXT.put(NextendoText.PLAYING, R.string.online_playing_now);
        TEXT.put(NextendoText.PLAYING_GAME, R.string.online_playing_as);
        TEXT.put(NextendoText.PLAYING_NOW, R.string.online_playing_now);
        TEXT.put(NextendoText.PLAY_HISTORY, R.string.online_play_history);
        TEXT.put(NextendoText.PROFILE_FLAG_DONE, R.string.online_profile_flag_done);
        TEXT.put(NextendoText.PROFILE_FLAG_LINE, R.string.online_profile_flag_line);
        TEXT.put(NextendoText.PROFILE_FLAG_TITLE, R.string.online_profile_flag_title);
        TEXT.put(NextendoText.REACH_NO_ANSWER_LINE, R.string.online_reach_no_answer_line);
        TEXT.put(NextendoText.REACH_NO_ANSWER_PILL, R.string.online_reach_no_answer_pill);
        TEXT.put(NextendoText.REACH_NO_NETWORK_LINE, R.string.online_reach_no_network_line);
        TEXT.put(NextendoText.REACH_NO_NETWORK_PILL, R.string.online_reach_no_network_pill);
        TEXT.put(NextendoText.READING_VERSION, R.string.online_reading_version);
        TEXT.put(NextendoText.READY_STATE, R.string.online_ready_state);
        TEXT.put(NextendoText.REMOVE_FRIEND, R.string.online_remove_friend);
        TEXT.put(NextendoText.REMOVE_TEXT, R.string.online_remove_text);
        TEXT.put(NextendoText.REMOVE_TITLE, R.string.online_remove_title);
        TEXT.put(NextendoText.RESTART, R.string.online_restart);
        TEXT.put(NextendoText.RESTART_LINE, R.string.online_restart_line);
        TEXT.put(NextendoText.ROW, R.string.online_account);
        TEXT.put(NextendoText.SAY_BLOCKED_LINE, R.string.online_allow_again);
        TEXT.put(NextendoText.SAY_BLOCKED_TITLE, R.string.online_say_blocked_title);
        TEXT.put(NextendoText.SAY_BUILD_ACTION, R.string.game_area_build_label);
        TEXT.put(NextendoText.SAY_BUILD_LINE, R.string.online_say_build_line);
        TEXT.put(NextendoText.SAY_BUILD_TITLE, R.string.online_say_build_title);
        TEXT.put(NextendoText.SAY_CATALOG_LINE, R.string.online_say_catalog_line);
        TEXT.put(NextendoText.SAY_CATALOG_TITLE, R.string.online_say_catalog_title);
        TEXT.put(NextendoText.SAY_CLOSED_LINE, R.string.online_say_closed_line);
        TEXT.put(NextendoText.SAY_CLOSED_TITLE, R.string.online_say_closed_title);
        TEXT.put(NextendoText.SAY_CONNECT_TITLE, R.string.online_say_connect_title);
        TEXT.put(NextendoText.SAY_DISCORD_LINE, R.string.online_say_discord_line);
        TEXT.put(NextendoText.SAY_DISCORD_TITLE, R.string.online_say_discord_title);
        TEXT.put(NextendoText.SAY_ELSEWHERE_LINE, R.string.online_say_elsewhere_line);
        TEXT.put(NextendoText.SAY_ELSEWHERE_TITLE, R.string.online_say_elsewhere_title);
        TEXT.put(NextendoText.SAY_EMAIL_LINE, R.string.online_say_email_line);
        TEXT.put(NextendoText.SAY_EMAIL_TITLE, R.string.online_say_email_title);
        TEXT.put(NextendoText.SAY_EXPIRED_LINE, R.string.online_say_expired_line);
        TEXT.put(NextendoText.SAY_IMPORT_UPDATE, R.string.online_say_import_update);
        TEXT.put(NextendoText.SAY_MODS_ACTION, R.string.online_say_mods_action);
        TEXT.put(NextendoText.SAY_MODS_LINE, R.string.online_say_mods_line);
        TEXT.put(NextendoText.SAY_MODS_MANY, R.string.online_say_mods_many);
        TEXT.put(NextendoText.SAY_MODS_ONE, R.string.online_say_mods_one);
        TEXT.put(NextendoText.SAY_MODS_TITLE, R.string.online_say_mods_title);
        TEXT.put(NextendoText.SAY_NEEDS_ANOTHER, R.string.online_say_needs_another);
        TEXT.put(NextendoText.SAY_NEEDS_OTHER_LINE, R.string.online_say_needs_other_line);
        TEXT.put(NextendoText.SAY_NEEDS_VERSION, R.string.online_say_needs_version);
        TEXT.put(NextendoText.SAY_NOT_OFFERED_LINE, R.string.online_say_not_offered_line);
        TEXT.put(NextendoText.SAY_NOT_OFFERED_TITLE, R.string.online_say_not_offered_title);
        TEXT.put(NextendoText.SAY_NO_VERSION, R.string.online_no_application);
        TEXT.put(NextendoText.SAY_OFF_ACTION, R.string.online_say_off_action);
        TEXT.put(NextendoText.SAY_OFF_LINE, R.string.online_say_off_line);
        TEXT.put(NextendoText.SAY_OFF_TILE, R.string.amiibo_tile_off);
        TEXT.put(NextendoText.SAY_OFF_TITLE, R.string.online_say_mods_title);
        TEXT.put(NextendoText.SAY_PASS_LINE, R.string.online_say_pass_line);
        TEXT.put(NextendoText.SAY_PASS_TITLE, R.string.online_say_pass_title);
        TEXT.put(NextendoText.SAY_READY, R.string.online_say_ready);
        TEXT.put(NextendoText.SAY_READY_AS, R.string.online_say_ready_as);
        TEXT.put(NextendoText.SAY_READY_DOT, R.string.online_say_ready_dot);
        TEXT.put(NextendoText.SAY_READY_LINE, R.string.online_say_ready_line);
        TEXT.put(NextendoText.SAY_READY_TITLE, R.string.online_say_ready_title);
        TEXT.put(NextendoText.SAY_REFUSED_APP_SUSPENDED, R.string.online_refused_app_suspended);
        TEXT.put(NextendoText.SAY_REFUSED_LINE, R.string.online_say_refused_line);
        TEXT.put(NextendoText.SAY_SUSPENDED_LINE, R.string.online_say_suspended_line);
        TEXT.put(NextendoText.SAY_SUSPENDED_TITLE, R.string.online_say_suspended_title);
        TEXT.put(NextendoText.SAY_TURNED_AWAY, R.string.online_say_turned_away);
        TEXT.put(NextendoText.SAY_UNKNOWN_LINE, R.string.online_say_unknown_line);
        TEXT.put(NextendoText.SECTION, R.string.online_section);
        TEXT.put(NextendoText.SEND_REQUEST, R.string.online_send_request);
        TEXT.put(NextendoText.SEND_TITLE, R.string.online_send_title);
        TEXT.put(NextendoText.SHOW_ON_NEXTENDO, R.string.online_show_on_nextendo);
        TEXT.put(NextendoText.SHOW_PLAYING, R.string.online_show_playing);
        TEXT.put(NextendoText.SIGN_IN_AGAIN, R.string.online_sign_in_again);
        TEXT.put(NextendoText.SIGN_IN_FIRST, R.string.online_sign_in_first);
        TEXT.put(NextendoText.SIGN_IN_RAN_OUT, R.string.online_sign_in_ran_out);
        TEXT.put(NextendoText.STATE_HELD, R.string.online_state_held);
        TEXT.put(NextendoText.SWITCH, R.string.online_switch);
        TEXT.put(NextendoText.SWITCH_LINE, R.string.online_switch_line);
        TEXT.put(NextendoText.TESTED, R.string.online_tested);
        TEXT.put(NextendoText.TROUBLE_CHANGE, R.string.online_trouble_change);
        TEXT.put(NextendoText.TROUBLE_CODE_UNKNOWN, R.string.online_trouble_code_unknown);
        TEXT.put(NextendoText.TROUBLE_LIST, R.string.online_trouble_list);
        TEXT.put(NextendoText.TROUBLE_LIST_FULL, R.string.online_trouble_list_full);
        TEXT.put(NextendoText.TROUBLE_NETWORK, R.string.online_trouble_network);
        TEXT.put(NextendoText.TROUBLE_OWN_CODE, R.string.online_trouble_own_code);
        TEXT.put(NextendoText.TROUBLE_SIGNED_OUT, R.string.online_trouble_signed_out);
        TEXT.put(NextendoText.TROUBLE_WAITING, R.string.online_trouble_waiting);
        TEXT.put(NextendoText.TRY_AGAIN, R.string.online_try_again);
        TEXT.put(NextendoText.UNBLOCK, R.string.online_unblock);
        TEXT.put(NextendoText.UNBLOCK_TITLE, R.string.online_unblock_title);
        TEXT.put(NextendoText.VERSION, R.string.online_version);
        TEXT.put(NextendoText.VERSION_REQUIRED, R.string.online_version_required);
        TEXT.put(NextendoText.VERSION_SAME, R.string.online_version_same);
        TEXT.put(NextendoText.VERSION_YOURS, R.string.online_version_yours);
        TEXT.put(NextendoText.WAITING_FOR_ANSWER, R.string.online_waiting_for_answer);
        TEXT.put(NextendoText.WANTS_TO_BE_FRIENDS, R.string.online_wants_to_be_friends);
        TEXT.put(NextendoText.YOUR_CODE, R.string.online_your_code);
    }

    public static String sayTile(Context c, String canonical, String arg) {
        if (arg != null) return c.getString(R.string.online_say_needs_version, arg);
        String localized = get(c, canonical);
        return localized.equals(NextendoText.SAY_OFF_TILE) ? c.getString(R.string.online_off) : localized;
    }

    public static String sayLine(Context c, String canonical, String arg) {
        if (arg == null) return get(c, canonical);
        int id = canonical.equals(NextendoText.SAY_READY_TITLE) ? R.string.online_say_ready_line
                : canonical.equals(NextendoText.SAY_SUSPENDED_LINE) ? R.string.online_say_suspended_line
                : canonical.equals(NextendoText.SAY_CLOSED_LINE) ? R.string.online_say_closed_line
                : canonical.equals(NextendoText.SAY_UNKNOWN_LINE) ? R.string.online_say_unknown_line
                : canonical.equals(NextendoText.SAY_ELSEWHERE_LINE) ? R.string.online_say_elsewhere_line
                : canonical.equals(NextendoText.SAY_REFUSED_LINE) ? R.string.online_say_refused_line
                : canonical.equals(NextendoText.SAY_PASS_LINE) ? R.string.online_say_pass_line
                : R.string.online_say_expired_line;
        return c.getString(id, arg);
    }

    public static String sayCanonicalSentence(Context c, String canonical, String arg) {
        if (arg == null) {
            String localized = get(c, canonical);
            return localized.equals(NextendoText.SAY_OFF_TILE) ? c.getString(R.string.online_say_off_line) : localized;
        }
        return sayLine(c, canonical, arg);
    }

    public static String sayModsTail(Context c, int mods) {
        if (mods == NextendoText.SOME) return "";
        return mods == 1 ? c.getString(R.string.online_say_mods_one) : c.getString(R.string.online_say_mods_many, mods);
    }

    public static String sayReady(Context c, String account) {
        return account == null || account.isEmpty() ? c.getString(R.string.online_say_ready)
                : c.getString(R.string.online_say_ready_as, account);
    }

    public static String sayReadySentence(Context c, String account) {
        return (account == null || account.isEmpty() ? c.getString(R.string.online_say_ready_title)
                : c.getString(R.string.online_say_ready_title) + c.getString(R.string.online_say_ready_line, account))
                + c.getString(R.string.online_say_ready_dot);
    }

    public static String versionLine(Context c, String required, String installed) {
        String head = c.getString(R.string.online_version_required, required);
        if (installed == null) return head;
        String tail = required.equals(installed) ? c.getString(R.string.online_version_same)
                : c.getString(R.string.online_version_yours, installed);
        return head + " " + tail;
    }

    public static String noAccount(Context c, String name) {
        return c.getString(R.string.online_no_account, name);
    }

    public static String cardFlag(Context c, String country) {
        return country == null ? c.getString(R.string.online_card_flag_none) : c.getString(R.string.online_card_flag, country);
    }

    public static String restartLine(Context c) {
        return c.getString(R.string.online_card_off) + " " + c.getString(R.string.online_restart_line);
    }

    public static String get(Context c, String canonical) {
        Integer id = TEXT.get(canonical);
        return id == null ? canonical : c.getString(id);
    }

    /** Spoken versions of combined canonical strings, without changing NextendoText's plain-Java canonical API. */
    public static String saySentence(Context c, String sentence, String action) {
        if (action == null || action.isEmpty()) return sentence;
        if (sentence.equals(c.getString(R.string.online_say_off_line))) return sentence;
        return c.getString(R.string.settings_sentence_pair, sentence, action);
    }

    public static String rowSpoken(Context c, String line, String second, String action) {
        String spoken = second == null || second.isEmpty() ? line : c.getString(R.string.online_row_spoken, line, second);
        return action == null || action.isEmpty() ? spoken : c.getString(R.string.online_row_spoken, spoken, action);
    }

    public static String nextendoAccount(Context c, String account) {
        return c.getString(R.string.online_playing_line, account == null || account.isEmpty() ? c.getString(R.string.online_on) : account);
    }

    public static String playingAs(Context c, String name) {
        return c.getString(R.string.online_playing_as, name);
    }

    public static String phoneFlag(Context c, String country) {
        return country == null ? c.getString(R.string.online_phone_own)
                : c.getString(R.string.online_phone_flag, country);
    }

    public static String blockedLine(Context c, String user) {
        return c.getString(R.string.online_say_blocked_line, user);
    }

    public static String cardAccount(Context c, String account) {
        return account == null || account.isEmpty() ? c.getString(R.string.online_card_account) : c.getString(R.string.online_playing_as, account);
    }

    public static String spoken(Context c, String line, String second) {
        return second == null || second.isEmpty() ? line : c.getString(R.string.settings_sentence_pair, line, second);
    }

    public static String sentence(Context c, String first, String second) {
        return second == null || second.isEmpty() ? first : c.getString(R.string.settings_sentence_pair, first, second);
    }

    // ---- Dynamic sentences (NextendoText's plain-Java builders, localized) ----

    public static String connected(Context c, String username) {
        return username == null || username.isEmpty() ? c.getString(R.string.online_connected_default)
                : c.getString(R.string.online_connected_prefix) + username;
    }

    public static String expired(Context c, String username) {
        return connected(c, username) + c.getString(R.string.online_expired_suffix);
    }

    public static String refused(Context c, OnlineStatus.Reason r) {
        if (r == null) return null;
        switch (r) {
            case APP_SUSPENDED: return c.getString(R.string.online_refused_app_suspended);
            case APP_BLOCKED: return c.getString(R.string.online_refused_app_blocked);
            case EMAIL_NOT_VERIFIED: return c.getString(R.string.online_refused_email_not_verified);
            case DISCORD_NOT_LINKED: return c.getString(R.string.online_refused_discord_not_linked);
            case ACCOUNT_SUSPENDED: return c.getString(R.string.online_refused_account_suspended);
            case ACCOUNT_CLOSED: return c.getString(R.string.online_refused_account_closed);
            case ACCOUNT_UNKNOWN: return c.getString(R.string.online_refused_account_unknown);
            case ONLINE_ELSEWHERE: return c.getString(R.string.online_refused_online_elsewhere);
            case ACCOUNT_REFUSED: return c.getString(R.string.online_refused_account_refused);
            default: return null;
        }
    }

    public static String accountOf(Context c, String name) { return c.getString(R.string.online_account_of, name); }

    public static String flagHelp(Context c, String name) { return c.getString(R.string.online_flag_help, name); }

    public static String onNextendoLine(Context c, String account) {
        return account == null || account.isEmpty() ? c.getString(R.string.online_conn_connected_pill)
                : c.getString(R.string.online_on_nextendo_line, account);
    }

    public static String disconnectTitle(Context c, String account, String name) {
        return c.getString(R.string.online_disconnect_title, account == null || account.isEmpty() ? "Nextendo" : account, name);
    }

    public static String disconnectText(Context c, String name, boolean shared) {
        return c.getString(shared ? R.string.online_disconnect_text_shared : R.string.online_disconnect_text_single, name);
    }

    public static String askTitle(Context c, String name) { return c.getString(R.string.online_ask_title, name); }

    public static String askText(Context c, String name) { return c.getString(R.string.online_ask_text, name); }

    public static String playing(Context c, String game) {
        return game == null || game.isEmpty() ? c.getString(R.string.online_playing) : c.getString(R.string.online_playing_game, game);
    }

    public static String yourCode(Context c, String code) { return c.getString(R.string.online_your_code, code); }

    public static String sendTitle(Context c, String code) { return c.getString(R.string.online_send_title, code); }

    public static String acceptTitle(Context c, String name) { return c.getString(R.string.online_accept_title, name); }

    public static String declineTitle(Context c, String name) { return c.getString(R.string.online_decline_title, name); }

    public static String unblockTitle(Context c, String name) { return c.getString(R.string.online_unblock_title, name); }

    public static String favoriteTitle(Context c, String name, boolean on) {
        return c.getString(on ? R.string.online_favorite_title_on : R.string.online_favorite_title_off, name);
    }

    public static String removeTitle(Context c, String name) { return c.getString(R.string.online_remove_title, name); }

    public static String removeText(Context c, String name) { return c.getString(R.string.online_remove_text, name); }

    public static String blockTitle(Context c, String name) { return c.getString(R.string.online_block_title, name); }

    public static String blockText(Context c, String name) { return c.getString(R.string.online_block_text, name); }

    public static String profileFlagTitle(Context c, String country) { return c.getString(R.string.online_profile_flag_title, country); }

    public static String profileFlagDone(Context c, String country) { return c.getString(R.string.online_profile_flag_done, country); }

    public static String playedLine(Context c, long seconds, String when) {
        long h = seconds / 3600;
        String hours = h < 1 ? c.getString(R.string.online_played_under_hour)
                : h == 1 ? c.getString(R.string.online_played_one_hour) : c.getString(R.string.online_played_hours, h);
        return when == null ? hours : hours + c.getString(R.string.online_played_last, when);
    }

    public static String lastPlayed(Context c, long days, String date) {
        return days <= 0 ? c.getString(R.string.online_last_today)
                : days == 1 ? c.getString(R.string.online_last_yesterday)
                : days < 7 ? c.getString(R.string.online_last_days_ago, days) : c.getString(R.string.online_last_on, date);
    }

    public static String trouble(Context c, String outcome, int code, int kind) {
        switch (outcome) {
            case "NETWORK": case "UNAVAILABLE": return c.getString(R.string.online_trouble_network);
            case "WAITING": return c.getString(R.string.online_trouble_waiting);
            case "NOT_GRANTED": return c.getString(R.string.online_trouble_not_granted);
            case "SIGNED_OUT": case "SIGN_IN_AGAIN": return c.getString(R.string.online_trouble_signed_out);
            case "APP_SUSPENDED": return c.getString(R.string.online_refused_app_suspended);
            default:
                if (kind == NextendoText.TROUBLE_REQUEST && code == 404) return c.getString(R.string.online_trouble_code_unknown);
                if (kind == NextendoText.TROUBLE_REQUEST && code == 400) return c.getString(R.string.online_trouble_own_code);
                if (kind == NextendoText.TROUBLE_REQUEST && code == 409) return c.getString(R.string.online_trouble_list_full);
                return c.getString(kind == NextendoText.TROUBLE_LIST ? R.string.online_trouble_list : R.string.online_trouble_change);
        }
    }

    public static String connectedNote(Context c, String name, String username) {
        return c.getString(R.string.online_connected_note, name)
                + (username == null || username.isEmpty() ? c.getString(R.string.online_connected_note_dot)
                        : c.getString(R.string.online_connected_note_as, username));
    }

    public static String flagTitle(Context c, String country) { return c.getString(R.string.online_flag_title, country); }

    public static String failTitle(Context c, String name) { return c.getString(R.string.online_fail_title, name); }

    public static String failLine(Context c, String why) {
        String w = why == null ? "" : why;
        if (w.equals("timeout")) return c.getString(R.string.online_fail_timeout);
        if (w.startsWith("no_game_token")) {
            String line = null;
            try { line = refused(c, OnlineStatus.Reason.valueOf(w.substring(w.indexOf(':') + 1))); } catch (IllegalArgumentException e) { /* no reason of Nextendo's */ }
            return line != null ? line : c.getString(R.string.online_fail_no_game_token);
        }
        if (w.equals("wait")) return c.getString(R.string.online_fail_wait);
        if (w.equals("busy")) return c.getString(R.string.online_fail_busy);
        if (w.equals("denied") || w.equals("mismatch") || w.equals("no_tokens")) return c.getString(R.string.online_fail_denied);
        if (w.equals("no_application")) return c.getString(R.string.online_no_application);
        return c.getString(R.string.online_fail_other);
    }

    public static String intro(Context c, String game) { return c.getString(R.string.online_intro, game); }
}
