package mobi.sr.game.ui;

import com.badlogic.gdx.scenes.scene2d.ui.TextArea;
import com.badlogic.gdx.scenes.scene2d.ui.TextField;
import mobi.sr.game.ui.base.Container;

/* JADX INFO: loaded from: classes3.dex */
public class ScrollTextArea extends Container {
    private TextArea textArea;

    public ScrollTextArea(TextField.TextFieldStyle style) {
        this.textArea = new TextArea("", style);
        this.textArea.setFillParent(true);
        this.textArea.setAlignment(10);
        addActor(this.textArea);
    }

    public TextArea getTextArea() {
        return this.textArea;
    }

    public void setTextEmpty() {
        this.textArea.setText("");
    }

    public void setText(String text) {
        this.textArea.setText(text);
    }

    public String getText() {
        return this.textArea.getText();
    }

    public void setTextFieldListener(TextField.TextFieldListener listener) {
        this.textArea.setTextFieldListener(listener);
    }

    public void setTextFieldFilter(TextField.TextFieldFilter filter) {
        this.textArea.setTextFieldFilter(filter);
    }
}
