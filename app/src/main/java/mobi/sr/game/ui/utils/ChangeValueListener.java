package mobi.sr.game.ui.utils;

import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.utils.Disableable;
import com.badlogic.gdx.utils.Timer;

/* JADX INFO: loaded from: classes3.dex */
public abstract class ChangeValueListener extends InputListener {
    private Disableable disableable;
    private static final float[] PERIODS = {0.5f, 0.3f, 0.3f, 0.25f, 0.25f, 0.2f, 0.2f, 0.2f, 0.1f, 0.1f, 0.1f, 0.1f, 0.1f, 0.1f, 0.1f, 0.1f, 0.1f, 0.1f, 0.1f, 0.05f, 0.05f, 0.05f, 0.05f, 0.05f, 0.05f, 0.05f, 0.05f, 0.05f, 0.05f, 0.05f, 0.05f, 0.05f, 0.05f, 0.05f, 0.05f, 0.05f, 0.05f, 0.05f, 0.05f, 0.05f, 0.05f, 0.025f};
    private int periodIndex = 0;
    private int pointer = -1;
    private final Timer.Task taskChangeValue = new Timer.Task() { // from class: mobi.sr.game.ui.utils.ChangeValueListener.1
        @Override // com.badlogic.gdx.utils.Timer.Task, java.lang.Runnable
        public void run() {
            if (ChangeValueListener.this.disableable == null || !ChangeValueListener.this.disableable.isDisabled()) {
                ChangeValueListener.this.changeValue(1.0f);
                if (ChangeValueListener.this.periodIndex < ChangeValueListener.PERIODS.length - 1) {
                    ChangeValueListener.this.periodIndex++;
                }
                Timer.schedule(this, ChangeValueListener.PERIODS[ChangeValueListener.this.periodIndex]);
            }
        }
    };

    public abstract void changeValue(float f);

    public ChangeValueListener(Disableable disableable) {
        this.disableable = disableable;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.InputListener
    public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
        if ((this.disableable != null && this.disableable.isDisabled()) || this.pointer != -1) {
            return false;
        }
        this.pointer = pointer;
        this.periodIndex = 0;
        this.taskChangeValue.cancel();
        Timer.schedule(this.taskChangeValue, PERIODS[this.periodIndex]);
        return true;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.InputListener
    public void touchDragged(InputEvent event, float x, float y, int pointer) {
        if (this.pointer == pointer) {
        }
    }

    @Override // com.badlogic.gdx.scenes.scene2d.InputListener
    public void touchUp(InputEvent event, float x, float y, int pointer, int button) {
        if (this.pointer == pointer) {
            this.pointer = -1;
            this.taskChangeValue.cancel();
            if (this.periodIndex == 0) {
                changeValue(1.0f);
            }
        }
    }
}
