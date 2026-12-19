package mobi.sr.game.ui;

import com.badlogic.gdx.scenes.scene2d.Action;
import com.badlogic.gdx.utils.Pool;
import mobi.sr.game.ui.base.CompleteHandler;

/* JADX INFO: loaded from: classes3.dex */
public class CompleteAction extends Action {
    private CompleteHandler handler;
    private boolean ran;

    @Override // com.badlogic.gdx.scenes.scene2d.Action
    public boolean act(float delta) {
        if (!this.ran) {
            this.ran = true;
            run();
        }
        return true;
    }

    public void run() {
        Pool pool = getPool();
        setPool(null);
        try {
            if (this.handler != null) {
                this.handler.onComplete();
            }
        } finally {
            setPool(pool);
        }
    }

    @Override // com.badlogic.gdx.scenes.scene2d.Action
    public void restart() {
        this.ran = false;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.Action, com.badlogic.gdx.utils.Pool.Poolable
    public void reset() {
        super.reset();
        this.handler = null;
    }

    public CompleteHandler getHandler() {
        return this.handler;
    }

    public void setHandler(CompleteHandler handler) {
        this.handler = handler;
    }
}
