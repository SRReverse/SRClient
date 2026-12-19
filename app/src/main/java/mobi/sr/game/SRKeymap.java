package mobi.sr.game;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.utils.I18NBundle;
import java.util.HashMap;
import java.util.Map;

/* JADX INFO: loaded from: classes3.dex */
public class SRKeymap {
    public static final String ACTION_ACCELERATE = "K_ACTION_ACCELERATE";
    public static final String ACTION_BRAKE = "K_ACTION_BRAKE";
    public static final String ACTION_CLUTCH = "K_ACTION_CLUTCH";
    public static final String ACTION_GEAR_SHIFT_DWON = "K_ACTION_GEAR_SHIFT_DOWN";
    public static final String ACTION_GEAR_SHIFT_UP = "K_ACTION_GEAR_SHIFT_UP";
    public static final String ACTION_LOAD_TUTORIAL = "K_LOAD_TUTORIAL";
    public static final String ACTION_REFRESH_TUTORIAL = "K_REFRESH_TUTORIAL";
    public static final String ACTION_SAVE_TUTORIAL = "K_SAVE_TUTORIAL";
    public static final String ACTION_SEND_TEST_MESSAGE = "K_SEND";
    public static final String ACTION_SHOW_CHALLENGE_SCREEN = "K_ACTION_SHOW_CHALLENGE_SCREEN";
    public static final String ACTION_SHOW_LVLUP_WIDGET = "K_SHOW_LVLUP";
    public static final String ACTION_SHOW_ONLINE_RACE_SCREEN = "K_ACTION_SHOW_ONLINE_RACE_SCREEN";
    public static final String ACTION_SHOW_PAINT_SCREEN = "K_ACTION_SHOW_PAINT_SCREEN";
    public static final String ACTION_SHOW_TEST_RACE_SCREEN = "K_ACTION_SHOW_TEST_RACE_SCREEN";
    public static final String ACTION_SHOW_TUTORIAL = "K_ACTION_SHOW_TUTORIAL";
    public static final String ACTION_SHOW_TUTORIAL_EDITOR = "K_ACTION_SHOW_TUTORIAL_EDITOR";
    public static final String ACTION_SWITCH_TUTORIAL_EDITOR_MODE = "K_SWITCH_TUTORIAL_EDITOR_MODE";
    public static final String ACTION_TAKE_SCREENSHOT = "K_SCREENSHOT";
    public static final int[] ALLOWED_MODES = {57, 58, 129, 130, 59, 60};
    private static final SRKeymap instance = new SRKeymap();
    private Map<String, Keystroke> keystrokes = new HashMap();

    public static SRKeymap getInstance() {
        return instance;
    }

    public void load(Preferences preferences, I18NBundle defaults) {
        this.keystrokes.clear();
        loadKeystroke(preferences, defaults, ACTION_ACCELERATE);
        loadKeystroke(preferences, defaults, ACTION_BRAKE);
        loadKeystroke(preferences, defaults, ACTION_GEAR_SHIFT_UP);
        loadKeystroke(preferences, defaults, ACTION_GEAR_SHIFT_DWON);
        loadKeystroke(preferences, defaults, ACTION_CLUTCH);
        loadKeystroke(preferences, defaults, ACTION_SHOW_TUTORIAL);
        loadKeystroke(preferences, defaults, ACTION_SHOW_TUTORIAL_EDITOR);
        loadKeystroke(preferences, defaults, ACTION_SWITCH_TUTORIAL_EDITOR_MODE);
        loadKeystroke(preferences, defaults, ACTION_SAVE_TUTORIAL);
        loadKeystroke(preferences, defaults, ACTION_LOAD_TUTORIAL);
        loadKeystroke(preferences, defaults, ACTION_REFRESH_TUTORIAL);
        loadKeystroke(preferences, defaults, ACTION_SHOW_PAINT_SCREEN);
        loadKeystroke(preferences, defaults, ACTION_SHOW_TEST_RACE_SCREEN);
        loadKeystroke(preferences, defaults, ACTION_SHOW_CHALLENGE_SCREEN);
        loadKeystroke(preferences, defaults, ACTION_SHOW_ONLINE_RACE_SCREEN);
        loadKeystroke(preferences, defaults, ACTION_SEND_TEST_MESSAGE);
        loadKeystroke(preferences, defaults, ACTION_TAKE_SCREENSHOT);
        loadKeystroke(preferences, defaults, ACTION_SHOW_LVLUP_WIDGET);
    }

    public void save(Preferences preferences) {
        if (preferences != null) {
            for (Map.Entry<String, Keystroke> entry : this.keystrokes.entrySet()) {
                preferences.putString(entry.getKey(), entry.getValue().toString());
            }
            preferences.flush();
        }
    }

    public Keystroke getKeystroke(String action) {
        return this.keystrokes.get(action);
    }

    public void bindKeystroke(String action, Keystroke keystroke) {
        if (this.keystrokes.containsKey(action)) {
            this.keystrokes.put(action, keystroke);
        }
    }

    public boolean isPressed(Keystroke keystroke) {
        if (keystroke == null || keystroke.key <= 0) {
            return false;
        }
        return ((keystroke.getMode() <= 0 && !isModePressed()) || Gdx.input.isKeyPressed(keystroke.mode)) && Gdx.input.isKeyPressed(keystroke.key);
    }

    public boolean isPressed(String action) {
        return isPressed(getKeystroke(action));
    }

    private void loadKeystroke(Preferences preferences, I18NBundle defaults, String action) {
        this.keystrokes.put(action, Keystroke.valueOf((preferences == null || !preferences.contains(action)) ? defaults.get(action) : preferences.getString(action)));
    }

    private boolean isModePressed() {
        for (int mode : ALLOWED_MODES) {
            if (Gdx.input.isKeyPressed(mode)) {
                return true;
            }
        }
        return false;
    }

    public static class Keystroke {
        public static final String DIVIDER = "+";
        private int key;
        private int mode;

        public Keystroke(int key, int mode) {
            this.key = key;
            for (int m : SRKeymap.ALLOWED_MODES) {
                if (m == mode) {
                    this.mode = mode;
                }
            }
        }

        public static Keystroke valueOf(String keystroke) {
            int key;
            if (keystroke == null || keystroke.isEmpty()) {
                return null;
            }
            String[] tokens = keystroke.split("\\+");
            int mode = 0;
            if (tokens.length > 1) {
                mode = Input.Keys.valueOf(tokens[0]);
                key = Input.Keys.valueOf(tokens[1]);
            } else {
                key = Input.Keys.valueOf(tokens[0]);
            }
            return new Keystroke(key, mode);
        }

        public int getKey() {
            return this.key;
        }

        public int getMode() {
            return this.mode;
        }

        public String toString() {
            return (this.mode > 0 ? Input.Keys.toString(this.mode) + DIVIDER : "") + (this.key > 0 ? Input.Keys.toString(this.key) : "");
        }
    }
}
