package mobi.sr.game.ui.paint;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.DistanceFieldFont;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.utils.NinePatchDrawable;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import mobi.sr.game.SRGame;
import mobi.sr.game.ui.AbstractInputLine;
import mobi.sr.game.ui.base.AdaptiveTextField;
import mobi.sr.game.ui.base.Button;

/* JADX INFO: loaded from: classes3.dex */
public class RenameInputLine extends AbstractInputLine {
    protected RenameInputLine() {
        TextureAtlas atlasCommon = SRGame.getInstance().getAtlasCommon();
        DistanceFieldFont fontTahoma = SRGame.getInstance().getFontTahoma();
        AdaptiveTextField.AdaptiveTextFieldStyle styleInput = new AdaptiveTextField.AdaptiveTextFieldStyle();
        styleInput.font = fontTahoma;
        styleInput.fontColor = Color.BLACK;
        styleInput.background = new NinePatchDrawable(atlasCommon.createPatch("chat_message_input"));
        styleInput.cursor = new TextureRegionDrawable(atlasCommon.findRegion("chat_input_cursor"));
        styleInput.selection = new TextureRegionDrawable(atlasCommon.findRegion("chat_selection"));
        styleInput.fontSize = 56.0f;
        getTextField().setStyle(styleInput);
        Button.ButtonStyle styleSend = new Button.ButtonStyle();
        styleSend.up = new TextureRegionDrawable(atlasCommon.findRegion("chat_button_send_up"));
        styleSend.down = new TextureRegionDrawable(atlasCommon.findRegion("chat_button_send_down"));
        styleSend.disabled = new TextureRegionDrawable(atlasCommon.findRegion("chat_button_send_disabled"));
        getButtonSend().setStyle(styleSend);
        getButtonSend().setDisabled(true);
        getTextFieldCell().grow().padLeft(15.0f).padRight(0.0f);
        getSendButtonCell().padLeft(0.0f).padRight(15.0f);
    }

    public static RenameInputLine newInstance() {
        RenameInputLine instance = new RenameInputLine();
        return instance;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getPrefWidth() {
        return 0.0f;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getPrefHeight() {
        return 91.0f;
    }
}
