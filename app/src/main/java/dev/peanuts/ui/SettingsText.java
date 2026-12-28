package dev.peanuts.ui;

import android.content.Context;
import java.util.HashMap;
import java.util.Map;

import dev.peanuts.app.R;

/**
 * Display text for SettingsSections' canonical English keys and SettingsPage's own labels. The canonical strings stay in English
 * for place(), order(), glance(), icon(), search and JVM tests; this is the only boundary where they become localized resources.
 */
public final class SettingsText {
    private SettingsText() {}

    private static final Map<String, Integer> TEXT = new HashMap<>();
    static {
        TEXT.put("ADB control (debug)", R.string.home_adb_control);
        TEXT.put("About", R.string.home_section_about);
        TEXT.put("Account", R.string.settings_section_account);
        TEXT.put("Add folder", R.string.settings_add_folder);
        TEXT.put("Added", R.string.settings_glance_added);
        TEXT.put("Advanced", R.string.home_advanced);
        TEXT.put("Advanced and testing", R.string.settings_brief_developer);
        TEXT.put("Advanced, tester settings, adb and Developer view", R.string.settings_summary_developer);
        TEXT.put("Android\'s", R.string.settings_value_android);
        TEXT.put("App", R.string.settings_section_app);
        TEXT.put("App update", R.string.settings_app_update);
        TEXT.put("Arrange screens", R.string.home_arrange_screens);
        TEXT.put("Automatic", R.string.settings_value_automatic);
        TEXT.put("Beta updates", R.string.settings_beta_updates);
        TEXT.put("Both screens, the companion, a TV, rotation, keeping the screen on", R.string.settings_summary_screens_one);
        TEXT.put("Bottom screen", R.string.settings_bottom_screen);
        TEXT.put("Build folder", R.string.settings_build_folder);
        TEXT.put("Build kits", R.string.settings_build_kits);
        TEXT.put("Builds", R.string.settings_group_builds);
        TEXT.put("Buttons, touch and controller", R.string.settings_brief_controls);
        TEXT.put("Buttons, touch controls and the controller", R.string.settings_summary_controls);
        TEXT.put("CRT filter", R.string.home_crt_filter);
        TEXT.put("CRT filter on the bottom screen", R.string.home_crt_filter_bottom);
        TEXT.put("Changelog", R.string.settings_changelog);
        TEXT.put("Check for updates", R.string.home_check_updates);
        TEXT.put("Checks", R.string.settings_group_checks);
        TEXT.put("Checks for this device, the log, and answers to common questions.", R.string.settings_line_help);
        TEXT.put("Checks, log and answers", R.string.settings_brief_help);
        TEXT.put("Clock", R.string.settings_group_clock);
        TEXT.put("Close", R.string.settings_close);
        TEXT.put("Companion", R.string.settings_companion);
        TEXT.put("Companion beside the game", R.string.settings_companion_beside_game);
        TEXT.put("Companion on a TV", R.string.settings_companion_on_tv);
        TEXT.put("Companion, TV and rotation", R.string.settings_brief_screens);
        TEXT.put("Companions", R.string.settings_companions);
        TEXT.put("Console", R.string.settings_section_console);
        TEXT.put("Console language", R.string.home_console_language);
        TEXT.put("Console mode", R.string.settings_console_mode);
        TEXT.put("Controller: in-game panel", R.string.home_controller_panel);
        TEXT.put("Controllers", R.string.home_controllers);
        TEXT.put("Controls", R.string.home_section_controls);
        TEXT.put("Developer", R.string.settings_section_developer);
        TEXT.put("Developer view", R.string.settings_developer_view);
        TEXT.put("Display", R.string.home_section_display);
        TEXT.put("Docked", R.string.settings_value_docked);
        TEXT.put("Driver", R.string.settings_glance_driver);
        TEXT.put("Driver, picture and speed", R.string.settings_brief_graphics);
        TEXT.put("Dynamic resolution", R.string.home_dynamic_resolution);
        TEXT.put("Extras", R.string.settings_group_extras);
        TEXT.put("FSR sharpness", R.string.home_fsr_sharpness);
        TEXT.put("Feel", R.string.settings_group_feel);
        TEXT.put("Firmware", R.string.settings_firmware);
        TEXT.put("Folders", R.string.home_folders);
        TEXT.put("Folders, builds and space", R.string.settings_brief_library);
        TEXT.put("For every game. A game\'s own settings come first.", R.string.settings_line_defaults);
        TEXT.put("For testing and for adb. Leave these as they are unless you were asked to change one.", R.string.settings_line_developer);
        TEXT.put("For your games", R.string.settings_group_for_your_games);
        TEXT.put("Frame generation", R.string.home_frame_generation);
        TEXT.put("Frame generation options", R.string.home_frame_generation_options);
        TEXT.put("Frame rate", R.string.settings_glance_frame_rate);
        TEXT.put("Frame rate cap", R.string.home_frame_rate_cap);
        TEXT.put("Free up space", R.string.library_free_up_space);
        TEXT.put("Frontend folder", R.string.settings_frontend_folder);
        TEXT.put("Frontend pictures", R.string.settings_frontend_pictures);
        TEXT.put("GPU driver", R.string.home_gpu_driver);
        TEXT.put("GPU driver, picture and speed", R.string.settings_summary_graphics);
        TEXT.put("Game defaults", R.string.settings_heading_game_defaults);
        TEXT.put("Game folder", R.string.settings_game_folder);
        TEXT.put("Game, update and DLC folders, builds, space and play time", R.string.settings_summary_library);
        TEXT.put("Games", R.string.settings_glance_games);
        TEXT.put("Games without a companion", R.string.settings_games_without_companion);
        TEXT.put("Graphics", R.string.settings_section_graphics);
        TEXT.put("Graphics driver notice", R.string.settings_graphics_driver_notice);
        TEXT.put("Graphics self-test", R.string.home_graphics_self_test);
        TEXT.put("Handheld", R.string.settings_value_handheld);
        TEXT.put("Haptics", R.string.settings_haptics);
        TEXT.put("Help", R.string.home_section_help);
        TEXT.put("Home", R.string.settings_glance_home);
        TEXT.put("Home view", R.string.settings_home_view);
        TEXT.put("Home view, theme, haptics, motion, sounds, pop-ups, the in-game panel, updates, Smooth Experience and other apps\' sound", R.string.settings_summary_app);
        TEXT.put("How the app looks and feels, its pop-ups, its in-game panel, and its updates.", R.string.settings_line_app);
        TEXT.put("Ignore PCs", R.string.settings_ignore_pcs);
        TEXT.put("In game", R.string.settings_group_in_game);
        TEXT.put("In-game panel", R.string.settings_group_in_game_panel);
        TEXT.put("Keep the screen on while preparing", R.string.home_keep_screen_on);
        TEXT.put("Keys", R.string.settings_keys);
        TEXT.put("Keys and firmware", R.string.settings_group_keys_and_firmware);
        TEXT.put("Keys, firmware and the clock", R.string.settings_brief_console);
        TEXT.put("Keys, firmware, language and the clock", R.string.settings_summary_console);
        TEXT.put("Landscape", R.string.settings_value_landscape);
        TEXT.put("Language", R.string.settings_group_language);
        TEXT.put("Learn shaders while playing", R.string.home_learn_shaders);
        TEXT.put("Library", R.string.settings_library);
        TEXT.put("Load NSP / XCI directly", R.string.settings_load_nsp_xci_directly);
        TEXT.put("Look", R.string.settings_group_look);
        TEXT.put("Look, feel and updates", R.string.settings_brief_app);
        TEXT.put("Match main screen brightness", R.string.settings_match_main_brightness);
        TEXT.put("Miis", R.string.settings_miis);
        TEXT.put("Missing", R.string.settings_glance_missing);
        TEXT.put("Mod kits", R.string.settings_mod_kits);
        TEXT.put("Mods tab", R.string.settings_mods_tab);
        TEXT.put("More", R.string.home_more);
        TEXT.put("Motion", R.string.settings_motion);
        TEXT.put("My reports", R.string.home_my_reports);
        TEXT.put("Needs", R.string.settings_value_needs);
        TEXT.put("Off", R.string.settings_state_off);
        TEXT.put("On", R.string.settings_state_on);
        TEXT.put("On-screen controller", R.string.home_on_screen_controller);
        TEXT.put("Only while charging", R.string.settings_only_while_charging);
        TEXT.put("Overlay", R.string.home_overlay);
        TEXT.put("Overnight", R.string.settings_overnight);
        TEXT.put("PC", R.string.settings_group_pc);
        TEXT.put("Performance and picture", R.string.home_section_performance_picture);
        TEXT.put("Picture", R.string.settings_group_picture);
        TEXT.put("Place in games", R.string.settings_place_in_games);
        TEXT.put("Play time", R.string.settings_group_play_time);
        TEXT.put("Play with other apps\' sound", R.string.settings_play_with_other_apps_sound);
        TEXT.put("Played", R.string.home_played);
        TEXT.put("Playing", R.string.settings_glance_playing);
        TEXT.put("Pop-up size", R.string.settings_popup_size);
        TEXT.put("Pop-up sound", R.string.settings_popup_sound);
        TEXT.put("Pop-up time", R.string.settings_popup_time);
        TEXT.put("Pop-ups", R.string.settings_group_popups);
        TEXT.put("Pop-ups at once", R.string.settings_popups_at_once);
        TEXT.put("Preparing graphics notice", R.string.settings_preparing_graphics_notice);
        TEXT.put("Questions and answers", R.string.home_questions_and_answers);
        TEXT.put("Questions and logs", R.string.settings_group_questions_and_logs);
        TEXT.put("Quick menu button", R.string.settings_quick_menu_button);
        TEXT.put("Readiness check", R.string.home_readiness_check);
        TEXT.put("Readiness check, self-test, log and answers", R.string.settings_summary_help);
        TEXT.put("Report updates", R.string.home_report_updates);
        TEXT.put("Rescan", R.string.settings_rescan);
        TEXT.put("Resolution", R.string.home_resolution);
        TEXT.put("Resolution scale", R.string.settings_resolution_scale);
        TEXT.put("Reverse", R.string.settings_value_reverse);
        TEXT.put("Saves folder", R.string.settings_saves_folder);
        TEXT.put("Screen rotation", R.string.home_screen_rotation);
        TEXT.put("Screens", R.string.settings_section_screens);
        TEXT.put("Search settings", R.string.settings_search);
        TEXT.put("Second screen", R.string.settings_group_second_screen);
        TEXT.put("Send log", R.string.home_send_log);
        TEXT.put("Settings", R.string.home_settings);
        TEXT.put("Share log", R.string.home_share_log);
        TEXT.put("Smooth Experience", R.string.settings_smooth_experience);
        TEXT.put("Sounds", R.string.settings_sounds);
        TEXT.put("Space", R.string.game_sheet_space_label);
        TEXT.put("Speed", R.string.settings_group_speed);
        TEXT.put("Start screen", R.string.settings_start_screen);
        TEXT.put("Stats", R.string.settings_value_stats);
        TEXT.put("Storage", R.string.home_storage);
        TEXT.put("Swap screens", R.string.settings_swap_screens);
        TEXT.put("System", R.string.home_section_system);
        TEXT.put("TV", R.string.settings_group_tv);
        TEXT.put("TV and monitors", R.string.settings_tv_and_monitors);
        TEXT.put("Tester settings", R.string.home_tester_settings);
        TEXT.put("Testing", R.string.settings_group_testing);
        TEXT.put("The app, credits and licenses", R.string.settings_brief_about);
        TEXT.put("The app, its games, credits, licenses and Peanuts cracked", R.string.settings_summary_about);
        TEXT.put("The app, the games in it and the people who made it.", R.string.settings_line_about);
        TEXT.put("The companion beside the game, a TV, rotation, keeping the screen on", R.string.settings_line_screens_one);
        TEXT.put("The game\'s cover", R.string.settings_value_game_cover);
        TEXT.put("Theme", R.string.settings_theme);
        TEXT.put("Time of day", R.string.home_time_of_day);
        TEXT.put("Touch", R.string.settings_group_touch);
        TEXT.put("Update and DLC folder", R.string.settings_update_dlc_folder);
        TEXT.put("Updates", R.string.home_section_updates);
        TEXT.put("Upscaler", R.string.home_upscaler);
        TEXT.put("Use fast cores", R.string.home_use_fast_cores);
        TEXT.put("Users", R.string.home_users);
        TEXT.put("Users, Miis and amiibo", R.string.settings_brief_users);
        TEXT.put("What each screen shows, where the companion goes, and when the screen stays on.", R.string.settings_line_screens);
        TEXT.put("What games find on a console of their own: its keys, its firmware, its language and its clock.", R.string.settings_line_console);
        TEXT.put("Where the app finds your games, the space they take and the time you played.", R.string.settings_line_library);
        TEXT.put("Who plays, and the Miis and amiibo games can use.", R.string.settings_line_users);
        TEXT.put("amiibo pictures", R.string.settings_amiibo_pictures);
    }

    /** The localized display text for a canonical English key; a key absent from the table stays as it is */
    public static String get(Context c, String canonical) {
        Integer id = TEXT.get(canonical);
        return id == null ? canonical : c.getString(id);
    }

    /**
     * The canonical English key a displayed (localized) title or heading came from, for logic matching: rows are built with localized
     * titles, but place()/order()/icon() match canonical names. An exact canonical string stays itself; otherwise the table is read
     * backwards (a row title wins over other entries with the same localized text, then a heading). Unknown text stays as it is.
     */
    public static String canonical(Context c, String displayed) {
        if (displayed == null || TEXT.containsKey(displayed)) return displayed;
        String found = null;
        for (Map.Entry<String, Integer> e : TEXT.entrySet()) {
            if (!c.getString(e.getValue()).equals(displayed)) continue;
            if (SettingsSections.knownTitle(e.getKey())) return e.getKey();
            if (found == null || SettingsSections.knownHeading(e.getKey())) found = e.getKey();
        }
        return found == null ? displayed : found;
    }

    /**
     * A displayed value line with its localized start read back to canonical ("开启 · …" -> "On · …"), for BY_VALUE icon matching;
     * the longest localized table entry that starts the value at a word boundary wins. No match: the value as it is.
     */
    public static String canonicalValue(Context c, CharSequence value) {
        if (value == null) return null;
        String v = value.toString(), best = null, bestKey = null;
        for (Map.Entry<String, Integer> e : TEXT.entrySet()) {
            String shown = c.getString(e.getValue());
            if (shown.isEmpty() || !v.startsWith(shown)) continue;
            if (v.length() > shown.length() && Character.isLetter(v.charAt(shown.length()))) continue;
            if (best == null || shown.length() > best.length()) { best = shown; bestKey = e.getKey(); }
        }
        return best == null ? v : bestKey + v.substring(best.length());
    }

    public static String label(Context c, SettingsSections.Section s) { return get(c, s.label); }
    public static String line(Context c, SettingsSections.Section s) { return get(c, s.line); }
    public static String summary(Context c, SettingsSections.Section s, DeviceScreens.Kind kind) { return get(c, SettingsSections.summary(s, kind)); }
    public static String brief(Context c, SettingsSections.Section s) { return get(c, SettingsSections.brief(s)); }
    public static String group(Context c, String canonical) { return get(c, canonical); }
    public static String rowTitle(Context c, String canonical) { return get(c, canonical); }
    public static String value(Context c, String canonical) { return get(c, canonical); }
}
