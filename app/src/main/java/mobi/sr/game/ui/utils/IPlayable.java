package mobi.sr.game.ui.utils;

import mobi.sr.game.ui.base.CompleteHandler;

/* JADX INFO: loaded from: classes3.dex */
public interface IPlayable {
    boolean isPlaying();

    void play(CompleteHandler completeHandler, Object... objArr);
}
