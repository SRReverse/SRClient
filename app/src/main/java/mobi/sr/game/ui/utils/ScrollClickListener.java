package mobi.sr.game.ui.utils;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.facebook.internal.AnalyticsEvents;

/* JADX INFO: loaded from: classes3.dex */
public class ScrollClickListener extends InputListener {
    private static final String TAG = ScrollClickListener.class.getSimpleName();
    private int pointer = -1;
    private float tapSquareSize = 14.0f;
    private float stageTouchX = -1.0f;
    private float stageTouchY = -1.0f;
    private boolean pressed = false;
    private boolean cancelled = false;

    @Override // com.badlogic.gdx.scenes.scene2d.InputListener
    public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
        if (this.pointer != -1) {
            return false;
        }
        this.pointer = pointer;
        this.stageTouchX = event.getStageX();
        this.stageTouchY = event.getStageY();
        this.pressed = true;
        this.cancelled = false;
        return true;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.InputListener
    public void touchDragged(InputEvent event, float x, float y, int pointer) {
        if (!this.cancelled) {
            float stageX = event.getStageX();
            float stageY = event.getStageY();
            float adx = Math.abs(stageX - this.stageTouchX);
            float ady = Math.abs(stageY - this.stageTouchY);
            float ds = Math.max(adx, ady);
            if (ds > this.tapSquareSize) {
                this.cancelled = true;
                this.pressed = false;
                cancelled();
            }
        }
    }

    @Override // com.badlogic.gdx.scenes.scene2d.InputListener
    public void exit(InputEvent event, float x, float y, int pointer, Actor toActor) {
        if (this.pointer == pointer && this.pointer != -1) {
            this.pressed = false;
            if (!this.cancelled) {
                this.cancelled = true;
                cancelled();
            }
        }
    }

    @Override // com.badlogic.gdx.scenes.scene2d.InputListener
    public void touchUp(InputEvent event, float x, float y, int pointer, int button) {
        this.pointer = -1;
        if (!this.cancelled) {
            clicked();
        }
    }

    public void setTapSquareSize(float tapSquareSize) {
        this.tapSquareSize = tapSquareSize;
    }

    public float getTapSquareSize() {
        return this.tapSquareSize;
    }

    public boolean isVisualPressed() {
        return this.pressed;
    }

    public void cancelled() {
        Gdx.app.debug(TAG, AnalyticsEvents.PARAMETER_SHARE_OUTCOME_CANCELLED);
    }

    public void clicked() {
        Gdx.app.debug(TAG, "clicked");
    }
}
