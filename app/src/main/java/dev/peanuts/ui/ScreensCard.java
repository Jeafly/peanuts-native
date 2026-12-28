package dev.peanuts.ui;

import android.app.Activity;
import android.content.Context;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.hardware.display.DisplayManager;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.InputDevice;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import dev.peanuts.app.R;
import dev.peanuts.PeanutsPrefs;

import java.util.ArrayList;
import java.util.List;

/**
 * The top of Settings › Screens: a picture of this device and a connected TV, each screen with what it shows while a game plays (DeviceScreens), the
 * device's name and kind, and one sentence of it. A screen of the picture leads to its group of Screens (SettingsPage.toGroup). The picture follows the
 * settings (LibrarySettings.refreshRows) and a TV that comes or goes while it shows.
 */
final class ScreensCard {
    private static ScreensCard shown;   // the card of the last lay(), while its activity is there (SettingsPage.forget)

    private final Activity a;
    private final DeviceScreens.Kind kind;
    private final Picture picture;
    private final TextView line;
    private final TextView tvChip;
    private final DisplayManager.DisplayListener displays = new DisplayManager.DisplayListener() {
        @Override public void onDisplayAdded(int id) { update(); }
        @Override public void onDisplayRemoved(int id) { update(); }
        @Override public void onDisplayChanged(int id) {}
    };

    /** The kind of this device (DeviceScreens.kind): a second screen, a hinge, a gamepad built in, the screen's sides */
    static DeviceScreens.Kind kind(Activity a) {
        boolean hinge = a.getPackageManager().hasSystemFeature(PackageManager.FEATURE_SENSOR_HINGE_ANGLE);
        boolean pad = false;
        for (int id : InputDevice.getDeviceIds()) {
            InputDevice d = InputDevice.getDevice(id);
            if (d != null && !d.isVirtual() && !d.isExternal() && (d.getSources() & InputDevice.SOURCE_GAMEPAD) == InputDevice.SOURCE_GAMEPAD) pad = true;
        }
        android.content.res.Configuration c = a.getResources().getConfiguration();
        return DeviceScreens.kind(dev.peanuts.companion.Companion.hasSecondDisplay(a), hinge, pad, c.smallestScreenWidthDp, Math.max(c.screenWidthDp, c.screenHeightDp));
    }

    /** The settings and the TV as they are now */
    private static DeviceScreens.State state(Activity a) {
        DeviceScreens.State s = new DeviceScreens.State();
        s.swap = PeanutsPrefs.swapScreens(a);
        s.tv = dev.peanuts.screens.Screens.tvConnected(a);
        s.tvPlay = PeanutsPrefs.tvPlay(a);
        s.tvCompanion = PeanutsPrefs.tvCompanion(a);
        s.beside = PeanutsPrefs.beside(a);
        s.clipOn = dev.peanuts.screens.Screens.clipOn(a);
        return s;
    }

    /** The card for Screens' page (SettingsPage.column); wide: the picture beside the words, else above them */
    static View card(Activity a, DeviceScreens.Kind kind, boolean wide) {
        return new ScreensCard(a, kind, wide).view;
    }

    private final LinearLayout view;

    private ScreensCard(Activity a, DeviceScreens.Kind kind, boolean wide) {
        this.a = a;
        this.kind = kind;
        view = PUi.card(a);
        LinearLayout in = wide ? PUi.row(a) : new LinearLayout(a);
        if (!wide) in.setOrientation(LinearLayout.VERTICAL);
        view.addView(in, PUi.fill());
        picture = new Picture(a);
        LinearLayout.LayoutParams pl = wide ? new LinearLayout.LayoutParams(PUi.dp(a, 250), ViewGroup.LayoutParams.WRAP_CONTENT)
                : new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        in.addView(picture, pl);
        LinearLayout words = new LinearLayout(a);
        words.setOrientation(LinearLayout.VERTICAL);
        if (wide) words.setPadding(PUi.dp(a, 20), 0, 0, 0);
        TextView name = PUi.text(a, name(a, kind), 18, R.color.pn_text, 700);
        name.setAccessibilityHeading(true);
        words.addView(name);
        LinearLayout chips = PUi.row(a);
        chips.addView(PUi.chip(a, kindLabel(a, kind)));
        tvChip = PUi.chip(a, a.getString(R.string.screens_card_tv_connected));
        LinearLayout.LayoutParams cl = PUi.wrap();
        cl.setMarginStart(PUi.dp(a, 6));
        chips.addView(tvChip, cl);
        PUi.add(words, chips, 8);
        line = PUi.text(a, "", 14, R.color.pn_text_2, 400);
        PUi.add(words, line, 8);
        PUi.add(words, PUi.small(a, a.getString(R.string.screens_card_choose_screen)), 6);
        if (wide) in.addView(words, PUi.weight()); else PUi.add(in, words, 14);
        view.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override public void onViewAttachedToWindow(View v) {
                DisplayManager dm = a.getSystemService(DisplayManager.class);
                if (dm != null) dm.registerDisplayListener(displays, new Handler(Looper.getMainLooper()));
                update();
            }
            @Override public void onViewDetachedFromWindow(View v) {
                DisplayManager dm = a.getSystemService(DisplayManager.class);
                if (dm != null) dm.unregisterDisplayListener(displays);
            }
        });
        shown = this;
        update();
    }

    /** The device's own name (its model), its kind when it has none */
    private static String name(Activity a, DeviceScreens.Kind kind) {
        String m = Build.MODEL == null ? "" : Build.MODEL.trim();
        return m.isEmpty() ? kindLabel(a, kind) : m;
    }

    // ---- DeviceScreens' canonical words, shown localized (DeviceScreens itself stays plain data) ----

    private static String kindLabel(Context c, DeviceScreens.Kind kind) {
        switch (kind) {
            case TWO_SCREENS: return c.getString(R.string.screens_card_kind_two_screens);
            case FOLDABLE: return c.getString(R.string.screens_card_kind_foldable);
            case HANDHELD: return c.getString(R.string.settings_value_handheld);
            case TABLET: return c.getString(R.string.screens_card_kind_tablet);
            case PHONE: return c.getString(R.string.screens_card_kind_phone);
            default: return kind.label;
        }
    }

    /** The kind's noun for a sentence ("this phone"): its label, lower-cased where the language has case */
    private static String noun(Context c, DeviceScreens.Kind kind) {
        String label = kindLabel(c, kind);
        return label.isEmpty() ? label : Character.toLowerCase(label.charAt(0)) + label.substring(1);
    }

    /** "top" or "bottom" for a sentence, from the word the picture uses */
    private static String topBottom(Context c, boolean top) {
        String word = c.getString(top ? R.string.hud_top : R.string.hud_bottom);
        return Character.toLowerCase(word.charAt(0)) + word.substring(1);
    }

    /** DeviceScreens.line, by kind and state, as resources */
    private static String lineText(Context c, DeviceScreens.Kind kind, DeviceScreens.State s) {
        boolean gameOnTv = s.tv && s.tvPlay, companionOnTv = s.tv && s.tvCompanion && !s.tvPlay;
        if (kind == DeviceScreens.Kind.TWO_SCREENS) {
            boolean builtInTop = !s.clipOn, secondTop = s.clipOn;
            if (gameOnTv) return c.getString(R.string.screens_card_line_game_tv_companion_second, topBottom(c, secondTop), topBottom(c, builtInTop));
            boolean gameTop = s.swap ? secondTop : builtInTop, otherTop = s.swap ? builtInTop : secondTop;
            if (companionOnTv) return c.getString(R.string.screens_card_line_game_screen_companion_tv, topBottom(c, gameTop));
            return c.getString(R.string.screens_card_line_game_screen_companion_other, topBottom(c, gameTop), topBottom(c, otherTop));
        }
        if (gameOnTv) return c.getString(R.string.screens_card_line_game_tv_companion_here, noun(c, kind));
        if (companionOnTv) return c.getString(R.string.screens_card_line_game_here_companion_tv, noun(c, kind));
        if (s.beside) return c.getString(R.string.screens_card_line_beside);
        return c.getString(R.string.screens_card_line_whole_screen);
    }

    /** A box's word, exact */
    private static String word(Context c, String canonical) {
        if (canonical == null) return null;
        switch (canonical) {
            case "Game": return c.getString(R.string.game_settings_section_game);
            case "Companion": return c.getString(R.string.settings_companion);
            case "Off": return c.getString(R.string.settings_state_off);
            case "No TV": return c.getString(R.string.screens_card_word_no_tv);
            default: return canonical;   // Android: a name
        }
    }

    /** A box's group for saying; the canonical group still leads (SettingsPage.toGroup) */
    private static String group(Context c, String canonical) {
        switch (canonical) {
            case DeviceScreens.SECOND: return c.getString(R.string.settings_group_second_screen);
            case DeviceScreens.COMPANION: return c.getString(R.string.settings_companion);
            case DeviceScreens.TV: return c.getString(R.string.settings_group_tv);
            case DeviceScreens.DISPLAY: return c.getString(R.string.home_section_display);
            default: return canonical;
        }
    }

    /** What is said for a box ("Top screen: the game"): its subject and what is on it, each mapped */
    private static String says(Context c, String canonical) {
        if (canonical == null) return null;
        if ("No TV or monitor connected".equals(canonical)) return word(c, "No TV");
        int at = canonical.indexOf(": ");
        if (at < 0) return canonical;
        return c.getString(R.string.settings_fact_pair, subject(c, canonical.substring(0, at)), shown(c, canonical.substring(at + 2)));
    }

    private static String subject(Context c, String canonical) {
        switch (canonical) {
            case "Top screen": return c.getString(R.string.hud_top);
            case "Bottom screen": return c.getString(R.string.settings_bottom_screen);
            case "TV": return c.getString(R.string.settings_group_tv);
            case "This foldable": return kindLabel(c, DeviceScreens.Kind.FOLDABLE);
            case "This handheld": return kindLabel(c, DeviceScreens.Kind.HANDHELD);
            case "This tablet": return kindLabel(c, DeviceScreens.Kind.TABLET);
            case "This phone": return kindLabel(c, DeviceScreens.Kind.PHONE);
            default: return canonical;
        }
    }

    private static String shown(Context c, String canonical) {
        switch (canonical) {
            case "the game": return c.getString(R.string.settings_mods_apply_target_game);
            case "the companion":
            case "the companion beside the game, with a controller": return c.getString(R.string.settings_companion);
            case "Android's own screen":
            case "what Android sends it": return "Android";
            case "off while the game is on the TV": return c.getString(R.string.settings_state_off);
            default: return canonical;
        }
    }

    /** A setting of Screens changed (LibrarySettings.refreshRows): the picture and its sentence follow */
    static void refresh() { if (shown != null) shown.update(); }

    /** The activity of the card went (SettingsPage.forget) */
    static void forget(Activity a) { if (shown != null && shown.a == a) shown = null; }

    private void update() {
        if (a.isDestroyed()) return;
        DeviceScreens.State s = state(a);
        picture.show(DeviceScreens.picture(kind, s));
        line.setText(lineText(a, kind, s));
        tvChip.setVisibility(s.tv ? View.VISIBLE : View.GONE);
    }

    /** The line at the end of Screens about the rows this device does not show; null on a device with a second screen */
    static View missing(Activity a, DeviceScreens.Kind kind) {
        if (DeviceScreens.missing(kind) == null) return null;
        return PUi.small(a, a.getString(R.string.screens_card_missing_second_screen, noun(a, kind)));
    }

    /** The boxes of DeviceScreens.picture, each laid out at its fractions of a picture twice as wide as high */
    private static final class Picture extends ViewGroup {
        private final List<DeviceScreens.Box> boxes = new ArrayList<>();
        private String drawn = "";

        Picture(Context c) { super(c); }

        void show(List<DeviceScreens.Box> now) {
            if (now.toString().equals(drawn)) return;   // the same picture: the focus stays where it is
            drawn = now.toString();
            boolean focused = hasFocus();
            removeAllViews();
            boxes.clear();
            boxes.addAll(now);
            for (DeviceScreens.Box b : now) addView(box(getContext(), b));
            if (focused) for (int i = 0; i < getChildCount(); i++) if (getChildAt(i).isFocusable()) { getChildAt(i).requestFocus(); break; }
        }

        @Override protected void onMeasure(int ws, int hs) {
            int max = PUi.dp(getContext(), 300);
            int w = MeasureSpec.getMode(ws) == MeasureSpec.UNSPECIFIED ? max : Math.min(max, MeasureSpec.getSize(ws));
            int h = w / 2;
            for (int i = 0; i < getChildCount(); i++) {
                DeviceScreens.Box b = boxes.get(i);
                getChildAt(i).measure(MeasureSpec.makeMeasureSpec(Math.max(1, Math.round((b.r - b.l) * w)), MeasureSpec.EXACTLY),
                        MeasureSpec.makeMeasureSpec(Math.max(1, Math.round((b.b - b.t) * h)), MeasureSpec.EXACTLY));
            }
            setMeasuredDimension(MeasureSpec.getMode(ws) == MeasureSpec.EXACTLY ? MeasureSpec.getSize(ws) : w, h);
        }

        @Override protected void onLayout(boolean changed, int l, int t, int r, int b) {
            int h = b - t, w = h * 2, x0 = Math.max(0, (r - l - w) / 2);   // centred where the card is wider than the picture
            for (int i = 0; i < getChildCount(); i++) {
                DeviceScreens.Box x = boxes.get(i);
                View v = getChildAt(i);
                int left = x0 + Math.round(x.l * w), top = Math.round(x.t * h);
                v.layout(left, top, left + v.getMeasuredWidth(), top + v.getMeasuredHeight());
            }
        }
    }

    /** One box: the body and a TV's stand are drawn only; a screen has its word and leads to its group */
    private static View box(Context c, DeviceScreens.Box b) {
        int text = PUi.col(c, R.color.pn_text), text2 = PUi.col(c, R.color.pn_text_2);
        switch (b.look) {
            case SHELL: {
                View v = new View(c);
                v.setBackground(PUi.round(Color.TRANSPARENT, PUi.dp(c, 14), text2, PUi.dp(c, 2)));
                v.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
                return v;
            }
            case STAND: case FOLD: {
                View v = new View(c);
                v.setBackground(PUi.round(b.look == DeviceScreens.Look.FOLD ? (text2 & 0x00FFFFFF) | 0x66000000 : text2, PUi.dp(c, 2), 0, 0));
                v.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
                return v;
            }
            default: break;
        }
        int fill, stroke, ink;
        switch (b.look) {
            case GAME: fill = PUi.col(c, R.color.pn_tint); stroke = text; ink = text; break;
            case COMPANION: fill = PUi.col(c, R.color.pn_primary); stroke = PUi.col(c, R.color.pn_primary_deep); ink = PUi.col(c, R.color.pn_on_primary); break;
            case OFF: fill = Color.BLACK; stroke = text2; ink = 0x99FFFFFF; break;
            case NO_TV: fill = Color.TRANSPARENT; stroke = text2; ink = text2; break;
            default: fill = PUi.col(c, R.color.pn_card); stroke = PUi.col(c, R.color.pn_card_stroke); ink = text2; break;   // ANDROID
        }
        TextView t = new TextView(c);
        t.setText(word(c, b.word));
        t.setTextColor(ink);
        t.setTypeface(PUi.face(700));
        t.setGravity(Gravity.CENTER);
        t.setMaxLines(1);
        t.setAutoSizeTextTypeUniformWithConfiguration(7, 13, 1, TypedValue.COMPLEX_UNIT_SP);
        int pad = PUi.dp(c, 3);
        t.setPadding(pad, pad, pad, pad);
        GradientDrawable shape = PUi.round(fill, PUi.dp(c, 7), stroke, PUi.dp(c, 1.5f));
        if (b.look == DeviceScreens.Look.NO_TV) shape.setStroke(PUi.dp(c, 1.5f), stroke, PUi.dp(c, 5), PUi.dp(c, 4));
        t.setBackground(PUi.ripple(c, shape));
        if (b.group != null) {
            t.setClickable(true);
            t.setFocusable(true);
            t.setContentDescription(c.getString(R.string.screens_card_goes_to, says(c, b.says), group(c, b.group)));
            t.setOnClickListener(Haptics.on(Haptics.Word.TICK, v -> SettingsPage.toGroup(b.group)));
        }
        return t;
    }
}
