package mobi.sr.game.ui.utils;

import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;

/* JADX INFO: loaded from: classes3.dex */
public class OneTouchListener extends InputListener {
    private int button;
    private boolean entered;
    private float touchX;
    private float touchY;
    private int pointer = -1;

    public int getPointer() {
        return this.pointer;
    }

    public boolean isEntered() {
        return this.entered;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.InputListener
    public final boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
        if (this.pointer != -1) {
            return false;
        }
        this.touchX = x;
        this.touchY = y;
        this.pointer = pointer;
        this.button = button;
        boolean result = touchDown(event, x, y, button);
        if (!result) {
            this.pointer = -1;
            return result;
        }
        return result;
    }

    public boolean touchDown(InputEvent event, float x, float y, int button) {
        return false;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.InputListener
    public final void touchUp(InputEvent event, float x, float y, int pointer, int button) {
        if (this.pointer == pointer) {
            touchUp(event, x, y, button);
            this.pointer = -1;
        }
    }

    public void touchUp(InputEvent event, float x, float y, int button) {
    }

    @Override // com.badlogic.gdx.scenes.scene2d.InputListener
    public final void touchDragged(InputEvent event, float x, float y, int pointer) {
        if (this.pointer == pointer) {
            touchDragged(event, x, y);
        }
    }

    public void touchDragged(InputEvent event, float x, float y) {
    }

    @Override // com.badlogic.gdx.scenes.scene2d.InputListener
    public final void enter(InputEvent event, float x, float y, int pointer, Actor fromActor) {
        if (this.pointer == pointer) {
            this.entered = true;
            enter(event, x, y, fromActor);
        }
    }

    public void enter(InputEvent event, float x, float y, Actor fromActor) {
    }

    @Override // com.badlogic.gdx.scenes.scene2d.InputListener
    public final void exit(InputEvent event, float x, float y, int pointer, Actor toActor) {
        if (this.pointer == pointer) {
            this.entered = false;
            exit(event, x, y, toActor);
        }
    }

    public void exit(InputEvent event, float x, float y, Actor toActor) {
    }

    public float getTouchX() {
        return this.touchX;
    }

    public float getTouchY() {
        return this.touchY;
    }

    public int getButton() {
        return this.button;
    }
}
