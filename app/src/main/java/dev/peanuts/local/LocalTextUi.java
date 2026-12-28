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
        TEXT.put(LocalText.NO_WIFI_STEPS[0][1], R.string.local_no_wifi_step_1_d);
        TEXT.put(LocalText.NO_WIFI_STEPS[1][0], R.string.local_no_wifi_step_2_t);
        TEXT.put(LocalText.NO_WIFI_STEPS[1][1], R.string.local_no_wifi_step_2_d);
        TEXT.put(LocalText.NO_WIFI_STEPS[2][0], R.string.local_no_wifi_step_3_t);
        TEXT.put(LocalText.NO_WIFI_STEPS[2][1], R.string.local_no_wifi_step_3_d);
        TEXT.put("Other mods", R.string.local_mark_other_mods);
        TEXT.put("Other version", R.string.local_mark_other_version);
        TEXT.put("Other Peanuts", R.string.local_mark_other_peanuts);
        TEXT.put("Other game", R.string.local_mark_other_game);
        TEXT.put("Build first", R.string.local_mark_build_first);
        TEXT.put("Update Peanuts on this device, then join.", R.string.local_why_update_peanuts);
        TEXT.put("The host needs to update Peanuts first.", R.string.local_why_host_update);
        TEXT.put("Everyone in a room needs the game. Add it to your games and build it, then join.", R.string.local_why_all_need_game);
        TEXT.put("Everyone in a room needs the same version of the game. Import the same update on both devices, then build again.", R.string.local_why_same_version);
        TEXT.put("Everyone in a room needs the same mods and cheats. Turn on the same ones as the host, or turn them off on both devices.", R.string.local_why_same_mods);
        TEXT.put("Couldn't reach the room", R.string.local_why_cant_reach);
        TEXT.put("this game", R.string.local_why_this_game);
        TEXT.put("its local play", R.string.local_mode_default);
        TEXT.put("the game's local play", R.string.local_not_open_mode);
        TEXT.put("In the game, open its local play", R.string.local_open_default);
        TEXT.put("None on", R.string.local_mods_none);
        TEXT.put("1 room nearby", R.string.local_nearby_one);
        TEXT.put(LocalText.NO_WIFI_TITLE, R.string.local_no_wifi_title);
        TEXT.put(LocalText.NO_WIFI_TITLE_SHORT, R.string.local_no_wifi_title_short);
        TEXT.put(LocalStart.NO_WIFI, R.string.local_no_wifi_line);
        // RoomCode.joinError's sentences (canonical there and for ctl; mapped only where shown)
        TEXT.put("Type the room code or the address the host sees.", R.string.local_join_error_empty);
        TEXT.put("That address is not complete. It looks like 192.168.x.y.", R.string.local_join_error_address_incomplete);
        TEXT.put("That address is on the internet, not on this Wi-Fi.", R.string.local_join_error_address_internet);
        TEXT.put("That code has a letter codes don't use. Check it with the host.", R.string.local_join_error_bad_letter);
        TEXT.put("That's an online room code. Online play comes later.", R.string.local_join_error_online_code);
        TEXT.put("Room codes have 5 to 12 characters.", R.string.local_join_error_code_length);
        TEXT.put("That isn't a room code. Check it with the host.", R.string.local_join_error_not_code);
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
        if (canonical == null) return null;
        Integer id = TEXT.get(canonical);
        if (id != null) return c.getString(id);
        // Dynamic canonical sentences (LocalText's helper methods): match the English shape and rebuild
        // from the existing format resources, so callers passing the canonical result get localized text.
        java.util.regex.Matcher m;
        // hostSteps/joinSteps first: their shapes overlap the generic "In ..., open ..." pattern below
        if ((m = match(canonical, "After the game starts, open its local play\\. In (.+): (.+)\\. The room stays open while the game runs\\. If this screen turns off, everyone leaves the room\\.")).matches())
            return c.getString(R.string.local_host_steps_1) + c.getString(R.string.local_host_steps_2, m.group(1), m.group(2))
                    + c.getString(R.string.local_host_steps_3);
        if ((m = match(canonical, "After the game starts, open its local play\\. The room stays open while the game runs\\. If this screen turns off, everyone leaves the room\\.")).matches())
            return c.getString(R.string.local_host_steps_1) + c.getString(R.string.local_host_steps_3);
        if ((m = match(canonical, "In the game, open its local play and look for rooms\\.")).matches())
            return c.getString(R.string.local_open_default) + c.getString(R.string.local_join_steps_2);
        if ((m = match(canonical, "In (.+?), open (.+) and look for rooms\\.")).matches())
            return c.getString(R.string.local_open_named, m.group(1), m.group(2)) + c.getString(R.string.local_join_steps_2);
        if ((m = match(canonical, "Pick (.+)'s session\\. Your name in the (.+) is (.+)\\.")).matches())
            return c.getString(R.string.local_join_steps_3,
                    "the host".equals(m.group(1)) ? c.getString(R.string.local_join_the_host) : m.group(1),
                    "game".equals(m.group(2)) ? c.getString(R.string.local_join_step_where) : m.group(2), m.group(3));
        if ((m = match(canonical, "(\\d+) of (\\d+) players\\. When someone leaves, the room shows up as open again\\.")).matches())
            return c.getString(R.string.local_why_full_line, num(m, 1), num(m, 2));
        if ((m = match(canonical, "(\\d+) of (\\d+) players")).matches())
            return c.getString(R.string.local_players_line, num(m, 1), num(m, 2));
        if ((m = match(canonical, "(\\d+) rooms nearby")).matches())
            return c.getString(R.string.local_nearby_many, num(m, 1));
        if ((m = match(canonical, "(\\d+) on")).matches())
            return c.getString(R.string.local_mods_on, num(m, 1));
        if ((m = match(canonical, "Address (.+)")).matches())
            return c.getString(R.string.local_address, m.group(1));
        if ((m = match(canonical, "Room (.+) added\\. It shows up when the game looks for rooms\\.")).matches())
            return c.getString(R.string.local_code_added, c.getString(R.string.local_code_room, m.group(1)));
        if ((m = match(canonical, "Room (.+)")).matches())
            return c.getString(R.string.local_code_room, m.group(1));
        if ((m = match(canonical, "Couldn't reach (.+)")).matches())
            return c.getString(R.string.local_unreachable_prefix, get(c, m.group(1)));
        if ((m = match(canonical, "(.+)'s room")).matches())
            return c.getString(R.string.local_room_of, m.group(1));
        if ((m = match(canonical, "(.+), on this Wi-Fi")).matches())
            return c.getString(R.string.local_where, m.group(1));
        if ((m = match(canonical, "When someone hosts (.+) on this Wi-Fi, their room shows up here\\.")).matches())
            return c.getString(R.string.local_empty, m.group(1));
        if ((m = match(canonical, "Other version: (.+)\\. Yours: (.+)")).matches())
            return c.getString(R.string.local_other_version_line, m.group(1), m.group(2));
        if ((m = match(canonical, "(.+) needs a newer Peanuts")).matches())
            return c.getString(R.string.local_why_newer_peanuts, m.group(1));
        if ((m = match(canonical, "(.+) runs an older Peanuts")).matches())
            return c.getString(R.string.local_why_older_peanuts, m.group(1));
        if ((m = match(canonical, "(.+) is not in your games")).matches())
            return c.getString(R.string.local_why_not_in_games, m.group(1));
        if ((m = match(canonical, "(.+) plays a game you don't have")).matches())
            return c.getString(R.string.local_why_unknown_game, m.group(1));
        if ((m = match(canonical, "Open (.+)'s Play together to join this room\\.")).matches())
            return c.getString(R.string.local_why_open_together, m.group(1));
        if ((m = match(canonical, "(.+) plays version (.+)")).matches())
            return c.getString(R.string.local_why_version, m.group(1), m.group(2));
        if ((m = match(canonical, "(.+) plays another version")).matches())
            return c.getString(R.string.local_why_another_version, m.group(1));
        if ((m = match(canonical, "Yours is (.+)\\. (.+)")).matches())
            return c.getString(R.string.local_why_yours, m.group(1)) + get(c, m.group(2));
        if ((m = match(canonical, "(.+) has other mods on")).matches())
            return c.getString(R.string.local_why_other_mods, m.group(1));
        if ((m = match(canonical, "(.+) is full")).matches())
            return c.getString(R.string.local_why_full, m.group(1));
        if ((m = match(canonical, "Build (.+) first")).matches())
            return c.getString(R.string.local_why_build_first, m.group(1));
        if ((m = match(canonical, "(.+) plays (.+)\\. Build it on its game page, then join\\.")).matches())
            return c.getString(R.string.local_why_not_built, m.group(1), m.group(2));
        if ((m = match(canonical, "(.+) plays (.+)")).matches())
            return c.getString(R.string.local_why_plays, m.group(1), m.group(2));
        if ((m = match(canonical, "(.+) has not created the room in (.+) yet\\. You can start now: it shows up in your game as soon as .+ does\\.")).matches())
            return c.getString(R.string.local_not_open_line, m.group(1), get(c, m.group(2)));
        if ((m = match(canonical, "After the game starts, open (.+) and pick (.+)'s session\\.")).matches())
            return c.getString(R.string.local_join_now, get(c, m.group(1)), "the host".equals(m.group(2)) ? c.getString(R.string.local_join_the_host) : m.group(2));
        if ((m = match(canonical, "After the game starts, open (.+) and make a room\\. Players see it in Peanuts as soon as the game runs\\.")).matches())
            return c.getString(R.string.local_host_now, get(c, m.group(1)));
        if ((m = match(canonical, "In (.+), open (.+)")).matches())
            return c.getString(R.string.local_open_named, m.group(1), m.group(2));
        return canonical;
    }

    private static java.util.regex.Matcher match(String text, String pattern) {
        return java.util.regex.Pattern.compile(pattern).matcher(text);
    }

    private static int num(java.util.regex.Matcher m, int group) { return Integer.parseInt(m.group(group)); }

    /** Spoken versions of combined canonical strings, without changing LocalText's plain-Java canonical API. */
    public static String sentence(Context c, String first, String second) {
        return second == null || second.isEmpty() ? first : c.getString(R.string.settings_sentence_pair, first, second);
    }

    public static String pair(Context c, String first, String second) {
        return second == null || second.isEmpty() ? first : c.getString(R.string.settings_where_pair, first, second);
    }
}
