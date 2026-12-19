package mobi.sr.game.ui.utils;

import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;

/* JADX INFO: loaded from: classes3.dex */
public abstract class DebugMoveWidgetListener extends InputListener {
    private float step;
    private float x;
    private float y;

    public DebugMoveWidgetListener(float x, float y, float step) {
        this.x = x;
        this.y = y;
        this.step = step;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.InputListener
    public boolean keyDown(InputEvent event, int keycode) {
        switch (keycode) {
            case 19:
                this.y += this.step;
                notifyUpdateXY();
                return true;
            case 20:
                this.y -= this.step;
                notifyUpdateXY();
                return true;
            case 21:
                this.x -= this.step;
                notifyUpdateXY();
                return true;
            case 22:
                this.x += this.step;
                notifyUpdateXY();
                return true;
            default:
                return super.keyDown(event, keycode);
        }
    }

    private void notifyUpdateXY() {
        updateXY(this.x, this.y);
    }

    public void updateXY(float x, float y) {
    }
}
