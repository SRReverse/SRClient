package mobi.sr.game.ui.help;

/* JADX INFO: loaded from: classes3.dex */
public interface TopicEditorControlListener {

    public enum UpdateAction {
        SAVE,
        CANCEL,
        TOPIC,
        SELECT_TOPIC,
        TITLE,
        TEXT,
        LANGUAGE
    }

    void onUpdate(UpdateAction updateAction, Object obj);
}
