package dev.peanuts.app;

import android.app.Activity;
import android.text.InputType;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.Toast;

import java.util.List;

/**
 * Settings › Users: the console's users (Users) as a list; tap one to rename it, make it the user games start with, or remove it; Add user makes a new one.
 * A game that keeps a save per user (Super Mario Bros. Wonder's save files) offers them in its user selector (UserPicker), each with a save of its own.
 */
final class UsersUi {
    private UsersUi() {}

    /** The row's value: how many users and who games start with */
    static String summary(Activity a) {
        List<Users.User> l = Users.list(a); String def = Users.defaultUid(a);
        String name = l.get(0).name; for (Users.User u : l) if (u.uid.equals(def)) name = u.name;
        return l.size() == 1 ? name : a.getString(R.string.users_ui_summary, l.size(), name);
    }

    static void dialog(Activity a, Runnable changed) {
        List<Users.User> l = Users.list(a); String def = Users.defaultUid(a);
        String[] items = new String[l.size()];
        for (int i = 0; i < l.size(); i++) items[i] = l.get(i).uid.equals(def) ? a.getString(R.string.users_ui_item_default, l.get(i).name) : l.get(i).name;
        dev.peanuts.ui.Sheet b = new dev.peanuts.ui.Sheet(a);
        b.setTitle(a.getString(R.string.home_users)).setItems(items, (d, w) -> user(a, l.get(w), changed)).setNegativeButton(a.getString(R.string.game_sheet_close), null);
        if (l.size() < Users.MAX) b.setPositiveButton(a.getString(R.string.users_ui_add_user), (d, w) -> name(a, a.getString(R.string.users_ui_add_user), "", n -> { Users.add(a, n); changed.run(); dialog(a, changed); }));
        b.show();
    }

    private static void user(Activity a, Users.User u, Runnable changed) {
        boolean first = u.uid.equals(Users.FIRST), isDef = u.uid.equals(Users.defaultUid(a));
        String[] items = first ? new String[] {a.getString(R.string.local_rename), a.getString(R.string.users_ui_games_start_with)} : new String[] {a.getString(R.string.local_rename), a.getString(R.string.users_ui_games_start_with), a.getString(R.string.cheats_remove)};
        new dev.peanuts.ui.Sheet(a).setTitle(u.name).setItems(items, (d, w) -> {
            if (w == 0) name(a, a.getString(R.string.local_rename), u.name, n -> { Users.rename(a, u.uid, n); changed.run(); dialog(a, changed); });
            else if (w == 1) { if (!isDef) Users.setDefault(a, u.uid); changed.run(); dialog(a, changed); }
            else Ui.confirmDanger(a, a.getString(R.string.amiibo_remove_ask, u.name), "Games no longer offer this user. Its saves stay on the phone (each game's save folder with _user_" + u.uid.substring(0, 8)
                    + "… at the end), and come back if the user is added again with the same ID, which a new user never has.", a.getString(R.string.cheats_remove), () -> { Users.remove(a, u.uid); changed.run(); dialog(a, changed); });
        }).setNegativeButton(a.getString(R.string.common_back), (d, w) -> dialog(a, changed)).show();
    }

    private static void name(Activity a, String title, String initial, java.util.function.Consumer<String> done) {
        EditText f = new EditText(a);
        f.setSingleLine(true); f.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_WORDS);
        f.setText(initial); f.setSelection(f.getText().length()); f.setHint(a.getString(R.string.touch_colors_name));
        FrameLayout box = new FrameLayout(a);
        box.addView(f);
        new dev.peanuts.ui.Sheet(a).setTitle(title).setView(box).setPositiveButton(a.getString(R.string.common_ok), (d, w) -> {
            String n = Users.clean(f.getText().toString());
            if (n.isEmpty()) { dev.peanuts.ui.Toasts.makeText(a, a.getString(R.string.users_ui_needs_name), Toast.LENGTH_SHORT).show(); return; }
            done.accept(n);
        }).setNegativeButton(a.getString(R.string.common_cancel), null).show();
    }
}
