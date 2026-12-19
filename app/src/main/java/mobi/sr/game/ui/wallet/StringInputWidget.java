package mobi.sr.game.ui.wallet;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.DistanceFieldFont;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.NinePatchDrawable;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import mobi.sr.game.ColorSchema;
import mobi.sr.game.SRGame;
import mobi.sr.game.ui.AbstractInputLine;
import mobi.sr.game.ui.base.AdaptiveLabel;
import mobi.sr.game.ui.base.AdaptiveTextField;
import mobi.sr.game.ui.base.Button;

/* JADX INFO: loaded from: classes3.dex */
public class StringInputWidget extends Table {
    private AdaptiveLabel label;
    private AbstractInputLine.InputLineListener listener;
    private WalletInputLine inputLine = WalletInputLine.newInstance();

    StringInputWidget(String name) {
        AdaptiveLabel.AdaptiveLabelStyle style = new AdaptiveLabel.AdaptiveLabelStyle(SRGame.getInstance().getFontTahoma(), Color.WHITE, 30.0f);
        this.label = new AdaptiveLabel(name, style);
        add(this.label).pad(5.0f).left().row();
        add(this.inputLine).growX();
        this.inputLine.setListener(new AbstractInputLine.InputLineListener() { // from class: mobi.sr.game.ui.wallet.StringInputWidget.1
            @Override // mobi.sr.game.ui.AbstractInputLine.InputLineListener
            public void sendClicked(String message) {
                if (StringInputWidget.this.listener != null) {
                    StringInputWidget.this.listener.sendClicked(message);
                }
            }
        });
    }

    @Override // com.badlogic.gdx.scenes.scene2d.Actor
    public float getWidth() {
        return 500.0f;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.Actor
    public float getHeight() {
        return this.inputLine.getPrefHeight();
    }

    public void setListener(AbstractInputLine.InputLineListener listener) {
        this.listener = listener;
    }

    private static class WalletInputLine extends AbstractInputLine {
        protected WalletInputLine() {
            TextureAtlas atlasCommon = SRGame.getInstance().getAtlasCommon();
            DistanceFieldFont fontTahoma = SRGame.getInstance().getFontTahoma();
            AdaptiveTextField.AdaptiveTextFieldStyle styleInput = new AdaptiveTextField.AdaptiveTextFieldStyle();
            styleInput.font = fontTahoma;
            styleInput.fontColor = ColorSchema.CHAT_INPUT_COLOR;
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

        public static WalletInputLine newInstance() {
            WalletInputLine instance = new WalletInputLine();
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
}
