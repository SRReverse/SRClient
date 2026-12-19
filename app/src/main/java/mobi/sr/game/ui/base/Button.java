package mobi.sr.game.ui.base;

import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import mobi.sr.game.utils.observer.IObservable;
import mobi.sr.game.utils.observer.IObserver;
import mobi.sr.game.utils.observer.Observable;

/* JADX INFO: loaded from: classes3.dex */
public class Button extends com.badlogic.gdx.scenes.scene2d.ui.Button implements IObservable {
    public static final int EVENT_ENTER = 2;
    public static final int EVENT_EXIT = 3;
    public static final int EVENT_LAST = 1;
    public static final int EVENT_PRESSED = 1;
    public static final int EVENT_TOUCH_DOWN = 4;
    public static final int EVENT_TOUCH_UP = 5;
    private int buttonId;
    private Observable observable;
    private ButtonStyle style;

    protected Button() {
        init();
    }

    public Button(Skin skin) {
        super(skin);
        init();
    }

    protected Button(ButtonStyle style) {
        super(style);
        init();
    }

    private void init() {
        this.observable = new Observable();
        addListener(new ClickListener() { // from class: mobi.sr.game.ui.base.Button.1
            @Override // com.badlogic.gdx.scenes.scene2d.utils.ClickListener
            public void clicked(InputEvent event, float x, float y) {
                super.clicked(event, x, y);
                if (!Button.this.isDisabled()) {
                    Button.this.notifyEvent(1);
                }
            }
        });
    }

    public static Button newInstance(ButtonStyle style) {
        Button instance = new Button(style);
        return instance;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.Button, com.badlogic.gdx.scenes.scene2d.ui.Table, com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.Group, com.badlogic.gdx.scenes.scene2d.Actor
    public void draw(Batch batch, float parentAlpha) {
        float pressedScale = this.style.pressedScale;
        if (isPressed() && !isDisabled() && pressedScale != 1.0f) {
            float oldScaleX = getScaleX();
            float oldScaleY = getScaleY();
            setScale(oldScaleX * pressedScale, oldScaleY * pressedScale);
            super.draw(batch, parentAlpha);
            setScale(oldScaleX, oldScaleY);
            return;
        }
        super.draw(batch, parentAlpha);
    }

    public int getButtonId() {
        return this.buttonId;
    }

    public void setButtonId(int buttonId) {
        this.buttonId = buttonId;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.Button
    public ButtonStyle getStyle() {
        return this.style;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.Button
    public void setStyle(com.badlogic.gdx.scenes.scene2d.ui.Button.ButtonStyle style) {
        if (style == null) {
            throw new IllegalArgumentException("style cannot be null");
        }
        if (!(style instanceof ButtonStyle)) {
            throw new IllegalArgumentException("style must be a ButtonStyle (mobi.sr.game.ui.base.Button.ButtonStyle)");
        }
        super.setStyle(style);
        ButtonStyle s = (ButtonStyle) style;
        this.style = s;
        if (s.pressedScale != 1.0f) {
            setTransform(true);
        } else {
            setTransform(false);
        }
    }

    @Override // mobi.sr.game.utils.observer.IObservable
    public void addObserver(IObserver observer) {
        this.observable.addObserver(observer);
    }

    @Override // mobi.sr.game.utils.observer.IObservable
    public void removeObserver(IObserver observer) {
        this.observable.removeObserver(observer);
    }

    public void notifyEvent(int event) {
        notifyEvent(this, event, new Object[0]);
    }

    @Override // mobi.sr.game.utils.observer.IObservable
    public void notifyEvent(Object sender, int event, Object... args) {
        this.observable.notifyEvent(this, 1);
    }

    public static class ButtonStyle extends com.badlogic.gdx.scenes.scene2d.ui.Button.ButtonStyle {
        public float pressedScale;

        public ButtonStyle() {
            this.pressedScale = 1.0f;
        }

        public ButtonStyle(Drawable up, Drawable down, Drawable checked) {
            super(up, down, checked);
            this.pressedScale = 1.0f;
        }

        public ButtonStyle(ButtonStyle style) {
            super(style);
            this.pressedScale = 1.0f;
            this.pressedScale = style.pressedScale;
        }
    }
}
