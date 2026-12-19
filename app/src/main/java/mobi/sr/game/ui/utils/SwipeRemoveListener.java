package mobi.sr.game.ui.utils;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Action;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.utils.Disableable;

/* JADX INFO: loaded from: classes3.dex */
public class SwipeRemoveListener extends InputListener implements Disableable {
    private Action action;
    private final Actor actor;
    private boolean isCancelled;
    private boolean isDisabled;
    private boolean isPressed;
    private float lastParentX;
    private float lastParentY;
    private float layoutCenterX;
    private float layoutCenterY;
    private int pointer;
    private final Vector2 vectmp;
    private static final String TAG = SwipeRemoveListener.class.getSimpleName();

    public SwipeRemoveListener(Actor actor) {
        if (actor == null) {
            throw new IllegalArgumentException("actor cannot be null");
        }
        this.actor = actor;
        this.pointer = -1;
        this.isPressed = false;
        this.isDisabled = true;
        this.lastParentX = 0.0f;
        this.lastParentY = 0.0f;
        this.layoutCenterX = 0.0f;
        this.layoutCenterY = 0.0f;
        this.action = null;
        this.vectmp = new Vector2();
    }

    @Override // com.badlogic.gdx.scenes.scene2d.InputListener
    public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
        if (this.isDisabled || this.pointer != -1) {
            return false;
        }
        this.pointer = pointer;
        this.vectmp.set(x, y);
        this.actor.localToParentCoordinates(this.vectmp);
        this.lastParentX = this.vectmp.x;
        this.lastParentY = this.vectmp.y;
        if (this.action == null) {
            this.layoutCenterX = this.actor.getX(1);
            this.layoutCenterY = this.actor.getY(1);
        } else {
            this.actor.removeAction(this.action);
            this.action = null;
        }
        this.isPressed = true;
        return true;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.InputListener
    public void touchDragged(InputEvent event, float x, float y, int pointer) {
        if (this.pointer == pointer) {
            this.vectmp.set(x, y);
            this.actor.localToParentCoordinates(this.vectmp);
            float parentX = this.vectmp.x;
            float parentY = this.vectmp.y;
            float dx = parentX - this.lastParentX;
            this.lastParentX = parentX;
            this.lastParentY = parentY;
            float cx = this.actor.getX(1) + dx;
            if (cx < this.layoutCenterX - (this.actor.getWidth() * 0.5f)) {
                cx = this.layoutCenterX - (this.actor.getWidth() * 0.5f);
            } else if (cx > this.layoutCenterX + (this.actor.getWidth() * 0.5f)) {
                cx = this.layoutCenterX + (this.actor.getWidth() * 0.5f);
            }
            float alpha = Math.abs((cx - this.layoutCenterX) / (this.actor.getWidth() * 0.5f));
            this.actor.setPosition(cx, this.layoutCenterY, 1);
            this.actor.setColor(1.0f, 1.0f, 1.0f, 1.0f - alpha);
        }
    }

    @Override // com.badlogic.gdx.scenes.scene2d.InputListener
    public void touchUp(InputEvent event, float x, float y, int pointer, int button) {
        if (this.pointer == pointer) {
            this.pointer = -1;
            this.isPressed = false;
            if (!this.isCancelled) {
                this.vectmp.set(x, y);
                this.actor.localToParentCoordinates(this.vectmp);
                float parentX = this.vectmp.x;
                float parentY = this.vectmp.y;
                float dx = parentX - this.lastParentX;
                this.lastParentX = parentX;
                this.lastParentY = parentY;
                float cx = this.actor.getX(1) + dx;
                if (cx < this.layoutCenterX - (this.actor.getWidth() * 0.5f)) {
                    cx = this.layoutCenterX - (this.actor.getWidth() * 0.5f);
                } else if (cx > this.layoutCenterX + (this.actor.getWidth() * 0.5f)) {
                    cx = this.layoutCenterX + (this.actor.getWidth() * 0.5f);
                }
                float alpha = Math.abs((cx - this.layoutCenterX) / (this.actor.getWidth() * 0.5f));
                this.actor.setPosition(cx, this.layoutCenterY, 1);
                this.actor.setColor(1.0f, 1.0f, 1.0f, 1.0f - alpha);
                if (alpha >= 0.5f) {
                    float sign = Math.signum(this.actor.getX(1) - this.layoutCenterX);
                    this.action = Actions.sequence(Actions.parallel(Actions.alpha(0.0f, 0.15f), Actions.moveTo((this.layoutCenterX + ((this.actor.getWidth() * 0.5f) * sign)) - (this.actor.getWidth() * 0.5f), this.layoutCenterY - (this.actor.getHeight() * 0.5f), 0.15f, Interpolation.exp5)), Actions.visible(false), Actions.run(new Runnable() { // from class: mobi.sr.game.ui.utils.SwipeRemoveListener.1
                        @Override // java.lang.Runnable
                        public void run() {
                            SwipeRemoveListener.this.action = null;
                            Gdx.app.debug(SwipeRemoveListener.TAG, "removed");
                            SwipeRemoveListener.this.removed();
                        }
                    }));
                    this.actor.addAction(this.action);
                } else {
                    this.action = Actions.sequence(Actions.parallel(Actions.alpha(1.0f, 0.15f), Actions.moveTo(this.layoutCenterX - (this.actor.getWidth() * 0.5f), this.layoutCenterY - (this.actor.getHeight() * 0.5f), 0.15f, Interpolation.exp5)), Actions.run(new Runnable() { // from class: mobi.sr.game.ui.utils.SwipeRemoveListener.2
                        @Override // java.lang.Runnable
                        public void run() {
                            SwipeRemoveListener.this.action = null;
                        }
                    }));
                    this.actor.addAction(this.action);
                }
            }
        }
    }

    public boolean isPressed() {
        return this.isPressed;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.utils.Disableable
    public boolean isDisabled() {
        return this.isDisabled;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.utils.Disableable
    public void setDisabled(boolean isDisabled) {
        if (this.isDisabled != isDisabled) {
            this.isDisabled = isDisabled;
            boolean needsUpdate = false;
            if (isDisabled && this.isPressed) {
                this.isCancelled = true;
                this.actor.getStage().cancelTouchFocus(this.actor);
                needsUpdate = true;
            }
            if (this.action != null) {
                this.actor.removeAction(this.action);
                this.action = null;
                needsUpdate = true;
            }
            if (needsUpdate) {
                this.actor.setPosition(this.layoutCenterX, this.layoutCenterY, 1);
                this.actor.setColor(Color.WHITE);
            }
        }
    }

    public void removed() {
    }
}
