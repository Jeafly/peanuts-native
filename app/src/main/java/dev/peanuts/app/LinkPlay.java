package dev.peanuts.app;

import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.text.InputType;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Toast;

import java.util.Collections;
import java.util.List;

/** Opt-in phone-to-PC Link Play. Applied at the next start, before the game's typed environment lines (which win). */
final class LinkPlay {
    private LinkPlay() {}
    static boolean has(String titleId) { Profile p = Profile.of(titleId); return p != null && p.linkPlay; }

    private static SharedPreferences p(Context c) { return Prefs.of(c); }
    private static String k(String key, String id) { return Prefs.gameKey("lp_" + key, id); }
    private static String get(Context c, String key, String id) { return p(c).getString(k(key, id), ""); }

    static String mode(Context c, String id) { return "visit".equals(get(c, "mode", id)) ? "visit" : "off"; }

    // Preserve the join details from earlier test builds without shipping a list of private peers.
    private static String room(Context c, String id) {
        if (p(c).contains(k("room", id))) return get(c, "room", id);
        return get(c, "code_" + get(c, "friend", id), id);
    }
    private static boolean internet(Context c, String id) {
        return p(c).getBoolean(k("internet", id), !room(c, id).isEmpty());
    }

    static List<String> env(Context c, String id) {
        if (!has(id)) return Collections.emptyList();
        return LinkPlayConfig.env("visit".equals(mode(c, id)), get(c, "addr", id), internet(c, id), room(c, id));
    }

    static String label(Context c, String id) {
        if (!"visit".equals(mode(c, id))) return c.getString(R.string.settings_state_off);
        if (!LinkPlayConfig.valid(get(c, "addr", id), internet(c, id), room(c, id))) return c.getString(R.string.link_play_label_needs_setup);
        return c.getString(internet(c, id) ? R.string.link_play_label_internet : R.string.link_play_label_wifi);
    }

    static void dialog(MainActivity a, Game g, Runnable done) {
        String id = g.titleId;
        new dev.peanuts.ui.Sheet(a).setTitle(a.getString(R.string.link_play_title))
                .setSingleChoiceItems(new String[] {a.getString(R.string.settings_state_off), a.getString(R.string.link_play_join_pc_host)}, "visit".equals(mode(a, id)) ? 1 : 0, (x, w) -> {
                    x.dismiss();
                    if (w == 0) {
                        if (p(a).edit().putString(k("mode", id), "off").commit()) done.run();
                        else dev.peanuts.ui.Toasts.makeText(a, a.getString(R.string.link_play_save_failed), Toast.LENGTH_LONG).show();
                    } else visit(a, g, done);
                }).setNegativeButton(a.getString(R.string.common_cancel), null).show();
    }

    private static void visit(MainActivity a, Game g, Runnable done) {
        String id = g.titleId;
        dev.peanuts.ui.Sheet.Body box = new dev.peanuts.ui.Sheet.Body(a);
        box.text(a.getString(R.string.link_play_intro));
        EditText addr = new EditText(a);
        addr.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        addr.setSingleLine(true);
        addr.setHint(a.getString(R.string.link_play_host_address_hint));
        addr.setText(get(a, "addr", id));
        box.group(addr);

        CheckBox inet = new CheckBox(a);
        inet.setText(a.getString(R.string.link_play_internet));
        inet.setChecked(internet(a, id));
        box.group(inet);
        box.note(a.getString(R.string.link_play_internet_note));
        EditText code = new EditText(a);
        code.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        code.setSingleLine(true);
        code.setTypeface(android.graphics.Typeface.MONOSPACE);
        code.setHint(a.getString(R.string.link_play_room_code_hint));
        code.setText(room(a, id));
        code.setEnabled(inet.isChecked());
        inet.setOnCheckedChangeListener((v, on) -> { code.setEnabled(on); code.setError(null); addr.setError(null); });
        box.group(code);
        box.note(a.getString(R.string.link_play_saved_note));
        AlertDialog d = Ui.sheet(a, a.getString(R.string.link_play_join_pc_host), box).setPositiveButton(a.getString(R.string.settings_mods_save), null).setNegativeButton(a.getString(R.string.common_cancel), null).create();
        d.setOnShowListener(ignored -> d.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String address = addr.getText().toString(), rawCode = code.getText().toString();
            String error = LinkPlayConfig.addressError(address, inet.isChecked());
            if (error != null) { addr.setError(error); addr.requestFocus(); return; }
            String normalizedCode = LinkPlayConfig.room(rawCode);
            if (inet.isChecked() && normalizedCode == null) {
                code.setError(a.getString(R.string.link_play_room_code_error)); code.requestFocus(); return;
            }
            boolean saved = p(a).edit().putString(k("addr", id), LinkPlayConfig.address(address))
                    .putString(k("room", id), normalizedCode != null ? normalizedCode : rawCode.trim())
                    .putBoolean(k("internet", id), inet.isChecked()).putString(k("mode", id), "visit").commit();
            if (!saved) { dev.peanuts.ui.Toasts.makeText(a, a.getString(R.string.link_play_save_failed), Toast.LENGTH_LONG).show(); return; }
            d.dismiss();
            done.run();
        }));
        d.show();
    }
}
