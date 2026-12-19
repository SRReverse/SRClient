package mobi.sr.game.ui.windows;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.DistanceFieldFont;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import mobi.sr.game.SRGame;
import mobi.sr.game.ui.base.AdaptiveLabel;
import mobi.sr.game.ui.base.BackgroundTable;

/* JADX INFO: loaded from: classes3.dex */
public class MessageLabel extends BackgroundTable {
    private AdaptiveLabel label;

    public enum MessageLabelColor {
        NONE(null, Color.WHITE),
        ORANGE("window_message_bg_orange", Color.WHITE),
        RED("window_message_bg_red", new Color(-16711425));

        public final Color fontColor;
        public final String patch;

        MessageLabelColor(String patch, Color fontColor) {
            this.patch = patch;
            this.fontColor = fontColor;
        }
    }

    private MessageLabel(MessageLabelColor color, String text) {
        DistanceFieldFont fontTahoma = SRGame.getInstance().getFontTahoma();
        if (color != null && color != MessageLabelColor.NONE && color.patch == null) {
            TextureAtlas atlasBase = SRGame.getInstance().getAtlasBase();
            setPatch(atlasBase.createPatch(color.patch));
        }
        AdaptiveLabel.AdaptiveLabelStyle style = new AdaptiveLabel.AdaptiveLabelStyle();
        style.font = fontTahoma;
        style.fontColor = color.fontColor;
        style.fontSize = 48.0f;
        this.label = AdaptiveLabel.newInstance(text, style);
        this.label.setAlignment(1);
        this.label.setWrap(true);
        Table root = getRoot();
        root.pad(8.0f);
        root.add(this.label).grow();
    }

    public static MessageLabel newInstance(MessageLabelColor color) {
        return newInstance(color, "");
    }

    public static MessageLabel newInstance(MessageLabelColor color, String text) {
        MessageLabel instance = new MessageLabel(color, text);
        return instance;
    }

    public void setText(String text) {
        this.label.setText(text);
    }

    public boolean isWrap() {
        return this.label.isWrap();
    }

    public void setWrap(boolean isWrap) {
        this.label.setWrap(isWrap);
    }
}
