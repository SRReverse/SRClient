package mobi.sr.game.event;

/* JADX INFO: loaded from: classes3.dex */
public class SettingsEvent {
    private final Settings settings;
    private final Object value;

    public enum Settings {
        ACCELEROMETER,
        CAMERA_FLUCTUATION
    }

    public SettingsEvent(Settings settings, Object value) {
        this.settings = settings;
        this.value = value;
    }

    public Object getValue() {
        return this.value;
    }

    public Settings getSettings() {
        return this.settings;
    }

    public String toString() {
        return "SettingsEvent{value=" + this.value + ", settings=" + this.settings + '}';
    }
}
