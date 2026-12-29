package dev.peanuts.online;

/**
 * Every word Peanuts shows about online play on Nextendo Network, in one place (as LocalText is Peanuts Local's): Settings › Users' Online account row, the
 * question after Add a user, Nextendo's notice, the sign-in's page and its failure. The UI text rules hold for all of it (NextendoTextJvmTest): no dash or
 * separator glyph between values, no exclamation mark, no emoji, player words only. Plain Java.
 */
public final class NextendoText {
    private NextendoText() {}

    // ---- Display-boundary keys: NextendoTextUi maps these canonical English strings to string resources ----
    // Package-private: fragments (trailing/leading spaces) are not player-facing strings on their own.
    static final String
        CONNECTED_DEFAULT = "Nextendo, connected", CONNECTED_PREFIX = "Nextendo, ",
        CONNECTED_NOTE = " is connected to Nextendo", CONNECTED_NOTE_AS = " as ", CONNECTED_NOTE_DOT = ".",
        ON_NEXTENDO_LINE = " on Nextendo", FLAG_TITLE = "Your flag in games: ", PHONE_FLAG = "The phone's own (",
        PLAYED_HOURS = " hours", PLAYED_ONE_HOUR = "1 hour", PLAYED_UNDER_HOUR = "Under an hour",
        PLAYED_LAST = ", last played ", LAST_TODAY = "today", LAST_YESTERDAY = "yesterday",
        LAST_DAYS_AGO = " days ago", LAST_ON = "on ", FAIL_TITLE = " isn't connected yet",
        CONN_WAITING_PILL = "Not connected yet", CONN_CONNECTED_PILL = "Connected",
        CONN_PLAYING_PILL = "Playing online", CONN_NO_ANSWER_PILL = "No answer",
        CONN_WAITING_LINE = "Pick Online in the game's menu to connect.",
        CONN_CONNECTED_LINE = "Connected to Nextendo Network.",
        CONN_PLAYING_LINE = "Playing online on Nextendo Network.",
        CONN_NO_ANSWER_LINE = "Nextendo didn't answer. Check the internet connection, then try again in the game.",
        REACH_NO_NETWORK_PILL = "No internet connection", REACH_NO_ANSWER_PILL = "Nextendo isn't reachable",
        REACH_NO_NETWORK_LINE = "Online play needs an internet connection. Playing offline works.",
        REACH_NO_ANSWER_LINE = "Nextendo isn't reachable right now. Playing offline works.",
        ASK_TITLE = "Play online as ", ASK_TEXT = "Connect ",
        DISCONNECT_TITLE = "Disconnect ", DISCONNECT_TEXT_SINGLE = "The sign-in is removed from this device and ended at Nextendo. ",
        DISCONNECT_TEXT_SHARED = "The sign-in is removed from this device. Another user here plays with the same Nextendo account, so it stays signed in at Nextendo. ",
        SEND_TITLE = "Send a friend request to ", ACCEPT_TITLE = "Accept ", DECLINE_TITLE = "Decline ",
        UNBLOCK_TITLE = "Unblock ", FAVORITE_TITLE_ON = "Make ", FAVORITE_TITLE_OFF = "Remove ",
        REMOVE_TITLE = "Remove ", REMOVE_TEXT = " is no longer your friend on Nextendo, in every game. Either of you can send a new request later.",
        BLOCK_TITLE = "Block ", BLOCK_TEXT = "Blocking ends your friendship with ", YOUR_CODE = "Your friend code: ",
        PLAYING = "Playing", PLAYING_GAME = "Playing ", PLAYING_AS = "Playing as ", NO_ACCOUNT = " has no online account.",
        VERSION_REQUIRED = "Nextendo plays version ", VERSION_SAME = "Yours is the same.", VERSION_YOURS = "Yours is ",
        INTRO = "'s online mode plays on Nextendo Network, with players worldwide.",
        FLAG_HELP = "Shown next to ", PROFILE_FLAG_TITLE = "Show ", PROFILE_FLAG_DONE = "Your Nextendo profile shows ",
        FAIL_TIMEOUT = "The browser didn't answer within 5 minutes. Nothing changed.",
        FAIL_WAIT = "Nextendo asked Peanuts to wait a moment. Try again in a minute. Nothing changed.",
        FAIL_BUSY = "Another sign-in is still open. Finish it in the browser first.",
        FAIL_DENIED = "The sign-in didn't finish in the browser. Nothing changed.",
        FAIL_NO_GAME_TOKEN = "Signed in, but Nextendo gave no online pass yet. Try again in a moment.",
        FAIL_OTHER = "The sign-in didn't finish. Nothing changed. Check the internet connection and try again.",
        TROUBLE_NETWORK = "Nextendo didn't answer. Check the connection and try again.",
        TROUBLE_WAITING = "Nextendo asked Peanuts to wait a moment. Try again shortly.",
        TROUBLE_SIGNED_OUT = "The sign-in to Nextendo ran out. Sign in again under Users.",
        TROUBLE_LIST = "Nextendo didn't send the list.", TROUBLE_CHANGE = "Nextendo didn't take that change.",
        TROUBLE_CODE_UNKNOWN = "Nextendo knows no player with this friend code.",
        TROUBLE_OWN_CODE = "That's your own friend code.", TROUBLE_LIST_FULL = "A friend list is full at 300 friends.",
        SAY_OFF_TILE = "Off for this game", SAY_OFF_TITLE = "Off for this game",
        SAY_OFF_LINE = "Online play is off for this game.", SAY_OFF_ACTION = "Turn on", GAME_COMMON_TURN_ON = "Turn on",
        SAY_NO_VERSION = "Not in this version of Peanuts", SAY_CONNECT_TITLE = "Connect an online account",
        SAY_REFUSED_APP_SUSPENDED = "Nextendo turned this version of Peanuts away for now.",
        SAY_NOT_OFFERED_TITLE = "Not on Nextendo right now", SAY_NOT_OFFERED_LINE = "Nextendo doesn't offer online play for this game right now.",
        SAY_CATALOG_TITLE = "Checking Nextendo's game list", SAY_CATALOG_LINE = "Peanuts hasn't read Nextendo's list of games and versions yet. It does with an internet connection.",
        SAY_NEEDS_ANOTHER = "Needs another version", SAY_NEEDS_OTHER_LINE = "Nextendo plays another version of this game.",
        SAY_NEEDS_VERSION = "Needs version ", SAY_IMPORT_UPDATE = " Import the update, then build the game again.",
        SAY_BUILD_TITLE = "Build the game first", SAY_BUILD_LINE = "Peanuts doesn't know this game's build yet. Build it once, then it can go online.", SAY_BUILD_ACTION = "Build",
        SAY_TURNED_AWAY = "Turned away by Nextendo", SAY_BLOCKED_TITLE = "Peanuts is blocked on Nextendo",
        SAY_BLOCKED_LINE = "Allow it again under the account's apps.",
        SAY_EMAIL_TITLE = "Confirm your e-mail on Nextendo", SAY_EMAIL_LINE = "Nextendo needs a confirmed e-mail address before online play.",
        SAY_DISCORD_TITLE = "Nextendo needs your Discord linked", SAY_DISCORD_LINE = "Nextendo needs a linked Discord account before online play.",
        SAY_SUSPENDED_TITLE = "Account suspended on Nextendo", SAY_SUSPENDED_LINE = "Nextendo suspended ",
        SAY_CLOSED_TITLE = "Account closed on Nextendo", SAY_CLOSED_LINE = "'s Nextendo account is closed. Connect another one under Settings, Users.",
        SAY_UNKNOWN_LINE = "'s account anymore.", SAY_ELSEWHERE_TITLE = "Online on another device",
        SAY_ELSEWHERE_LINE = "'s Nextendo account plays online somewhere else right now. Here it works a few minutes after that game ends.",
        SAY_REFUSED_LINE = "'s account back from online play right now. nextendo.network says why.",
        SAY_PASS_TITLE = "Renewing the online pass", SAY_PASS_LINE = "'s online pass needs renewing. Peanuts renews it while it has internet, then the game can go online.",
        SAY_MODS_TITLE = "Off while mods or cheats are on", SAY_MODS_LINE = "Online play needs the game without mods and cheats.",
        SAY_MODS_ONE = " 1 is on.", SAY_MODS_MANY = " are on.", SAY_MODS_ACTION = "Mods & Cheats",
        SAY_EXPIRED_LINE = "'s sign-in to Nextendo ran out.",
        SAY_READY_TITLE = "Ready to play online", SAY_READY_AS = "Plays online as ", SAY_READY_LINE = " as ",
        SAY_READY_DOT = ".", SAY_READY = "Plays online";

    // ---- Settings › Users: the chosen user's Online account row ----
    public static final String ROW = "Online account";
    public static final String NOT_CONNECTED = "Nextendo, not connected. For games' own online modes.";
    public static final String PEANUTS_ONLINE = "Peanuts Online", NOT_CONNECTED_SHORT = "Nextendo, not connected";   // a phone: the user's Peanuts Online button
    public static final String NO_APPLICATION = "This version of Peanuts can't sign in to Nextendo.";
    public static final String CONNECT = "Connect", DISCONNECT = "Disconnect", SIGN_IN_AGAIN = "Sign in again";
    /** While the browser has the sign-in: the player's own way out of it */
    public static final String CANCEL = "Cancel", CANCEL_SPOKEN = "Cancel the sign-in";

    /** The row's line for a connected account: its Nextendo name (blank while not known yet) */
    public static String connected(String username) { return username == null || username.isEmpty() ? CONNECTED_DEFAULT : CONNECTED_PREFIX + username; }

    /** The row's line when the sign-in ran out (Nextendo.expired) */
    public static String expired(String username) { return connected(username) + ". The sign-in ran out."; }

    /** The row's second line for a refusal Nextendo gave the account or this application (Nextendo.refused); null for none */
    /** The button that opens nextendo.network (an account matter Peanuts cannot fix) */
    public static final String NEXTENDO = "Open nextendo.network";

    /** Whether the player fixes Nextendo's refusal on nextendo.network (the account page's NEXTENDO button) */
    public static boolean fixedOnNextendo(OnlineStatus.Reason r) {
        return r == OnlineStatus.Reason.APP_BLOCKED || r == OnlineStatus.Reason.EMAIL_NOT_VERIFIED || r == OnlineStatus.Reason.DISCORD_NOT_LINKED
                || r == OnlineStatus.Reason.ACCOUNT_SUSPENDED || r == OnlineStatus.Reason.ACCOUNT_REFUSED;
    }

    public static String refused(OnlineStatus.Reason r) {
        if (r == null) return null;
        switch (r) {
            case APP_SUSPENDED: return SAY_REFUSED_APP_SUSPENDED;
            case APP_BLOCKED: return "This Nextendo account blocked Peanuts. Allow it again under the account's apps on nextendo.network.";
            case EMAIL_NOT_VERIFIED: return "Nextendo needs a confirmed e-mail address. Confirm it on nextendo.network.";
            case DISCORD_NOT_LINKED: return "Nextendo needs a linked Discord account. Link it on nextendo.network.";
            case ACCOUNT_SUSPENDED: return "Nextendo suspended this account. nextendo.network says more.";
            case ACCOUNT_CLOSED: return "This Nextendo account is closed. Connect another one.";
            case ACCOUNT_UNKNOWN: return "Nextendo doesn't know this account anymore. Sign in again.";
            case ONLINE_ELSEWHERE: return "This Nextendo account plays online on another device right now. Here it works a few minutes after that game ends.";
            case ACCOUNT_REFUSED: return "Nextendo holds this account back from online play right now. nextendo.network says why.";
            default: return null;
        }
    }

    /** The connected row opens the account's page */
    public static final String OPEN_ACCOUNT = "Opens the account's page";

    // ---- The account's page (Settings › Users › a connected user's Online account) ----
    public static String accountOf(String name) { return "Nextendo account of " + name; }
    public static final String READY_STATE = "Ready for online play", STATE_HELD = "Held back by Nextendo", FLAG_NONE_SHORT = "None yet";
    public static final String ACCOUNT = "Account", NEXTENDO_NAME = "Nextendo name", FRIEND_CODE = "Friend code";
    public static final String ONLINE_PLAY = "Online play", GAMES = "Games that play online", GAMES_NONE = "None in the library";
    public static final String FRIENDS_AND_ACTIVITY = "Friends and activity", FRIENDS = "Friends", SHOW_PLAYING = "Show friends what I play", PLAY_HISTORY = "Play history";
    public static final String CHANGE_FLAG = "Change flag", PHONE_OWN = "Use the phone's own";
    public static String flagHelp(String name) { return FLAG_HELP + name + "'s name in online matches. Pick any country, or keep the phone's own."; }
    public static String onNextendoLine(String account) { return (account == null || account.isEmpty() ? CONN_CONNECTED_PILL : account) + ON_NEXTENDO_LINE; }
    public static String disconnectTitle(String account, String name) { return DISCONNECT_TITLE + (account == null || account.isEmpty() ? "Nextendo" : account) + " from " + name + "?"; }
    public static String disconnectText(String name, boolean shared) {
        return shared ? DISCONNECT_TEXT_SHARED
                        + name + " plays offline until you connect again."
                      : DISCONNECT_TEXT_SINGLE + name + " plays offline until you connect again. The Nextendo account itself stays as it is.";
    }

    /** TalkBack: the row in one sentence */
    public static String rowSpoken(String line, String action) { return ROW + ". " + line + (action == null ? "" : ". " + action); }

    // ---- After Add a user, once ----
    public static String askTitle(String name) { return ASK_TITLE + name + "?"; }
    public static String askText(String name) {
        return ASK_TEXT + name + "'s Nextendo account to play games' own online modes, like worldwide races. The sign-in opens in the browser.";
    }
    public static final String ASK_SMALL = "Local play with friends needs no account. You can connect later under Users.";
    public static final String LATER = "Later";
    // ---- Friends (the account's page › Friends) ----
    public static final String FRIENDS_REQUESTS = "Friend requests", FRIENDS_SENT = "Waiting for an answer", FRIENDS_BLOCKED = "Blocked";
    public static final String ADD_FRIEND = "Add a friend", SEND_REQUEST = "Send request", ACCEPT = "Accept", DECLINE = "Decline", UNBLOCK = "Unblock";
    public static final String FAVORITE = "Favorite", MAKE_FAVORITE = "Make a favorite", NOT_FAVORITE = "No longer a favorite", REMOVE_FRIEND = "Remove friend", BLOCK = "Block";
    public static final String WANTS_TO_BE_FRIENDS = "Wants to be friends", WAITING_FOR_ANSWER = "Hasn't answered yet", ONLINE_NOW = "Online", OFFLINE_NOW = "Offline";
    public static String playing(String game) { return game == null || game.isEmpty() ? "Playing" : "Playing " + game; }
    public static String yourCode(String code) { return "Your friend code: " + code; }
    public static final String NO_FRIENDS = "No friends on Nextendo yet. Add one with their friend code.";
    public static final String LIST_CUT = "Nextendo sent more than 300. These are the first 300.";
    public static final String FRIEND_CODE_HINT = "SW-1234-5678-9012";
    public static final String FRIEND_CODE_LINE = "Your friend's code is on their account page in Peanuts, or on nextendo.network.";
    public static final String CODE_FORM = "A friend code has two letters and twelve digits, like SW-1234-5678-9012.";
    public static String sendTitle(String code) { return SEND_TITLE + code + "?"; }
    public static String acceptTitle(String name) { return ACCEPT_TITLE + name + " as a friend?"; }
    public static String declineTitle(String name) { return DECLINE_TITLE + name + "'s request?"; }
    public static String unblockTitle(String name) { return UNBLOCK_TITLE + name + "?"; }
    public static String favoriteTitle(String name, boolean on) { return on ? FAVORITE_TITLE_ON + name + " a favorite?" : FAVORITE_TITLE_OFF + name + " from your favorites?"; }
    public static String removeTitle(String name) { return REMOVE_TITLE + name + " as a friend?"; }
    public static String removeText(String name) { return name + REMOVE_TEXT; }
    public static String blockTitle(String name) { return BLOCK_TITLE + name + "?"; }
    public static String blockText(String name) { return BLOCK_TEXT + name + " and moves them to Blocked. You can unblock them there."; }
    public static final String NEEDS_SIGN_IN = "This needs one more sign-in";
    public static final String SIGN_IN_RAN_OUT = "The sign-in to Nextendo ran out. Sign in again to see this.";
    public static final String NOT_KEPT = "Peanuts couldn't keep that. Try again.";
    public static final String NEEDS_SIGN_IN_TEXT = "This sign-in is from before Peanuts showed friends and play history. Sign in once more and allow them on Nextendo's page.";

    // ---- A new flag, on Nextendo's profile too (the profil scope) ----
    public static String profileFlagTitle(String country) { return PROFILE_FLAG_TITLE + country + " on your Nextendo profile too?"; }
    public static final String PROFILE_FLAG_LINE = "Other players see your profile's flag on nextendo.network. Not now keeps the one it shows.";
    public static final String SHOW_ON_NEXTENDO = "Show on Nextendo";
    public static String profileFlagDone(String country) { return PROFILE_FLAG_DONE + country + " now."; }

    // ---- A game's page: the friends who play it now ----
    public static final String FRIENDS_PLAYING = "Friends playing now", PLAYING_NOW = "Playing now";
    public static final String NO_FRIENDS_PLAYING = "None of your friends plays this game right now.";

    // ---- Play history (the account's page › Play history) ----
    public static final String NO_HISTORY = "Nextendo has no games in this account's play history yet.";
    /** A game's line: the hours played, then when last (lastPlayed's words, or null when Nextendo did not say) */
    public static String playedLine(long seconds, String when) {
        long h = seconds / 3600;
        String hours = h < 1 ? PLAYED_UNDER_HOUR : h == 1 ? PLAYED_ONE_HOUR : h + PLAYED_HOURS;
        return when == null ? hours : hours + PLAYED_LAST + when;
    }
    /** When a game was last played: days ago (0 today), and the date for a week and longer (the phone's own form of it) */
    public static String lastPlayed(long days, String date) { return days <= 0 ? LAST_TODAY : days == 1 ? LAST_YESTERDAY : days < 7 ? days + LAST_DAYS_AGO : LAST_ON + date; }

    /** trouble's kinds: a list that did not load, a change the player asked for, a friend request */
    static final int KIND_LIST = 0, KIND_CHANGE = 1, KIND_REQUEST = 2;

    /**
     * Why a friends or profile call did not go through, in the player's words: outcome is NextendoAccount.Outcome's name (this class compiles alone for its
     * test), code the answer's HTTP status, kind one of KIND_LIST, KIND_CHANGE, KIND_REQUEST
     */
    static String trouble(String outcome, int code, int kind) {
        switch (outcome) {
            case "NETWORK": case "UNAVAILABLE": return TROUBLE_NETWORK;
            case "WAITING": return TROUBLE_WAITING;
            case "NOT_GRANTED": return NEEDS_SIGN_IN;
            case "SIGNED_OUT": case "SIGN_IN_AGAIN": return TROUBLE_SIGNED_OUT;
            case "APP_SUSPENDED": return SAY_REFUSED_APP_SUSPENDED;
            default:
                if (kind == KIND_REQUEST && code == 404) return TROUBLE_CODE_UNKNOWN;
                if (kind == KIND_REQUEST && code == 400) return TROUBLE_OWN_CODE;
                if (kind == KIND_REQUEST && code == 409) return TROUBLE_LIST_FULL;
                return kind == KIND_LIST ? TROUBLE_LIST : TROUBLE_CHANGE;
        }
    }

    /** A switch's state, as TalkBack says it */
    public static final String ON = "On", OFF = "Off";

    // ---- Nextendo's notice, once on this device before the first sign-in (Nextendo.CONSENT in the text rules) ----
    public static final String NOTICE_TITLE = "Online play with Nextendo";
    public static final String NOTICE_SUBTITLE = "Shown once on this device";
    public static final String[] NOTICE = {
        "Online play connects a game to Nextendo Network (nextendo.network), an independent community service. It is not part of Peanuts Native or Nintendo.",
        "Nextendo gets your Nextendo account, the game and its version, and your internet address.",
        "In a match, the other players' consoles and phones connect to yours directly and see your name and internet address.",
        "Your friends on Nextendo see which game you play only after you turn on Show friends what I play, on your Online account in Settings › Users.",
        "Nextendo's own rules and privacy policy apply there. Only games tested for online play go online, and only without mods and cheats.",
        "You sign in on nextendo.network. Peanuts never asks for your password.",
    };
    public static final String NOT_NOW = "Not now", CONTINUE = "Continue";

    // ---- After the sign-in ----
    /** The note after a sign-in that finished, over the account page it opens */
    public static String connectedNote(String name, String username) {
        return name + CONNECTED_NOTE + (username == null || username.isEmpty() ? CONNECTED_NOTE_DOT : CONNECTED_NOTE_AS + username + CONNECTED_NOTE_DOT);
    }
    public static String flagTitle(String country) { return FLAG_TITLE + country; }
    public static final String FLAG_NONE = "Your flag in games: none yet";
    public static final String CHANGE = "Change";
    public static final String TESTED = "Tested", NOT_TESTED = "Not tested yet";

    // ---- The flag picker ----
    public static final String FLAG_PICK = "Your flag in games";
    public static String phoneFlag(String country) { return country == null ? PHONE_OWN : PHONE_FLAG + country + ")"; }

    // ---- When the sign-in did not finish ----
    public static String failTitle(String name) { return name + FAIL_TITLE; }
    public static final String TRY_AGAIN = "Try again", BACK = "Back";

    /**
     * The failure's line from Nextendo.signIn's answer (its own words go to the log; these are the player's): the browser's sign-in turned down or not
     * matching, no answer in time, signed in without a game pass (with Nextendo's reason when it gave one), another sign-in open, Nextendo's request to
     * wait, no application in this build, or no connection. Nothing changed in each case but the game pass one
     */
    public static String failLine(String why) {
        String w = why == null ? "" : why;
        if (w.equals("timeout")) return FAIL_TIMEOUT;
        if (w.startsWith("no_game_token")) {
            String line = null;
            try { line = refused(OnlineStatus.Reason.valueOf(w.substring(w.indexOf(':') + 1))); } catch (IllegalArgumentException e) { /* no reason of Nextendo's */ }
            return line != null ? line : FAIL_NO_GAME_TOKEN;
        }
        if (w.equals("wait")) return FAIL_WAIT;
        if (w.equals("busy")) return FAIL_BUSY;
        if (w.equals("denied") || w.equals("mismatch") || w.equals("no_tokens")) return FAIL_DENIED;
        if (w.equals("no_application")) return NO_APPLICATION;
        return FAIL_OTHER;
    }

    // ---- A game's page: Peanuts Online's tile and area (online play with Nextendo is one of its sections), and the quick menu's card ----
    public static final String SECTION = "Online play with Nextendo";
    public static final String SWITCH = "Online play";
    public static final String SWITCH_LINE = "The game's own online menu plays on Nextendo, with players worldwide. Off: this game stays offline.";
    /** The tile while the page reads the game's version for the first time (the area shows a ring) */
    public static final String READING_VERSION = "Checking the game's version";
    public static String playingAs(String name) { return PLAYING_AS + name; }
    public static String playingLine(String account) { return "Nextendo account " + account + ". Who plays is chosen on Home."; }
    public static String noAccount(String name) { return name + NO_ACCOUNT; }
    public static String version(String required, String installed) {
        if (installed == null) return VERSION_REQUIRED + required + ".";
        return VERSION_REQUIRED + required + ". " + (required.equals(installed) ? VERSION_SAME : VERSION_YOURS + installed + ".");
    }
    public static final String VERSION = "Game version";
    public static String intro(String game) { return game + INTRO; }

    // ---- The quick menu's Online card (Players tab) ----
    public static final String CARD_ON = "Online with Nextendo";
    public static final String CARD_OFF = "Online play is off for this start";
    public static String cardAccount(String account) { return account == null || account.isEmpty() ? "Playing with your Nextendo account" : PLAYING_AS + account; }
    public static String cardFlag(String country) { return country == null ? "No flag beside your name" : country + "'s flag beside your name"; }
    public static final String RESTART = "Restart online";
    public static final String RESTART_LINE = "Online works now. Restart the game to go online: progress since the last save is lost.";
    public static final String SIGN_IN_FIRST = "Sign in under Settings, Users, then come back and restart the game.";

    /** How the running game's connection to Nextendo stands: a pill's word and one line */
    public enum Connection {
        WAITING(CONN_WAITING_PILL, CONN_WAITING_LINE),
        CONNECTED(CONN_CONNECTED_PILL, CONN_CONNECTED_LINE),
        PLAYING(CONN_PLAYING_PILL, CONN_PLAYING_LINE),
        NO_ANSWER(CONN_NO_ANSWER_PILL, CONN_NO_ANSWER_LINE);
        public final String pill, line;
        Connection(String pill, String line) { this.pill = pill; this.line = line; }
    }

    /**
     * The host's counters (Bridge.onlineState: "tls_ok N tls_failed N connect_failed N session 0|1"; "" without a host) as the connection: the game's online
     * play open is playing online, one finished handshake is connected
     */
    public static Connection connection(String state) {
        if (playingOnline(state)) return Connection.PLAYING;
        int ok = count(state, "tls_ok"), failed = count(state, "tls_failed") + count(state, "connect_failed");
        return ok > 0 ? Connection.CONNECTED : failed > 0 ? Connection.NO_ANSWER : Connection.WAITING;
    }

    /** Whether the game has its online play open now (the host's "session 1") */
    public static boolean playingOnline(String state) { return count(state, "session") > 0; }

    /** Whether the game is in its online play now: in its online menus (a connection to Nextendo open, "tls_open N") or in an online session */
    public static boolean onlineNow(String state) { return count(state, "tls_open") > 0 || playingOnline(state); }

    /**
     * The players the game met online (Bridge.onlinePlayers: a name a line) as plain names: control and format marks out, line breaks out, blank-looking
     * spaces as spaces, trimmed, at most 32 characters; empty and repeated ones left out, at most 12
     */
    public static java.util.List<String> players(String lines) {
        java.util.List<String> out = new java.util.ArrayList<>();
        if (lines == null) return out;
        for (String l : lines.split("\n")) {
            StringBuilder b = new StringBuilder();
            for (int i = 0; i < l.length(); ) {
                int cp = l.codePointAt(i), t = Character.getType(cp);
                i += Character.charCount(cp);
                if (t == Character.CONTROL || t == Character.FORMAT || t == Character.UNASSIGNED || t == Character.PRIVATE_USE || t == Character.SURROGATE
                        || t == Character.LINE_SEPARATOR || t == Character.PARAGRAPH_SEPARATOR) continue;
                if (t == Character.SPACE_SEPARATOR || cp == 0x115F || cp == 0x1160 || cp == 0x2800 || cp == 0x3164 || cp == 0xFFA0) b.append(' ');
                else b.appendCodePoint(cp);
            }
            String n = b.toString().trim();
            if (n.codePointCount(0, n.length()) > 32) n = n.substring(0, n.offsetByCodePoints(0, 32)).trim();
            if (!n.isEmpty() && !out.contains(n) && out.size() < 12) out.add(n);
        }
        return out;
    }
    private static int count(String state, String key) {
        if (state == null) return 0;
        String[] w = state.trim().split("\\s+");
        for (int i = 0; i + 1 < w.length; i++) if (w[i].equals(key)) try { return Math.max(0, Integer.parseInt(w[i + 1])); } catch (NumberFormatException e) { return 0; }
        return 0;
    }

    /** Whether online play can reach Nextendo now: the words for a ready state when it cannot (the Online account page, a game's page, the Players tab) */
    public enum Reach {
        OK(READY_STATE, null),
        NO_NETWORK(REACH_NO_NETWORK_PILL, REACH_NO_NETWORK_LINE),
        NO_ANSWER(REACH_NO_ANSWER_PILL, REACH_NO_ANSWER_LINE);
        public final String pill, line;
        Reach(String pill, String line) { this.pill = pill; this.line = line; }
    }

    /** How long a request without an answer keeps "not reachable": a page laid again meanwhile still says it (its own request renews it), and it never sticks */
    public static final long NO_ANSWER_MS = 5 * 60_000;

    /** network: the device has one (ConnectivityManager); unansweredAt: when the last Nextendo request got no answer (0: it got one); now: the same clock */
    public static Reach reach(boolean network, long unansweredAt, long now) {
        if (!network) return Reach.NO_NETWORK;
        return unansweredAt > 0 && now >= unansweredAt && now - unansweredAt < NO_ANSWER_MS ? Reach.NO_ANSWER : Reach.OK;
    }

    /** say's mods when some are on and how many is not known (a start's own mods value) */
    public static final int SOME = Integer.MAX_VALUE;

    /** The way out of a reason: what its button does */
    public enum Way { NONE, CONNECT, SIGN_IN_AGAIN, BUILD, MODS, NEXTENDO, TURN_ON }

    /** What a game's online state says: the tile's short line, the page's one calm sentence, and its way out (a button's words, or null) */
    public static final class Say {
        public final String tile, sentence, action;
        public final Way way;
        Say(String tile, String sentence, Way way, String action) { this.tile = tile; this.sentence = sentence; this.way = way; this.action = action; }
    }

    /**
     * The state in the player's words, in the order a player fixes things (OnlineRun's): turned off for the game, Nextendo's reason (null: available), then
     * the mods. user: who plays (Settings › Users' name); account: their Nextendo name (null or blank: not known); expired: their sign-in ran out; mods: how
     * many mods and cheats are on (0: none, below 0: not known yet); required and installed: the versions (null: not known). reach: whether Nextendo can be
     * reached now; it changes only the ready state (every other reason holds without a network too)
     */
    public static Say say(Reach reach, boolean turnedOff, OnlineStatus.Reason reason, int mods, boolean expired, String user, String account, String required, String installed) {
        if (turnedOff) return new Say(SAY_OFF_TILE, SAY_OFF_LINE, Way.TURN_ON, SAY_OFF_ACTION);
        if (reason != null && reason != OnlineStatus.Reason.AVAILABLE) switch (reason) {
            case NO_APPLICATION: return new Say(SAY_NO_VERSION, NO_APPLICATION, Way.NONE, null);
            case SIGNED_OUT:
                return expired ? new Say(SIGN_IN_AGAIN, user + SAY_EXPIRED_LINE, Way.SIGN_IN_AGAIN, SIGN_IN_AGAIN)
                               : new Say(SAY_CONNECT_TITLE, noAccount(user), Way.CONNECT, CONNECT);
            case NOT_VERIFIED: return new Say(SAY_NOT_OFFERED_TITLE, SAY_NOT_OFFERED_LINE, Way.NONE, null);
            case CATALOG_UNKNOWN: return new Say(SAY_CATALOG_TITLE, SAY_CATALOG_LINE, Way.NONE, null);
            case NEEDS_UPDATE:
                return new Say(required == null ? SAY_NEEDS_ANOTHER : SAY_NEEDS_VERSION + required,
                        (required == null ? SAY_NEEDS_OTHER_LINE : version(required, installed)) + SAY_IMPORT_UPDATE,
                        Way.BUILD, SAY_BUILD_ACTION);
            case BUILD_UNKNOWN: return new Say(SAY_BUILD_TITLE, SAY_BUILD_LINE, Way.BUILD, SAY_BUILD_ACTION);
            case APP_SUSPENDED: return new Say(SAY_TURNED_AWAY, refused(reason), Way.NONE, null);
            case APP_BLOCKED: return new Say(SAY_BLOCKED_TITLE, user + "'s Nextendo account blocked Peanuts. " + SAY_BLOCKED_LINE, Way.NEXTENDO, NEXTENDO);
            case EMAIL_NOT_VERIFIED: return new Say(SAY_EMAIL_TITLE, SAY_EMAIL_LINE, Way.NEXTENDO, NEXTENDO);
            case DISCORD_NOT_LINKED: return new Say(SAY_DISCORD_TITLE, SAY_DISCORD_LINE, Way.NEXTENDO, NEXTENDO);
            case ACCOUNT_SUSPENDED: return new Say(SAY_SUSPENDED_TITLE, SAY_SUSPENDED_LINE + user + "'s account. nextendo.network says more.", Way.NEXTENDO, NEXTENDO);
            case ACCOUNT_CLOSED: return new Say(SAY_CLOSED_TITLE, user + SAY_CLOSED_LINE, Way.NONE, null);
            case ACCOUNT_UNKNOWN: return new Say(SIGN_IN_AGAIN, "Nextendo doesn't know " + user + SAY_UNKNOWN_LINE, Way.SIGN_IN_AGAIN, SIGN_IN_AGAIN);
            case ONLINE_ELSEWHERE: return new Say("Online on another device", user + "'s Nextendo account plays online somewhere else right now. Here it works a few minutes after that game ends.", Way.NONE, null);
            case ACCOUNT_REFUSED: return new Say(STATE_HELD, "Nextendo holds " + user + SAY_REFUSED_LINE, Way.NEXTENDO, NEXTENDO);
            case NO_GAME_TOKEN: return new Say(SAY_PASS_TITLE, user + SAY_PASS_LINE, Way.NONE, null);
            default: break;
        }
        if (mods > 0) return new Say(SAY_MODS_TITLE,
                SAY_MODS_LINE + (mods == SOME ? "" : mods == 1 ? SAY_MODS_ONE : " " + mods + SAY_MODS_MANY), Way.MODS, SAY_MODS_ACTION);
        if (reach != Reach.OK) return new Say(reach.pill, reach.line, Way.NONE, null);
        boolean named = account != null && !account.isEmpty();
        return new Say(named ? SAY_READY_AS + account : SAY_READY, SAY_READY_TITLE + (named ? SAY_READY_LINE + account : "") + SAY_READY_DOT, Way.NONE, null);
    }
}
