package mobi.sr.game.ui.utils;

import com.badlogic.gdx.scenes.scene2d.InputEvent;

/* JADX INFO: loaded from: classes3.dex */
public abstract class ScrollTouchListener extends OneTouchListener {
    private boolean cancel = false;

    public abstract void clicked(InputEvent inputEvent, float f, float f2, int i);

    @Override // mobi.sr.game.ui.utils.OneTouchListener
    public boolean touchDown(InputEvent event, float x, float y, int button) {
        this.cancel = false;
        return true;
    }

    @Override // mobi.sr.game.ui.utils.OneTouchListener
    public void touchDragged(InputEvent event, float x, float y) {
        super.touchDragged(event, x, y);
        if (!this.cancel) {
            float dr = Math.max(Math.abs(getTouchX() - x), Math.abs(getTouchY() - y));
            if (dr >= 8.0f) {
                this.cancel = true;
            }
        }
    }

    @Override // mobi.sr.game.ui.utils.OneTouchListener
    public void touchUp(InputEvent event, float x, float y, int button) {
        if (!this.cancel) {
            clicked(event, x, y, button);
        }
    }

    public boolean isCancel() {
        return this.cancel;
    }
}
