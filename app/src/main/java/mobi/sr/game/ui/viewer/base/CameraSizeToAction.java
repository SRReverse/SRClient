package mobi.sr.game.ui.viewer.base;

import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;

/* JADX INFO: loaded from: classes3.dex */
public class CameraSizeToAction extends WorldCameraAction {
    private float endHeight;
    private float endWidth;
    private float startHeight;
    private float startWidth;

    public static CameraSizeToAction newAction(float width, float height, float duration, Interpolation interpolation) {
        CameraSizeToAction action = (CameraSizeToAction) Actions.action(CameraSizeToAction.class);
        action.setWidth(width);
        action.setHeight(height);
        action.setDuration(duration);
        action.setInterpolation(interpolation);
        return action;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.actions.TemporalAction
    protected void begin() {
        this.startWidth = getCamera().getWorldWidth();
        this.startHeight = getCamera().getWorldHeight();
    }

    @Override // com.badlogic.gdx.scenes.scene2d.actions.TemporalAction
    protected void update(float percent) {
        getCamera().setWorldWidth(this.startWidth + ((this.endWidth - this.startWidth) * percent));
        getCamera().setWorldHeight(this.startHeight + ((this.endHeight - this.startHeight) * percent));
    }

    @Override // com.badlogic.gdx.scenes.scene2d.actions.TemporalAction, com.badlogic.gdx.scenes.scene2d.Action, com.badlogic.gdx.utils.Pool.Poolable
    public void reset() {
        super.reset();
    }

    public void setSize(float width, float height) {
        this.endWidth = width;
        this.endHeight = height;
    }

    public float getWidth() {
        return this.endWidth;
    }

    public void setWidth(float width) {
        this.endWidth = width;
    }

    public float getHeight() {
        return this.endHeight;
    }

    public void setHeight(float height) {
        this.endHeight = height;
    }
}
