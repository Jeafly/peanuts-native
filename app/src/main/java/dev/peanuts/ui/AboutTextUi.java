package dev.peanuts.ui;

import android.content.Context;

import dev.peanuts.app.R;

/**
 * Localized display text for AboutData's canonical English descriptions. The canonical table stays plain Java;
 * Android UI calls go through this boundary. Names, projects, licenses and URLs are absent from the map and stay
 * as they are.
 */
final class AboutTextUi {
    private AboutTextUi() {}

    private static final java.util.Map<String, Integer> TEXT = new java.util.HashMap<>();
    static {
        // Built on: Eden Duo's line and pill, then the All notices row
        TEXT.put(AboutData.BUILT_ON[2][1], R.string.about_eden_duo_line);
        TEXT.put(AboutData.BUILT_ON[2][2], R.string.about_its_notice);
        TEXT.put(AboutData.BUILT_ON[3][0], R.string.about_all_notices);
        TEXT.put(AboutData.BUILT_ON[3][1], R.string.about_app_license_notice);
        TEXT.put(AboutData.BUILT_ON[3][2], R.string.about_read_notice);
        // In this app: descriptive titles, then each row's line in table order
        TEXT.put(AboutData.THIRD_PARTY[0][0], R.string.home_frame_generation);
        TEXT.put(AboutData.THIRD_PARTY[3][0], R.string.settings_build_kits);
        int[] lines = {
            R.string.about_frame_generation_line,
            R.string.about_zerofg_line,
            R.string.about_pnk_crates_line,
            R.string.about_build_kits_line,
            R.string.about_fsr_line,
            R.string.about_libadrenotools_line,
            R.string.about_zstandard_line,
            R.string.about_noto_sans_line,
            R.string.about_ryujinx_line,
            R.string.about_nx2android_line,
            R.string.about_vee_line,
            R.string.about_bcdec_line,
            R.string.about_amiiboapi_line,
            R.string.about_acnh_60fps_line,
        };
        for (int i = 0; i < AboutData.THIRD_PARTY.length; i++) TEXT.put(AboutData.THIRD_PARTY[i][1], lines[i]);
    }

    static String get(Context c, String canonical) {
        if (canonical == null) return null;
        Integer id = TEXT.get(canonical);
        return id == null ? canonical : c.getString(id);
    }
}
