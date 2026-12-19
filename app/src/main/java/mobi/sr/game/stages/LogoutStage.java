package mobi.sr.game.stages;

import mobi.square.common.exception.GameException;
import mobi.square.lifecycle.ScreenBase;

/* JADX INFO: loaded from: classes3.dex */
public class LogoutStage extends SRStageBase {
    public LogoutStage(ScreenBase parent) {
        super(parent);
    }

    @Override // mobi.sr.game.stages.SRStageBase
    public void handlePostError(Exception ex) {
    }

    @Override // mobi.sr.game.stages.SRStageBase
    public void handlePostError(GameException ex) {
    }

    @Override // mobi.sr.game.stages.SRStageBase
    public void handlePostCriticalError(Exception ex) {
    }

    @Override // mobi.sr.game.stages.SRStageBase
    public void handlePostCriticalError(GameException ex) {
    }
}
