package dev.peanuts.ui;

import android.content.Context;
import java.util.HashMap;
import java.util.Map;

import dev.peanuts.app.R;

/**
 * Display text for SettingsHelp's canonical English explanations and app defaults. The canonical table stays in English
 * for SettingsSearch and SettingsHelpJvmTest; this is the boundary where those strings become localized resources.
 */
public final class SettingsHelpText {
    private SettingsHelpText() {}

    private static final Map<String, Integer> TEXT = new HashMap<>();
    private static final Map<String, Integer> DEFAULT = new HashMap<>();

    private static void put(Map<String, Integer> map, String canonical, int resId) {
        map.put(canonical, resId);
    }

    static {
        put(TEXT, "A folder the app looks in for your games: NSP, NSZ, XCI and XCZ files, .nup files and dump folders. Everything inside shows on Home. Open it to remove it from the list; its files stay where they are.", R.string.settings_help_game_folder);
        put(TEXT, "A folder with game updates and DLC as NSP or NSZ files, matched to their games by title ID. Open it to remove it from the list; its files stay where they are.", R.string.settings_help_update_and_dlc_folder);
        put(TEXT, "Where new builds are written, on the phone or on an SD card. The first folder is the default, and a game page can pick another.", R.string.settings_help_build_folder);
        put(TEXT, "The folder where your frontend, such as ES-DE or Cocoon, keeps the covers and pictures it scraped. Each game takes its cover and banner from there, and Game options › Pictures can still choose others. The app only reads the folder.", R.string.settings_help_frontend_pictures);
        put(TEXT, "One folder for every game\'s save, each in a folder named after its title ID, so a sync app such as Syncthing or a save editor can reach them, and they stay when the app is uninstalled. Setting it copies your saves there, and a game with a different save in each place asks which one to keep; nothing is deleted. A game with its own save folder keeps that one. Open it to pick another or turn it off.", R.string.settings_help_saves_folder);
        put(TEXT, "A folder for frontends such as Cocoon. Each game ready to play gets a small file here, named after the game, that starts it. The app keeps the files current and changes only its own. Open it to turn it off.", R.string.settings_help_frontend_folder);
        put(TEXT, "Adds a folder with games, with updates and DLC, for builds, for your saves, with your frontend\'s pictures, or for a frontend: it asks what is in it, then opens the folder picker. Add several in a row, on the phone and on an SD card.", R.string.settings_help_add_folder);
        put(TEXT, "One game\'s folders: where its game files, its pack and its saves are. With more than one game, it asks which game first.", R.string.settings_help_folders);
        put(TEXT, "Reads the folders again, for games you added or removed while the app was open.", R.string.settings_help_rescan);
        put(TEXT, "Builds and plays uncompressed NSP and XCI files directly without creating a .nup copy. Saves gigabytes of storage, but the original files must stay where they are and your keys must stay in the app at every start. NSZ and XCZ files still import to .nup.", R.string.settings_help_load_nsp_xci_directly);
        put(TEXT, "Deletes the original dump of a game that is built already. The game keeps playing from its build. Keep the original while a later update may come: an update needs it.", R.string.settings_help_free_up_space);
        put(TEXT, "Finds leftovers and old files the app no longer needs, and removes the ones you tick. Saves are never listed.", R.string.settings_help_storage);
        put(TEXT, "The time you played every game in this app, counted only while a game runs. Each game\'s own time is on its page and on the second screen\'s card.", R.string.settings_help_played);
        put(TEXT, "A new build starts only while the phone charges. A build that runs goes on when the phone is unplugged; the next one waits for the charger.", R.string.settings_help_only_while_charging);
        put(TEXT, "New builds start only from 23:00 to 7:00. A build that runs at 7:00 goes on; the next one waits for the night. On Android 14 and newer it asks once for Alarms & reminders, so the builds start on time.", R.string.settings_help_overnight);
        put(TEXT, "A builder on a computer connected over adb can show on Home what it does for this device and the games it can bring. On, the app leaves what the computer writes unread until you turn it off again. Commands over adb still work.", R.string.settings_help_ignore_pcs);
        put(TEXT, "Your console\'s prod.keys. The app needs them to read inside NSP and XCI files and to build a game. They stay inside the app.", R.string.settings_help_keys);
        put(TEXT, "Your console\'s firmware, from a folder or a .zip. The app takes its fonts and Mii parts from it. Use the same version as your keys.", R.string.settings_help_firmware);
        put(TEXT, "The default language and region (such as English, Spanish or Japanese) every game starts in. Once set, each game\'s Default follows this language instead of the phone\'s, and a game\'s own Game language setting can still override it with any fixed language.", R.string.settings_help_console_language);
        put(TEXT, "The clock a game sees from its next start.", R.string.settings_help_time_of_day);
        put(TEXT, "The Vulkan driver games run on: the phone\'s own, or one you installed. A game can have its own.", R.string.settings_help_gpu_driver);
        put(TEXT, "Docked draws as on a TV, up to 1080p. Handheld draws as on the Switch\'s own screen, up to 720p, which is lighter. Unset, each game uses its own mode.", R.string.settings_help_console_mode);
        put(TEXT, "The size games with a choice of their own draw at.", R.string.settings_help_resolution);
        put(TEXT, "Draws the game\'s picture at a multiple of the size the game asks for. Above 1x is sharper and needs more of the GPU, below 1x is lighter. From the next start.", R.string.settings_help_resolution_scale);
        put(TEXT, "How the game\'s picture is scaled up to the screen. FSR and SGSR also sharpen it, the plain filters only scale.", R.string.settings_help_upscaler);
        put(TEXT, "How strongly FSR sharpens the picture. Higher is crisper and can show hard edges.", R.string.settings_help_fsr_sharpness);
        put(TEXT, "Draws the picture as a CRT shows it: scanlines, and for the CRT looks an aperture-grille mask and a vignette, curved as well. A game can have its own, and the quick menu changes it live.", R.string.settings_help_crt_filter);
        put(TEXT, "Draws the same CRT filter look on a game\'s companion screen on the bottom screen too, live. Android 13 and later; not on the companion beside the game.", R.string.settings_help_crt_filter_on_the_bottom_screen);
        put(TEXT, "Lets a game draw smaller while a scene is heavy, so its frame rate holds.", R.string.settings_help_dynamic_resolution);
        put(TEXT, "The highest frame rate games run at. A lower cap saves battery and keeps the device cooler.", R.string.settings_help_frame_rate_cap);
        put(TEXT, "Draws frames between the game\'s own, for smoother motion with a little more input delay. ZeroFG is built in. LSFG uses your own Lossless.dll.", R.string.settings_help_frame_generation);
        put(TEXT, "The target frame rate, the frames added for each game frame and, for LSFG, the motion estimation size. Pick Lossless.dll is here too.", R.string.settings_help_frame_generation_options);
        put(TEXT, "Keeps the game\'s busiest threads off the small cores of the processor. Faster, and a little warmer.", R.string.settings_help_use_fast_cores);
        put(TEXT, "Remembers the effects a game uses while you play and makes them ready before its next start. From the second start on, objects no longer show up late because of them. A game can have its own choice: the Peanuts tab of the in-game menu.", R.string.settings_help_learn_shaders_while_playing);
        put(TEXT, "Shows the frame rate and other values over the game. Tap the row to pick what it shows.", R.string.settings_help_overlay);
        put(TEXT, "Each player and the controller on it: its button mapping, the set-up, sticks and rumble. Kept for each controller.", R.string.settings_help_controllers);
        put(TEXT, "The touch controls over the game: their layout, when they show, their size and opacity, and vibration.", R.string.settings_help_on_screen_controller);
        put(TEXT, "How a controller opens the in-game menus: pressed, the game menu; held, the quick menu. By touch, swipe in from the left edge for the game menu or from the right edge for the quick menu.", R.string.settings_help_controller_in_game_panel);
        put(TEXT, "A button of your own that opens the quick menu in a game at once. Home (on the AYN Thor: Back) still opens the game menu, and held the quick menu.", R.string.settings_help_quick_menu_button);
        put(TEXT, "On a device with a second screen: the game you are on, with Play and its page, while you are in the app. Off leaves that screen to Android.", R.string.settings_help_bottom_screen);
        put(TEXT, "What the second screen shows while you play a game that has no companion: Android\'s own screen, the game\'s live stats, or its cover. The stats page\'s gear picks what it shows and its OLED guards.", R.string.settings_help_games_without_a_companion);
        put(TEXT, "Starts games on the other screen and the companion on this one, for a clip-on top screen. From the next game start.", R.string.settings_help_swap_screens);
        put(TEXT, "While a companion shows, its screen follows the brightness of the main screen. Off leaves each screen\'s brightness to Android, so the second screen keeps its own. From the next game start.", R.string.settings_help_match_main_screen_brightness);
        put(TEXT, "Companions are pages made for one game that show while you play, like its map, items or stats: on a second screen, beside the game or from the in-game menu. Install, update or remove them here, also from a .dsmod.zip file without the internet.", R.string.settings_help_companions);
        put(TEXT, "On a device with one screen, while a controller is connected, the game and its companion share the screen: the game at the left or on top, the companion beside it. Arrange screens in the in-game menu moves and resizes them. Without a controller the touch controls need the whole screen, so the game keeps it.", R.string.settings_help_companion_beside_the_game);
        put(TEXT, "While you play on this device, a TV or monitor connected by cable or wireless shows the game\'s companion. With Play on the TV the game goes to the TV, and its companion stays on this device.", R.string.settings_help_companion_on_a_tv);
        put(TEXT, "What a connected TV or monitor shows. System leaves it to Android and the device, as for any app. Play on the TV starts a game full screen there, and the screen it left goes black.", R.string.settings_help_tv_and_monitors);
        put(TEXT, "Whether a game keeps the screen in landscape (either side, or one fixed side), or turns with the phone.", R.string.settings_help_screen_rotation);
        put(TEXT, "Where a game\'s picture sits when it leaves black bars: drag it where you want it. Kept for each screen shape, for all games. In a game, with the companion beside it, Arrange screens moves and resizes both.", R.string.settings_help_arrange_screens);
        put(TEXT, "Keeps the screen on while Home shows a game being prepared. Some phones stop a job once the screen goes off.", R.string.settings_help_keep_the_screen_on_while_preparing);
        put(TEXT, "The console\'s users, each with saves of their own, and the one games start with.", R.string.settings_help_users);
        put(TEXT, "Make Miis of your own. Games that ask for a Mii list them as the console\'s.", R.string.settings_help_miis);
        put(TEXT, "Lets games find your amiibo on Peanuts\' own stand, no figure or keys needed. Off, a game finds no amiibo, as before. A game\'s own amiibo switch in its Game options comes first. From the next start.", R.string.settings_help_amiibo);
        put(TEXT, "Turning this on downloads each amiibo\'s picture from AmiiboAPI on GitHub (raw.githubusercontent.com) when a page shows it, while amiibo is on, and keeps it on this device. Off, the app downloads nothing for amiibo and shows its own card.", R.string.settings_help_amiibo_pictures);
        put(TEXT, "How Home shows your games: Grid, Row, Compact, Carousel or Covers. The View button on Home switches it too; hold it to choose.", R.string.settings_help_home_view);
        put(TEXT, "The app\'s touch feedback. System follows Android\'s setting, Off turns the app\'s own feedback off.", R.string.settings_help_haptics);
        put(TEXT, "How the app looks: its background and its colours, on both screens. Games never change.", R.string.settings_help_theme);
        put(TEXT, "The app\'s animations and the moving backgrounds. System follows Android\'s setting, Reduced keeps fades and progress only.", R.string.settings_help_motion);
        put(TEXT, "Soft sounds for each step, choice and Play, in the app and in the in-game menus. Silent when Android\'s touch sounds are off or the phone is on silent.", R.string.settings_help_sounds);
        put(TEXT, "Short messages over the game and in the app, like when the second screen hides or comes back. Off shows none.", R.string.settings_help_pop_ups);
        put(TEXT, "Where pop-ups show in a game. At the top they come down from the top edge, at the bottom left and right they slide in from that side. Short ones stack away from the edge, the newest nearest it; a longer one shows alone. In the app they always show at the top center, joined into one.", R.string.settings_help_place_in_games);
        put(TEXT, "How long a pop-up stays before it goes. A warning stays half as long again. With TalkBack on, as long as Android\'s accessibility timeout asks.", R.string.settings_help_pop_up_time);
        put(TEXT, "The size of a pop-up\'s text, and with it the pop-up.", R.string.settings_help_pop_up_size);
        put(TEXT, "How many pop-ups show at the same time. The others wait their turn.", R.string.settings_help_pop_ups_at_once);
        put(TEXT, "The menus\' soft open sound when a pop-up comes. Only while Sounds is on.", R.string.settings_help_pop_up_sound);
        put(TEXT, "The quick menu\'s Cheats and Mods tabs: the game\'s cheats and mods while it runs, each tab when the game has some. A game\'s own Mods & Cheats page can hide them for that game.", R.string.settings_help_mods_tab);
        put(TEXT, "A newer version of the app: what it brings, the download and the installation. Games, builds, saves, mods and settings stay.", R.string.settings_help_app_update);
        put(TEXT, "Looks for a newer version of the app on GitHub.", R.string.settings_help_check_for_updates);
        put(TEXT, "A new version is a pre-release on GitHub for about a day before it becomes a full release. On, the app offers it already then, marked as a beta. Off, only full releases, and a beta on offer goes at once. A beta you have installed stays until the next update.", R.string.settings_help_beta_updates);
        put(TEXT, "What the version of the app you have brought. It comes from the app\'s releases on GitHub once and is kept, so it shows without internet after that.", R.string.settings_help_changelog);
        put(TEXT, "A build kit is what the app needs to know of a game to build it: its settings, its shader list and its fixes. New games and fixes come as new kits, without an app update. Every kit is signed, and the app checks it before it uses it. A kit from a file that nobody signed asks for your word each time.", R.string.settings_help_build_kits);
        put(TEXT, "A mod kit converts a whole mod, such as CTGP Deluxe, for your version of the game. The app brings mod kits. With downloads on, it looks for newer ones in its releases on GitHub, and an installed mod changes only when you update it in the game\'s Mods & Cheats.", R.string.settings_help_mod_kits);
        put(TEXT, "A game starts and plays without technical details: a peanut and the game\'s cover instead of log lines, and no notices about graphics work over the game. The parts show under it while it is on. The logs keep every detail.", R.string.settings_help_smooth_experience);
        put(TEXT, "Part of Smooth Experience: the game\'s cover and a peanut instead of log lines, until the game shows.", R.string.settings_help_start_screen);
        put(TEXT, "Part of Smooth Experience: no notice while a game makes graphics in the background. On a first run parts of the picture may be missing for a moment.", R.string.settings_help_preparing_graphics_notice);
        put(TEXT, "Part of Smooth Experience: no notice when the graphics driver left out parts of the picture.", R.string.settings_help_graphics_driver_notice);
        put(TEXT, "Off, starting a game pauses music or a video, as most games do. On, they keep playing beside the game, a video in picture-in-picture too, and a phone call still pauses the game\'s sound. From the next game start.", R.string.settings_help_play_with_other_apps_sound);
        put(TEXT, "Checks whether this device can run your games: Android, memory, file access, the GPU and its driver, and each game\'s needs.", R.string.settings_help_readiness_check);
        put(TEXT, "Draws a test picture for a few seconds, with no game, and says whether the GPU and its driver passed.", R.string.settings_help_graphics_self_test);
        put(TEXT, "Answers to common questions, and what to try when something fails. Opens the browser.", R.string.settings_help_questions_and_answers);
        put(TEXT, "Sends the newest log of a game run or of a build, for a bug report.", R.string.settings_help_share_log);
        put(TEXT, "Sends a report with the newest log of a game run to peanuts-native.dev, after you say how the game runs. A user not linked yet links first, with one sign-in.", R.string.settings_help_send_log);
        put(TEXT, "Your reports on peanuts-native.dev with their review, replies and the versions that fix them. A fix in the version you have asks you to try again. Shows only in builds with the site link.", R.string.settings_help_my_reports);
        put(TEXT, "Checks your reports once a day and shows a notice when one gets a reply, a review or a fix. Asks to show notifications when you turn it on.", R.string.settings_help_report_updates);
        put(TEXT, "Links this user to an account on peanuts-native.dev: you approve a code there, and the app can then send your reports and logs. Unlink removes the link from this phone and the site.", R.string.settings_help_peanuts_native_dev);
        put(TEXT, "Every switch the app\'s host offers, by area, with a search. Each starts at Auto, which writes nothing.", R.string.settings_help_advanced);
        put(TEXT, "Shows the rows made for testing in a game\'s settings: advanced resolution, Upscaler and Dynamic resolution.", R.string.settings_help_tester_settings);
        put(TEXT, "Lets adb commands add games, start Prepare and install GPU drivers. Turn it on only while you use adb.", R.string.settings_help_adb_control_debug);
        put(TEXT, "Shows the messages only testers need, such as an unknown switch or an ignored adb command, and the in-game menu\'s tool words. Off, those messages go to the log only and the in-game menu says it in plain words. On for an app installed before this version, off for a new one.", R.string.settings_help_developer_view);
        put(DEFAULT, "Off", R.string.settings_state_off);
        put(DEFAULT, "Phone\'s language", R.string.settings_help_default_phone_language);
        put(DEFAULT, "The phone\'s clock", R.string.settings_help_default_phone_clock);
        put(DEFAULT, "System", R.string.home_system_value);
        put(DEFAULT, "Each game\'s own", R.string.settings_help_default_each_game);
        put(DEFAULT, "Phone 1080p", R.string.settings_help_default_phone_1080p);
        put(DEFAULT, "1x", R.string.settings_help_default_1x);
        put(DEFAULT, "SGSR 1", R.string.settings_help_default_sgsr1);
        put(DEFAULT, "Default", R.string.home_cap_default);
        put(DEFAULT, "40%", R.string.settings_help_default_40pct);
        put(DEFAULT, "60 fps", R.string.settings_help_default_60fps);
        put(DEFAULT, "Fixed, 2x", R.string.settings_help_default_fixed_2x);
        put(DEFAULT, "On", R.string.settings_state_on);
        put(DEFAULT, "Home, or hold − and +", R.string.settings_help_default_home_or_hold);
        put(DEFAULT, "Not set", R.string.settings_help_default_not_set);
        put(DEFAULT, "Stats", R.string.settings_value_stats);
        put(DEFAULT, "Off, on a handheld with its own controls On", R.string.settings_help_default_off_handheld_on);
        put(DEFAULT, "Landscape", R.string.settings_value_landscape);
        put(DEFAULT, "Centre", R.string.hud_centre);
        put(DEFAULT, "Player", R.string.settings_help_default_player);
        put(DEFAULT, "Grid", R.string.home_view_grid);
        put(DEFAULT, "Classic", R.string.hud_style_classic);
        put(DEFAULT, "Top center", R.string.settings_help_default_top_center);
        put(DEFAULT, "3 seconds", R.string.settings_help_default_3_seconds);
        put(DEFAULT, "Normal", R.string.hud_level_normal);
        put(DEFAULT, "Up to four", R.string.settings_help_default_up_to_four);
        put(DEFAULT, "Not linked", R.string.settings_help_default_not_linked);
        put(DEFAULT, "Auto", R.string.settings_help_default_auto);
    }

    private static String lookup(Map<String, Integer> map, Context c, String canonical) {
        if (canonical == null) return null;
        Integer id = map.get(canonical);
        if (id == null) {
            String key = canonical.toLowerCase(java.util.Locale.ROOT).replaceAll("[^a-z0-9]+", "_").replaceAll("^_|_$", "");
            int found = c.getResources().getIdentifier(key, "string", c.getPackageName());
            if (found != 0) return c.getString(found);
        }
        return id != null ? c.getString(id) : null;
    }

    /** The localized explanation of a row, keyed by SettingsHelp's canonical English text. */
    public static String text(Context c, SettingsHelp.Help h) {
        return h == null ? null : lookup(TEXT, c, h.text);
    }

    /** The localized app default of a row, keyed by SettingsHelp's canonical English default. */
    public static String deflt(Context c, SettingsHelp.Help h) {
        return h == null ? null : lookup(DEFAULT, c, h.deflt);
    }

    /** Where a row is placed: graphics and controls apply to every game, the rest to Settings. */
    public static String place(Context c, SettingsSections.Section s) {
        if (s == null) return null;
        if (s.key.equals("graphics") || s.key.equals("controls")) return c.getString(R.string.settings_help_place_every_game, SettingsText.label(c, s));
        return SettingsText.label(c, s);
    }
}
