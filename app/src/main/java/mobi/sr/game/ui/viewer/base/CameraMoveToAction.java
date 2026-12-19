package mobi.sr.game.ui.viewer.base;

import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;

/* JADX INFO: loaded from: classes3.dex */
public class CameraMoveToAction extends WorldCameraAction {
    private float endX;
    private float endY;
    private float startX;
    private float startY;

    public static CameraMoveToAction newAction(float x, float y, float duration, Interpolation interpolation) {
        CameraMoveToAction action = (CameraMoveToAction) Actions.action(CameraMoveToAction.class);
        action.setX(x);
        action.setY(y);
        action.setDuration(duration);
        action.setInterpolation(interpolation);
        return action;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.actions.TemporalAction
    protected void begin() {
        this.startX = getCamera().getWorldX();
        this.startY = getCamera().getWorldY();
    }

    @Override // com.badlogic.gdx.scenes.scene2d.actions.TemporalAction
    protected void update(float percent) {
        getCamera().setWorldX(this.startX + ((this.endX - this.startX) * percent));
        getCamera().setWorldY(this.startY + ((this.endY - this.startY) * percent));
    }

    @Override // com.badlogic.gdx.scenes.scene2d.actions.TemporalAction, com.badlogic.gdx.scenes.scene2d.Action, com.badlogic.gdx.utils.Pool.Poolable
    public void reset() {
        super.reset();
    }

    public void setPosition(float x, float y) {
        this.endX = x;
        this.endY = y;
    }

    public float getX() {
        return this.endX;
    }

    public void setX(float x) {
        this.endX = x;
    }

    public float getY() {
        return this.endY;
    }

    public void setY(float y) {
        this.endY = y;
    }
}
