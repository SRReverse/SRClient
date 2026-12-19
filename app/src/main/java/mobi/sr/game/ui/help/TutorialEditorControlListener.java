package mobi.sr.game.ui.help;

/* JADX INFO: loaded from: classes3.dex */
public interface TutorialEditorControlListener {

    public enum ConfigUpdateAction {
        NAME,
        SKIP_TITLE,
        SKIP_ATTACH,
        SKIP_POSITION,
        POSITION_X,
        POSITION_Y
    }

    public enum ScreenUpdateAction {
        PREVIOUS_SCREEN,
        NEXT_SCREEN,
        ADD_SCREEN,
        REMOVE_SCREEN,
        NEXT_ATTACH,
        NEXT_ACTION,
        NEXT_POSITION,
        NEXT_TITLE,
        POSITION_X,
        POSITION_Y,
        SKIP_VISIBILITY,
        ACTION_TYPE,
        ACTION_TARGET
    }

    public enum StickerUpdateAction {
        PREVIOUS_STICKER,
        NEXT_STICKER,
        SELECT_STICKER,
        ADD_STICKER,
        REMOVE_STICKER,
        TOPIC,
        TOPIC_EDITOR,
        WIDTH,
        TARGET_ATTACH,
        TARGET_SHAPE,
        TARGET_GRAVITY,
        POSITION_X,
        POSITION_Y
    }

    void onConfigChanged(ConfigUpdateAction configUpdateAction, Object obj);

    void onScreenChanged(ScreenUpdateAction screenUpdateAction, Object obj);

    void onStickerChanges(StickerUpdateAction stickerUpdateAction, Object obj);
}
