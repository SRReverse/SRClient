package mobi.sr.game.ui.garage.chat;

import com.badlogic.gdx.graphics.g2d.DistanceFieldFont;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import mobi.sr.game.ColorSchema;
import mobi.sr.game.SRGame;
import mobi.sr.game.ui.AbstractInputLine;
import mobi.sr.game.ui.base.AdaptiveTextField;
import mobi.sr.game.ui.base.Button;

/* JADX INFO: loaded from: classes3.dex */
public class ChatInputLine extends AbstractInputLine {
    protected ChatInputLine() {
        TextureAtlas atlasCommon = SRGame.getInstance().getAtlasCommon();
        DistanceFieldFont fontTahoma = SRGame.getInstance().getFontTahoma();
        AdaptiveTextField.AdaptiveTextFieldStyle styleInput = new AdaptiveTextField.AdaptiveTextFieldStyle();
        styleInput.font = fontTahoma;
        styleInput.messageFont = fontTahoma;
        styleInput.messageFontColor = ColorSchema.CHAT_HINT_COLOR;
        styleInput.fontColor = ColorSchema.CHAT_INPUT_COLOR;
        styleInput.cursor = new TextureRegionDrawable(atlasCommon.findRegion("chat_input_cursor"));
        styleInput.selection = new TextureRegionDrawable(atlasCommon.findRegion("chat_selection"));
        styleInput.fontSize = 56.0f;
        getTextField().setStyle(styleInput);
        Button.ButtonStyle styleSend = new Button.ButtonStyle();
        styleSend.up = new TextureRegionDrawable(atlasCommon.findRegion("chat_send_button_up"));
        styleSend.down = new TextureRegionDrawable(atlasCommon.findRegion("chat_send_button_down"));
        styleSend.disabled = new TextureRegionDrawable(atlasCommon.findRegion("chat_send_button_disabled"));
        getButtonSend().setStyle(styleSend);
        getButtonSend().setDisabled(true);
        getTextFieldCell().grow().padLeft(5.0f).padRight(15.0f);
        getSendButtonCell().padLeft(15.0f).padRight(30.0f);
        this.textField.setMessageText(SRGame.getInstance().getString("L_CHAT_MENU_ENTER_MESSAGE", new Object[0]));
    }

    public static ChatInputLine newInstance() {
        ChatInputLine instance = new ChatInputLine();
        return instance;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getPrefWidth() {
        return 0.0f;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getPrefHeight() {
        return 140.0f;
    }

    public void setAnswer(String name) {
        if (name != null && !name.isEmpty()) {
            String text = String.format("%s, ", name);
            setText(text);
        }
    }
}
