package mobi.sr.game.ui;

import com.badlogic.gdx.graphics.g2d.DistanceFieldFont;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.ui.Cell;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import mobi.sr.game.ColorSchema;
import mobi.sr.game.SRGame;
import mobi.sr.game.ui.base.AdaptiveTextField;
import mobi.sr.game.ui.base.Button;
import mobi.sr.game.ui.base.Container;
import mobi.sr.game.utils.observer.IObserver;

/* JADX INFO: loaded from: classes3.dex */
public abstract class AbstractInputLine extends Container {
    protected SRButton buttonSend;
    protected boolean isEnabledSendButton;
    protected InputLineListener listener;
    protected Table root;
    protected AdaptiveTextField textField;

    public interface InputLineListener {
        void sendClicked(String str);
    }

    protected AbstractInputLine() {
        TextureAtlas atlasCommon = SRGame.getInstance().getAtlasCommon();
        DistanceFieldFont fontTahoma = SRGame.getInstance().getFontTahoma();
        AdaptiveTextField.AdaptiveTextFieldStyle styleInput = new AdaptiveTextField.AdaptiveTextFieldStyle();
        styleInput.font = fontTahoma;
        styleInput.fontColor = ColorSchema.CHAT_INPUT_COLOR;
        styleInput.fontSize = 56.0f;
        styleInput.cursor = new TextureRegionDrawable(atlasCommon.findRegion("chat_input_cursor"));
        styleInput.selection = new TextureRegionDrawable(atlasCommon.findRegion("chat_selection"));
        this.textField = new AdaptiveTextField("", styleInput);
        Button.ButtonStyle styleSend = new Button.ButtonStyle();
        styleSend.up = new TextureRegionDrawable(atlasCommon.findRegion("chat_send_button_up"));
        styleSend.down = new TextureRegionDrawable(atlasCommon.findRegion("chat_send_button_down"));
        styleSend.disabled = new TextureRegionDrawable(atlasCommon.findRegion("chat_send_button_disabled"));
        this.buttonSend = SRButton.newInstance(styleSend);
        this.buttonSend.setDisabled(true);
        this.root = new Table();
        this.root.setFillParent(true);
        addActor(this.root);
        this.root.add(this.textField);
        this.root.add(this.buttonSend);
        this.isEnabledSendButton = true;
        addListeners();
    }

    protected void addListeners() {
        this.textField.setTextFieldListener(new AdaptiveTextField.TextFieldListener() { // from class: mobi.sr.game.ui.AbstractInputLine.1
            @Override // mobi.sr.game.ui.base.AdaptiveTextField.TextFieldListener
            public void keyTyped(AdaptiveTextField textField, char c) {
                AbstractInputLine.this.updateWidget();
            }
        });
        this.textField.addListener(new InputListener() { // from class: mobi.sr.game.ui.AbstractInputLine.2
            @Override // com.badlogic.gdx.scenes.scene2d.InputListener
            public boolean keyDown(InputEvent event, int keycode) {
                if (keycode != 66) {
                    return false;
                }
                if (!AbstractInputLine.this.buttonSend.isDisabled()) {
                    AbstractInputLine.this.send();
                }
                return true;
            }
        });
        this.buttonSend.addObserver(new IObserver() { // from class: mobi.sr.game.ui.AbstractInputLine.3
            @Override // mobi.sr.game.utils.observer.IObserver
            public void onEvent(Object sender, int event, Object... objects) {
                if (event == 1) {
                    AbstractInputLine.this.send();
                }
            }
        });
    }

    protected void send() {
        String message = this.textField.getText().trim();
        if (!message.isEmpty()) {
            setText(null);
            this.buttonSend.setDisabled(true);
            if (this.listener != null) {
                this.listener.sendClicked(message);
            }
        }
    }

    @Override // mobi.sr.game.ui.base.Container, mobi.sr.game.ui.base.IUpdatableWidget
    public void updateWidget() {
        String message = this.textField.getText().trim();
        if (message.isEmpty()) {
            this.buttonSend.setDisabled(true);
        } else if (this.isEnabledSendButton) {
            this.buttonSend.setDisabled(false);
        } else {
            this.buttonSend.setDisabled(true);
        }
    }

    public void setListener(InputLineListener listener) {
        this.listener = listener;
    }

    public void setText(String text) {
        if (text == null) {
            this.textField.setText("");
        } else {
            this.textField.setText(text);
            this.textField.setCursorPosition(text.length());
        }
        updateWidget();
    }

    public boolean isEnabledSendButton() {
        return this.isEnabledSendButton;
    }

    public void setEnabledSendButton(boolean isEnabledSendButton) {
        this.isEnabledSendButton = isEnabledSendButton;
        updateWidget();
    }

    public AdaptiveTextField getTextField() {
        return this.textField;
    }

    public SRButton getButtonSend() {
        return this.buttonSend;
    }

    public Cell getTextFieldCell() {
        return this.root.getCell(this.textField);
    }

    public Cell getSendButtonCell() {
        return this.root.getCell(this.buttonSend);
    }
}
