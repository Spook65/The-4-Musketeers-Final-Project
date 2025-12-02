package FinalProject.Managers;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.Input;

import java.util.HashMap;
import java.util.Map;


public class KeybindManager {

    public static final String MOVE_UP      = "MOVE_UP";
    public static final String MOVE_DOWN    = "MOVE_DOWN";
    public static final String MOVE_LEFT    = "MOVE_LEFT";
    public static final String MOVE_RIGHT   = "MOVE_RIGHT";
    public static final String INTERACT     = "INTERACT";
    public static final String INVENTORY    = "INVENTORY";
    public static final String PAUSE        = "PAUSE";
    public static final String STATS        = "STATS";

    private static final String PREFS_NAME = "keybinds";
    private static Preferences prefs;
    private static Map<String, Integer> bindings;

    private KeybindManager() {}

    private static void init() {
        if (bindings != null) return;

        prefs = Gdx.app.getPreferences(PREFS_NAME);
        bindings = new HashMap<>();

        loadOrDefault(MOVE_UP,    Input.Keys.W);
        loadOrDefault(MOVE_DOWN,  Input.Keys.S);
        loadOrDefault(MOVE_LEFT,  Input.Keys.A);
        loadOrDefault(MOVE_RIGHT, Input.Keys.D);
        loadOrDefault(INTERACT,   Input.Keys.E);
        loadOrDefault(INVENTORY,  Input.Keys.I);
        loadOrDefault(PAUSE,      Input.Keys.ESCAPE);
        loadOrDefault(STATS,      Input.Keys.C);
    }

    private static void loadOrDefault(String action, int defaultKey) {
        int key = prefs.getInteger(action, defaultKey);
        bindings.put(action, key);
    }

    public static int getKey(String action) {
        init();
        Integer key = bindings.get(action);
        if (key == null) {
            return Input.Keys.UNKNOWN;
        }
        return key;
    }

    public static void setKey(String action, int keycode) {
        init();
        bindings.put(action, keycode);
        prefs.putInteger(action, keycode);
        prefs.flush();
    }

    public static Map<String, Integer> getAllBindings() {
        init();
        return new HashMap<>(bindings);
    }
}
