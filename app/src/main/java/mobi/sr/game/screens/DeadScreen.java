package mobi.sr.game.screens;

import mobi.sr.game.SRGame;
import mobi.sr.game.res.SRBaseAssets;
import mobi.sr.game.stages.DeadStage;
import mobi.sr.game.stages.SRStageBase;

/* JADX INFO: loaded from: classes3.dex */
public class DeadScreen extends SRScreenBase {
    private Exception exception;
    private DeadStage stage;

    public DeadScreen(SRGame parent, Exception exception) {
        super(parent, true);
        this.exception = exception;
        addRequiredAsset(SRBaseAssets.FONT_TAHOMA);
    }

    @Override // mobi.sr.game.screens.SRScreenBase, mobi.square.lifecycle.ScreenBase
    public void init() {
        super.init();
        this.stage = new DeadStage(this, this.exception);
    }

    @Override // mobi.sr.game.screens.SRScreenBase, mobi.square.lifecycle.ScreenBase
    public SRStageBase getStage() {
        return this.stage;
    }
}
