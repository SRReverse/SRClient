package mobi.sr.game.ui.utils;

import mobi.sr.game.ui.base.CompleteHandler;

/* JADX INFO: loaded from: classes3.dex */
public final class Playable implements IPlayable {
    private boolean playing;
    private CompleteHandler handler = null;

    @Override // mobi.sr.game.ui.utils.IPlayable
    public void play(CompleteHandler handler, Object... args) {
        if (this.playing) {
            throw new IllegalStateException("is already playing");
        }
        this.playing = true;
        this.handler = handler;
    }

    @Override // mobi.sr.game.ui.utils.IPlayable
    public boolean isPlaying() {
        return this.playing;
    }

    public void notifyOnComplete() {
        if (!this.playing) {
            throw new IllegalStateException("isn't playing");
        }
        this.playing = false;
        if (this.handler != null) {
            this.handler.onComplete();
            this.handler = null;
        }
    }
}
