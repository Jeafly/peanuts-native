package dev.peanuts.local;

import android.content.Context;

import dev.peanuts.app.R;

/**
 * Localized display text for LocalText's canonical English constants. The canonical class stays plain Java for its JVM tests;
 * Android UI calls go through this boundary. A string absent from the map stays as it is.
 */
public final class LocalTextUi {
    private LocalTextUi() {}

    private static final java.util.Map<String, Integer> TEXT = new java.util.HashMap<>();
    static {
        TEXT.put(LocalText.BACK, R.string.online_back);
        TEXT.put(LocalText.CHANGE, R.string.online_change);
        TEXT.put(LocalText.CHECKED_AT_JOIN, R.string.local_checked_at_join);
        TEXT.put(LocalText.CHECKING_MODS, R.string.local_checking_mods);
        TEXT.put(LocalText.CLOSE, R.string.build_page_menu_close);
        TEXT.put(LocalText.CODE_BUTTON, R.string.local_code_button);
        TEXT.put(LocalText.CODE_FIELD, R.string.local_code_field);
        TEXT.put(LocalText.CODE_FOR, R.string.local_code_for);
        TEXT.put(LocalText.CODE_HINT, R.string.local_code_hint);
        TEXT.put(LocalText.CODE_LINE, R.string.local_code_line);
        TEXT.put(LocalText.CODE_LINE_WIDE, R.string.local_code_line_wide);
        TEXT.put(LocalText.CODE_SHORT, R.string.local_code_short);
        TEXT.put(LocalText.CODE_SUB, R.string.local_code_sub);
        TEXT.put(LocalText.FULL, R.string.local_full);
        TEXT.put(LocalText.GAME_VERSION, R.string.online_version);
        TEXT.put(LocalText.HERE, R.string.local_here);
        TEXT.put(LocalText.HOST, R.string.local_host);
        TEXT.put(LocalText.HOST_LINE, R.string.local_host_line);
        TEXT.put(LocalText.IN_GAME, R.string.local_in_game);
        TEXT.put(LocalText.JOIN, R.string.local_join);
        TEXT.put(LocalText.JOIN_BUTTON, R.string.local_join_button);
        TEXT.put(LocalText.JOIN_SUB, R.string.local_join_sub);
        TEXT.put(LocalText.JUST_NOW, R.string.kit_page_just_now);
        TEXT.put(LocalText.KEEP_ON, R.string.local_keep_on);
        TEXT.put(LocalText.LINK_PLAY, R.string.local_link_play);
        TEXT.put(LocalText.LOOKING, R.string.local_looking);
        TEXT.put(LocalText.MARK_NOT_OPEN, R.string.local_not_open_mark);
        TEXT.put(LocalText.MARK_OPEN, R.string.local_mark_open);
        TEXT.put(LocalText.MARK_FULL, R.string.local_mark_full);
        TEXT.put(LocalText.MODS, R.string.ingame_tab_mods);
        TEXT.put(LocalText.NOT_OPEN, R.string.local_not_open);
        TEXT.put(LocalText.NO_ROOMS, R.string.local_no_rooms);
        TEXT.put(LocalText.NO_WIFI_INTRO, R.string.local_no_wifi_intro);
        TEXT.put(LocalText.NO_WIFI_NOTE, R.string.local_no_wifi_note);
        TEXT.put(LocalText.NO_WIFI_STEPS[0][0], R.string.local_no_wifi_step_1_t);
        TEXT.put(LocalText.NO_WIFI_TITLE, R.string.local_no_wifi_title);
        TEXT.put(LocalText.NO_WIFI_TITLE_SHORT, R.string.local_no_wifi_title_short);
        TEXT.put(LocalText.OTHER_GAMES, R.string.local_other_games);
        TEXT.put(LocalText.PLAYERS, R.string.local_players);
        TEXT.put(LocalText.PLAY_ALONE, R.string.local_play_alone);
        TEXT.put(LocalText.PLAY_TOGETHER, R.string.local_play_together);
        TEXT.put(LocalText.REACH, R.string.local_reach);
        TEXT.put(LocalText.REACHED, R.string.local_room_reached);
        TEXT.put(LocalText.READY_LINE, R.string.local_ready_line);
        TEXT.put(LocalText.READY_NOTE, R.string.local_ready_note);
        TEXT.put(LocalText.READY, R.string.library_ready);
        TEXT.put(LocalText.READY_TITLE, R.string.local_ready_title);
        TEXT.put(LocalText.READY_TO_HOST, R.string.local_ready_to_host);
        TEXT.put(LocalText.REMOVED, R.string.local_removed);
        TEXT.put(LocalText.RENAME, R.string.local_rename);
        TEXT.put(LocalText.ROOMS_NEARBY, R.string.local_rooms_nearby);
        TEXT.put(LocalText.ROOM_CODE, R.string.local_room_code);
        TEXT.put(LocalText.SAME_GAME, R.string.local_same_game);
        TEXT.put(LocalText.SAME_MODS, R.string.local_same_mods);
        TEXT.put(LocalText.SAME_NEEDED, R.string.local_same_needed);
        TEXT.put(LocalText.SAME_VERSION, R.string.local_same_version);
        TEXT.put(LocalText.SAME_WIFI, R.string.local_same_wifi);
        TEXT.put(LocalText.START, R.string.local_start);
        TEXT.put(LocalText.START_AND_JOIN, R.string.local_start_and_join);
        TEXT.put(LocalText.TILE, R.string.local_tile);
        TEXT.put(LocalText.TILE_LINE, R.string.local_tile_line);
        TEXT.put(LocalText.TILE_TEXT, R.string.local_tile_text);
        TEXT.put(LocalText.HOTSPOT, R.string.local_hotspot);
        TEXT.put(LocalText.TRY_AGAIN, R.string.online_try_again);
        TEXT.put(LocalText.UNREACHABLE, R.string.local_unreachable);
        TEXT.put(LocalText.UP_TO, R.string.local_up_to);
        TEXT.put(LocalText.YOUR_NAME, R.string.local_your_name);
    }

    public static String get(Context c, String canonical) {
        Integer id = TEXT.get(canonical);
        return id == null ? canonical : c.getString(id);
    }

    /** Spoken versions of combined canonical strings, without changing LocalText's plain-Java canonical API. */
    public static String sentence(Context c, String first, String second) {
        return second == null || second.isEmpty() ? first : c.getString(R.string.settings_sentence_pair, first, second);
    }

    public static String pair(Context c, String first, String second) {
        return second == null || second.isEmpty() ? first : c.getString(R.string.build_pages_comma_place, first, second);
    }
}
