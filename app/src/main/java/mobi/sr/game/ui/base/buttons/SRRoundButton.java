package mobi.sr.game.ui.base.buttons;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Action;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.actions.DelegateAction;
import com.badlogic.gdx.scenes.scene2d.actions.ParallelAction;
import com.badlogic.gdx.scenes.scene2d.ui.Cell;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.Array;
import mobi.sr.game.SRGame;
import mobi.sr.game.statistics.Statistics;
import mobi.sr.game.ui.SRButton;
import mobi.sr.game.ui.base.AdaptiveLabel;
import mobi.sr.game.ui.base.AdaptiveScaleContainer;
import mobi.sr.game.ui.base.Image;
import mobi.sr.game.utils.observer.IObserver;

/* JADX INFO: loaded from: classes3.dex */
public class SRRoundButton extends SRButton {
    public static final float ANIMATION_DURATION = 0.25f;
    private static final float SHADER_ANIM_DURATION = 0.33333334f;
    private static final float u_animation_speed = 3.0f;
    private Image active;
    private float activeAnimationTime;
    private Image disabled;
    private Image icon;
    private AdaptiveLabel label;
    private Cell<AdaptiveScaleContainer> labelCell;
    private AdaptiveScaleContainer labelContainer;
    private AdaptiveLabel.AdaptiveLabelStyle labelStyle;
    private AdaptiveLabel.AdaptiveLabelStyle labelStyleDisabled;
    private Table labelTable;
    private boolean lastPressedState;
    private Image line;
    private final Vector2 linePoint;
    private RoundButtonListener listener;
    private Image normal;
    private final Texture s_emptyTexture;
    private RoundButtonState state;
    private RoundButtonStyle style;
    private final Vector2 t_pos;
    private final Vector2 t_size;
    private final Vector2 u_position;
    private final Vector2 u_resolution;
    private final Vector2 u_size;
    private float u_time;
    private final Vector2 u_world_size;

    public interface RoundButtonListener {
        void clicked();
    }

    public enum RoundButtonState {
        ACTIVE,
        NORMAL,
        prevState,
        DISABLED
    }

    protected SRRoundButton(String text, RoundButtonStyle style) {
        super(style);
        this.linePoint = new Vector2();
        this.u_size = new Vector2();
        this.u_position = new Vector2();
        this.u_resolution = new Vector2();
        this.u_world_size = new Vector2();
        this.t_pos = new Vector2();
        this.t_size = new Vector2();
        this.state = RoundButtonState.DISABLED;
        this.lastPressedState = false;
        this.u_time = 1.3333334f;
        this.s_emptyTexture = SRGame.getInstance().getEmptyShaderTexture();
        this.style = style;
        this.disabled = new Image(style.locked);
        this.disabled.setVisible(false);
        this.disabled.setOrigin(1);
        this.disabled.setCustomShader(SRGame.getInstance().getShaderScreen());
        addActor(this.disabled);
        this.normal = new Image(style.normal);
        this.normal.setVisible(false);
        this.normal.setOrigin(1);
        this.normal.setCustomShader(SRGame.getInstance().getShaderScreen());
        addActor(this.normal);
        this.active = new Image(style.active);
        this.active.setVisible(false);
        this.active.setOrigin(1);
        this.active.setCustomShader(SRGame.getInstance().getShaderScreen());
        addActor(this.active);
        this.labelStyle = new AdaptiveLabel.AdaptiveLabelStyle();
        this.labelStyle.font = style.font;
        this.labelStyle.fontColor = style.fontColor;
        this.labelStyle.fontSize = style.fontSize;
        this.labelStyleDisabled = new AdaptiveLabel.AdaptiveLabelStyle();
        this.labelStyleDisabled.font = style.font;
        this.labelStyleDisabled.fontColor = style.fontColorDisabled;
        this.labelStyleDisabled.fontSize = style.fontSize;
        this.line = new Image(style.line);
        if (style.isLine) {
            addActor(this.line);
        }
        this.label = new AdaptiveLabel(text, this.labelStyle);
        this.label.setAlignment(1);
        this.labelContainer = new AdaptiveScaleContainer(this.label);
        this.labelTable = new Table();
        this.labelTable.setBackground(style.textBackground);
        this.labelCell = this.labelTable.add(this.labelContainer).padLeft(10.0f).padRight(10.0f);
        this.labelCell.center();
        this.labelTable.center();
        this.labelTable.setTransform(true);
        this.labelTable.setSize(251.0f, 66.0f);
        if (style.isLine) {
            addActor(this.labelTable);
        }
        if (style.icon != null) {
            this.icon = new Image(style.icon);
            this.icon.setCustomShader(SRGame.getInstance().getShaderScreen());
            add(this.icon);
        }
        center();
        setTransform(true);
        setSize(style.width, style.height);
        setState(this.state);
        setOrigin(1);
        addObserver(new IObserver() { // from class: mobi.sr.game.ui.base.buttons.SRRoundButton.1
            @Override // mobi.sr.game.utils.observer.IObserver
            public void onEvent(Object sender, int event, Object... objects) {
                if (SRRoundButton.this.listener != null && event == 1 && !SRRoundButton.this.hasActions()) {
                    SRRoundButton.this.listener.clicked();
                }
            }
        });
        addListener(new InputListener() { // from class: mobi.sr.game.ui.base.buttons.SRRoundButton.2
            @Override // com.badlogic.gdx.scenes.scene2d.InputListener
            public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
                if (SRRoundButton.this.getState() != RoundButtonState.DISABLED) {
                    SRRoundButton.this.u_time = 0.0f;
                    return false;
                }
                return false;
            }
        });
    }

    @Override // mobi.sr.game.ui.base.Button, com.badlogic.gdx.scenes.scene2d.ui.Button, com.badlogic.gdx.scenes.scene2d.ui.Table, com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.Group, com.badlogic.gdx.scenes.scene2d.Actor
    public void draw(Batch batch, float parentAlpha) {
        if (hasActions() || isVisible()) {
            super.draw(batch, parentAlpha);
            if (this.style.shaderEffect && this.u_time < SHADER_ANIM_DURATION) {
                ShaderProgram lastShader = batch.getShader();
                ShaderProgram shaderBlink = SRGame.getInstance().getShaderBlink();
                batch.setShader(shaderBlink);
                shaderBlink.setUniformf("u_size", this.u_size);
                shaderBlink.setUniformf("u_position", this.u_position);
                shaderBlink.setUniformf("u_resolution", this.u_resolution);
                shaderBlink.setUniformf("u_world_size", this.u_world_size);
                shaderBlink.setUniformf("u_time", this.u_time);
                shaderBlink.setUniformf("u_animation_speed", 3.0f);
                batch.draw(this.s_emptyTexture, this.t_pos.x, this.t_pos.y, this.t_size.x, this.t_size.y);
                batch.setShader(lastShader);
            }
        }
    }

    @Override // com.badlogic.gdx.scenes.scene2d.Group, com.badlogic.gdx.scenes.scene2d.Actor
    public void act(float delta) {
        if (hasActions() || isVisible()) {
            try {
                if (validateActions(getActions())) {
                    super.act(delta);
                    switch (this.state) {
                        case ACTIVE:
                            this.activeAnimationTime += 1.0f * delta;
                            this.active.setAlpha((float) Math.abs(Math.sin(this.activeAnimationTime)));
                            break;
                    }
                    checkPressed();
                    if (this.u_time <= SHADER_ANIM_DURATION) {
                        this.u_time += delta;
                    }
                }
            } catch (Exception e) {
                Statistics.onError(e);
            }
        }
    }

    private boolean validateActions(Array<Action> actions) {
        for (Action action : actions) {
            if (action == null || (action.getActor() == null && action.getTarget() == null)) {
                return false;
            }
            if ((action instanceof DelegateAction) && !validateActions(new Array<>(new Action[]{((DelegateAction) action).getAction()}))) {
                return false;
            }
            if ((action instanceof ParallelAction) && !validateActions(((ParallelAction) action).getActions())) {
                return false;
            }
        }
        return true;
    }

    private void checkPressed() {
        if (!hasActions() && getState() != RoundButtonState.DISABLED && this.lastPressedState != isPressed()) {
            this.lastPressedState = isPressed();
            if (isPressed()) {
                press();
            } else {
                release();
            }
        }
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.Table, com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public void layout() {
        super.layout();
        getLinePoint(0.017453292f * this.style.angle, (getWidth() * 0.5f) - (this.style.isDown ? 32.0f : 38.0f));
        this.line.setPosition(this.linePoint.x, this.linePoint.y);
        this.labelTable.setPosition((this.line.getX() + this.line.getWidth()) - this.labelTable.getWidth(), (this.style.isDown ? 0.0f : this.line.getHeight()) + this.line.getY());
        this.u_size.set(getWidth(), getHeight());
        this.u_position.set(getX(), getY());
        this.u_resolution.set(getStage().getViewport().getScreenWidth(), getStage().getViewport().getScreenHeight());
        this.u_world_size.set(getStage().getViewport().getWorldWidth(), getStage().getViewport().getWorldHeight());
        this.t_pos.set(this.u_position.x - (this.u_size.x * 0.5f), this.u_position.y - (this.u_size.y * 0.5f));
        this.t_size.set(this.u_size.x * 2.0f, this.u_size.y * 2.0f);
    }

    public void hide() {
        clearAllActions();
        this.labelTable.addAction(Actions.sequence(Actions.alpha(0.0f, 0.25f, Interpolation.circleOut), Actions.hide()));
        this.line.addAction(Actions.sequence(Actions.alpha(0.0f, 0.25f, Interpolation.circleOut), Actions.hide()));
        addAction(Actions.sequence(Actions.alpha(0.0f, 0.25f, Interpolation.circleOut), Actions.hide()));
    }

    public void show() {
        clearAllActions();
        addAction(Actions.sequence(Actions.show(), Actions.alpha(1.0f, 0.25f, Interpolation.linear)));
        this.active.setScale(1.0f);
        this.active.setRotation(0.0f);
        this.normal.setScale(1.0f);
        this.normal.setRotation(0.0f);
        this.labelTable.addAction(Actions.delay(0.25f, Actions.sequence(Actions.show(), Actions.alpha(1.0f, 0.25f, Interpolation.linear))));
        this.line.addAction(Actions.delay(0.25f, Actions.sequence(Actions.show(), Actions.alpha(1.0f, 0.25f, Interpolation.linear))));
    }

    private void press() {
        clearAllActions();
        this.line.addAction(Actions.alpha(0.1f, 0.25f, Interpolation.exp10Out));
        this.active.addAction(Actions.parallel(Actions.scaleTo(0.9f, 0.9f, 0.25f, Interpolation.exp10Out), Actions.rotateTo(-200.0f, 0.25f, Interpolation.exp10Out)));
        this.normal.addAction(Actions.parallel(Actions.scaleTo(0.9f, 0.9f, 0.25f, Interpolation.exp10Out), Actions.rotateTo(-200.0f, 0.25f, Interpolation.exp10Out)));
    }

    private void release() {
        clearAllActions();
        this.line.addAction(Actions.alpha(1.0f, 0.25f, Interpolation.exp10Out));
        this.active.addAction(Actions.parallel(Actions.scaleTo(1.0f, 1.0f, 0.25f, Interpolation.exp10Out), Actions.rotateTo(0.0f, 0.25f, Interpolation.exp10Out)));
        this.normal.addAction(Actions.parallel(Actions.scaleTo(1.0f, 1.0f, 0.25f, Interpolation.exp10Out), Actions.rotateTo(0.0f, 0.25f, Interpolation.exp10Out)));
    }

    private void clearAllActions() {
        clearActions();
        this.labelTable.clearActions();
        this.line.clearActions();
        this.active.clearActions();
        this.normal.clearActions();
        this.disabled.clearActions();
    }

    public void setListener(RoundButtonListener listener) {
        this.listener = listener;
    }

    public RoundButtonState getState() {
        return this.state;
    }

    public void setState(RoundButtonState state) {
        this.state = state;
        switch (state) {
            case ACTIVE:
                setDisabled(false);
                this.disabled.setVisible(false);
                this.active.setVisible(true);
                this.normal.setVisible(true);
                if (this.icon != null && this.style.iconActive != null) {
                    this.icon.setDrawable(this.style.iconActive);
                    break;
                }
                break;
            case NORMAL:
                setDisabled(false);
                this.disabled.setVisible(false);
                this.active.setVisible(false);
                this.normal.setVisible(true);
                if (this.icon != null && this.style.icon != null) {
                    this.icon.setDrawable(this.style.icon);
                    break;
                }
                break;
            case DISABLED:
                setDisabled(true);
                this.disabled.setVisible(true);
                this.normal.setVisible(false);
                this.active.setVisible(false);
                if (this.icon != null && this.style.icon != null) {
                    this.icon.setDrawable(this.style.icon);
                    break;
                }
                break;
        }
    }

    private Vector2 getLinePoint(float angle, float radius) {
        this.linePoint.set(getWidth() * 0.5f, getHeight() * 0.5f);
        Vector2 vector2 = this.linePoint;
        vector2.x = (float) (((double) vector2.x) + (Math.sin(angle) * ((double) radius)));
        Vector2 vector3 = this.linePoint;
        vector3.y = (float) (((double) vector3.y) + (Math.cos(angle) * ((double) radius)));
        return this.linePoint;
    }
}
