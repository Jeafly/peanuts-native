package dev.peanuts.ui;

import android.content.Context;

import dev.peanuts.app.R;

/**
 * Display text for GameAreas' canonical English keys and GameHelp's canonical explanations.
 * The pure-Java tables stay English for GameAreasJvmTest, GameHelpJvmTest and GamePagePort's
 * matching of upstream's row titles; this is the boundary where they become localized resources.
 */
public final class GameText {
    private GameText() {}

    private static final String[] AREA_KEYS = {
        "graphics", "mods", "saves", "options", "controls", "amiibo",
        "companion", "build", "files", "help", "online", "advanced"
    };
    private static final int[] AREA_LABELS = {
        R.string.game_area_graphics_label, R.string.game_area_mods_label, R.string.game_area_saves_label,
        R.string.game_area_options_label, R.string.game_area_controls_label, R.string.game_area_amiibo_label,
        R.string.game_area_companion_label, R.string.game_area_build_label, R.string.game_area_files_label,
        R.string.game_area_help_label, R.string.game_area_online_label, R.string.game_area_advanced_label
    };
    private static final int[] AREA_LINES = {
        R.string.game_area_graphics_line, R.string.game_area_mods_line, R.string.game_area_saves_line,
        R.string.game_area_options_line, R.string.game_area_controls_line, R.string.game_area_amiibo_line,
        R.string.game_area_companion_line, R.string.game_area_build_line, R.string.game_area_files_line,
        R.string.game_area_help_line, R.string.game_area_online_line, R.string.game_area_advanced_line
    };

    /** The localized label of an area key; an unknown key stays as it is. */
    public static String areaLabel(Context c, String key) {
        for (int i = 0; i < AREA_KEYS.length; i++) if (AREA_KEYS[i].equals(key)) return c.getString(AREA_LABELS[i]);
        return key;
    }

    /** The localized description line of an area key. */
    public static String areaLine(Context c, String key) {
        for (int i = 0; i < AREA_KEYS.length; i++) if (AREA_KEYS[i].equals(key)) return c.getString(AREA_LINES[i]);
        return "";
    }

    /** "<area>, <game>" on the second screen. */
    public static String areaNamePair(Context c, String area, String name) {
        return area == null || area.isEmpty() ? name : c.getString(R.string.game_area_name_pair, area, name);
    }

    private static final String[] GROUP_KEYS = {
        "More", "Driver", "Picture", "Speed", "Game options", "Controls", "Companion",
        "Saves", "Prepare", "Pack", "On this device", "Help", "Advanced"
    };
    private static final int[] GROUP_LABELS = {
        R.string.game_area_group_more, R.string.game_area_group_driver, R.string.settings_group_picture,
        R.string.settings_group_speed, R.string.game_area_group_game_options, R.string.home_section_controls,
        R.string.settings_companion, R.string.game_area_group_saves, R.string.home_prepare,
        R.string.home_pack, R.string.game_area_group_on_this_device, R.string.home_section_help,
        R.string.home_advanced
    };

    /** A group's display label; canonical group names from GameAreas stay English for row lookup. */
    public static String group(Context c, String group) {
        for (int i = 0; i < GROUP_KEYS.length; i++) if (GROUP_KEYS[i].equals(group)) return c.getString(GROUP_LABELS[i]);
        return group == null ? null : SettingsText.get(c, group);
    }

    private static final String[] HELP_TITLES = {
        "GPU driver", "Resolution", "Window", "3D scene", "Console mode", "Resolution scale",
        "Upscaler", "Motion clarity", "Sharpness", "Temporal sharpness", "FSR sharpness",
        "Display", "Aspect ratio", "Frame rate cap", "Hold 60 fps", "Full game speed",
        "Dynamic resolution", "Frame generation", "Switch 2 Edition", "Full vegetation",
        "Hidden layers off", "Link Play", "Game language", "Rumble", "Button mapping",
        "On-screen controller", "Controller layout", "Motion sensitivity", "amiibo",
        "Companion", "Show the companion", "Back up saves", "Restore saves", "Import save",
        "Copy to another user", "Delete save data", "Prepare again", "Preparing",
        "Export pack\u2026", "Import pack\u2026", "Folders", "Add to home screen", "Played",
        "Try again", "Share log\u2026", "Share log", "Share build log", "Report how it runs\u2026",
        "GPU timing", "Instanced draws", "Classic render passes", "Background pipelines",
        "RAM saver", "Use fast cores", "Pause on return", "Advanced switches", "Extra environment"
    };
    private static final int[] HELP_TEXTS = {
        R.string.game_help_gpu_driver, R.string.game_help_resolution, R.string.game_help_window,
        R.string.game_help_3d_scene, R.string.game_help_console_mode, R.string.game_help_resolution_scale,
        R.string.game_help_upscaler, R.string.game_help_motion_clarity, R.string.game_help_sharpness,
        R.string.game_help_temporal_sharpness, R.string.game_help_fsr_sharpness, R.string.game_help_display,
        R.string.game_help_aspect_ratio, R.string.game_help_frame_rate_cap, R.string.game_help_hold_60_fps,
        R.string.game_help_full_game_speed, R.string.game_help_dynamic_resolution, R.string.game_help_frame_generation,
        R.string.game_help_switch_2_edition, R.string.game_help_full_vegetation, R.string.game_help_hidden_layers_off,
        R.string.game_help_link_play, R.string.game_help_game_language, R.string.game_help_rumble,
        R.string.game_help_button_mapping, R.string.game_help_on_screen_controller, R.string.game_help_controller_layout,
        R.string.game_help_motion_sensitivity, R.string.game_help_amiibo, R.string.game_help_companion,
        R.string.game_help_show_the_companion, R.string.game_help_back_up_saves, R.string.game_help_restore_saves,
        R.string.game_help_import_save, R.string.game_help_copy_to_another_user, R.string.game_help_delete_save_data,
        R.string.game_help_prepare_again, R.string.game_help_preparing, R.string.game_help_export_pack,
        R.string.game_help_import_pack, R.string.game_help_folders, R.string.game_help_add_to_home_screen,
        R.string.game_help_played, R.string.game_help_try_again, R.string.game_help_share_log,
        R.string.game_help_share_log_run, R.string.game_help_share_build_log, R.string.game_help_report_how_it_runs,
        R.string.game_help_gpu_timing, R.string.game_help_instanced_draws, R.string.game_help_classic_render_passes,
        R.string.game_help_background_pipelines, R.string.game_help_ram_saver, R.string.game_help_use_fast_cores,
        R.string.game_help_pause_on_return, R.string.game_help_advanced_switches, R.string.game_help_extra_environment
    };

    /** GameHelp's explanation of a canonical row title; "Share log" here is the run's log entry. */
    public static String help(Context c, String title) {
        for (int i = 0; i < HELP_TITLES.length; i++) if (HELP_TITLES[i].equals(title)) return c.getString(HELP_TEXTS[i]);
        return SettingsHelpText.text(c, SettingsHelp.of(title));
    }
}
