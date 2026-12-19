package mobi.sr.game.utils;

import com.badlogic.gdx.Gdx;

/* JADX INFO: loaded from: classes3.dex */
public class GdxActionResultHandler<R, E> implements IActionResultHandler<R, E> {
    private final IActionResultHandler<R, E> handler;

    public GdxActionResultHandler(IActionResultHandler<R, E> handler) {
        if (handler == null) {
            throw new IllegalArgumentException("handler cannot be null");
        }
        this.handler = handler;
    }

    @Override // mobi.sr.game.utils.IActionResultHandler
    public final void onSuccess(final R result) {
        Gdx.app.postRunnable(new Runnable() { // from class: mobi.sr.game.utils.GdxActionResultHandler.1
            /* JADX WARN: Multi-variable type inference failed */
            @Override // java.lang.Runnable
            public void run() {
                GdxActionResultHandler.this.handler.onSuccess(result);
            }
        });
    }

    @Override // mobi.sr.game.utils.IActionResultHandler
    public final void onFailure(final E error) {
        Gdx.app.postRunnable(new Runnable() { // from class: mobi.sr.game.utils.GdxActionResultHandler.2
            /* JADX WARN: Multi-variable type inference failed */
            @Override // java.lang.Runnable
            public void run() {
                GdxActionResultHandler.this.handler.onFailure(error);
            }
        });
    }

    @Override // mobi.sr.game.utils.IActionResultHandler
    public final void onCancel() {
        Gdx.app.postRunnable(new Runnable() { // from class: mobi.sr.game.utils.GdxActionResultHandler.3
            @Override // java.lang.Runnable
            public void run() {
                GdxActionResultHandler.this.handler.onCancel();
            }
        });
    }
}
