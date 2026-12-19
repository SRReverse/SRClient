package mobi.sr.game.ui.base.buttons;

import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import mobi.sr.game.SRGame;
import mobi.sr.game.ui.SRButton;
import mobi.sr.game.ui.base.AdaptiveLabel;
import mobi.sr.game.ui.base.Image;
import mobi.sr.game.utils.observer.IObserver;

/* JADX INFO: loaded from: classes3.dex */
public class SRSquareButton extends SRButton {
    public static final float ANIMATION_DURATION = 0.5f;
    public static final float CLICK_ANIMATION_DURATION = 0.2f;
    private Drawable active;
    private Image clickedEffect;
    private Drawable disabled;
    private Image image;
    private AdaptiveLabel label;
    private AdaptiveLabel.AdaptiveLabelStyle labelStyle;
    private AdaptiveLabel.AdaptiveLabelStyle labelStyleDisabled;
    private SquareButtonListener listener;
    private float paddingTop;

    public interface SquareButtonListener {
        void clicked();
    }

    protected SRSquareButton(String text, SquareButtonStyle style) {
        super(style);
        this.paddingTop = 0.0f;
        this.paddingTop = style.paddingTop;
        this.active = style.image;
        this.disabled = style.disabled;
        this.image = new Image(this.active);
        this.clickedEffect = new Image(style.clicked);
        this.clickedEffect.setCustomShader(SRGame.getInstance().getShaderScreen());
        addActor(this.image);
        addActor(this.clickedEffect);
        this.clickedEffect.setVisible(false);
        this.labelStyle = new AdaptiveLabel.AdaptiveLabelStyle();
        this.labelStyle.font = style.font;
        this.labelStyle.fontColor = style.fontColor;
        this.labelStyle.fontSize = style.fontSize;
        this.labelStyleDisabled = new AdaptiveLabel.AdaptiveLabelStyle();
        this.labelStyleDisabled.font = style.font;
        this.labelStyleDisabled.fontColor = style.fontColorDisabled;
        this.labelStyleDisabled.fontSize = style.fontSize;
        this.label = new AdaptiveLabel(text, this.labelStyle);
        this.label.setAlignment(1);
        addActor(this.label);
        addListener(new InputListener() { // from class: mobi.sr.game.ui.base.buttons.SRSquareButton.1
            @Override // com.badlogic.gdx.scenes.scene2d.InputListener
            public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
                return false;
            }
        });
        getColor().a = 0.0f;
        this.clickedEffect.getColor().a = 0.0f;
        addObserver(new IObserver() { // from class: mobi.sr.game.ui.base.buttons.SRSquareButton.2
            @Override // mobi.sr.game.utils.observer.IObserver
            public void onEvent(Object sender, int event, Object... objects) {
                if (SRSquareButton.this.listener != null && event == 1 && !SRSquareButton.this.hasActions()) {
                    SRSquareButton.this.playClickAnimation();
                }
            }
        });
    }

    @Override // com.badlogic.gdx.scenes.scene2d.Group, com.badlogic.gdx.scenes.scene2d.Actor
    public void act(float delta) {
        super.act(delta);
        if (isPressed()) {
            this.clickedEffect.setVisible(true);
            this.clickedEffect.setAlpha(1.0f);
        } else {
            this.clickedEffect.addAction(Actions.sequence(Actions.alpha(0.0f, 0.2f, Interpolation.circleOut), Actions.hide()));
        }
    }

    public static SRSquareButton newInstance(String text, SquareButtonStyle style) {
        return new SRSquareButton(text, style);
    }

    public void show(float delay) {
        clearActions();
        addAction(Actions.sequence(Actions.delay(delay), Actions.alpha(1.0f, 0.5f, Interpolation.linear)));
    }

    public void show() {
        show(0.0f);
    }

    public void hide() {
        clearActions();
        addAction(Actions.alpha(0.0f, 0.5f, Interpolation.linear));
    }

    public void playClickAnimation() {
        if (!isDisabled()) {
            this.clickedEffect.clearActions();
            this.clickedEffect.addAction(Actions.sequence(Actions.show(), Actions.alpha(1.0f), Actions.alpha(0.0f, 0.2f, Interpolation.linear), Actions.hide(), Actions.run(new Runnable() { // from class: mobi.sr.game.ui.base.buttons.SRSquareButton.3
                @Override // java.lang.Runnable
                public void run() {
                    if (SRSquareButton.this.listener != null) {
                        SRSquareButton.this.listener.clicked();
                    }
                }
            })));
        }
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.Table, com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public void layout() {
        super.layout();
        float width = getWidth();
        this.label.setPosition((width * 0.5f) - (this.label.getWidth() * 0.5f), (getHeight() - this.label.getHeight()) - this.paddingTop);
    }

    @Override // com.badlogic.gdx.scenes.scene2d.Actor
    public float getWidth() {
        return this.image.getWidth();
    }

    @Override // com.badlogic.gdx.scenes.scene2d.Actor
    public float getHeight() {
        return this.image.getHeight();
    }

    public void setListener(SquareButtonListener listener) {
        this.listener = listener;
    }
}
