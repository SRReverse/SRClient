package mobi.sr.game.event;

/* JADX INFO: loaded from: classes3.dex */
public class SettingChangedEvent<T> {
    private final Setting setting;
    private final T value;

    public enum Setting {
        USE_ACCELEROMETER,
        ENABLE_CAMERA_FLUCTUATION,
        ENABLE_MUSIC,
        ENABLE_SOUNDS,
        ENABLE_EFFECTS,
        ENABLE_TIRES_SOUNDS,
        KEEP_SCREEN_ON
    }

    public SettingChangedEvent(Setting setting, T value) {
        this.setting = setting;
        this.value = value;
    }

    public Setting getSetting() {
        return this.setting;
    }

    public T getValue() {
        return this.value;
    }
}
