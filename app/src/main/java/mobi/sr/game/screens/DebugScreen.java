package mobi.sr.game.screens;

import com.badlogic.gdx.graphics.Color;
import mobi.sr.game.SRGame;
import mobi.sr.game.stages.DebugStage;
import mobi.sr.game.stages.SRStageBase;

/* JADX INFO: loaded from: classes3.dex */
public class DebugScreen extends SRScreenBase {
    private DebugStage stage;

    public DebugScreen(SRGame parent) {
        super(parent);
    }

    @Override // mobi.sr.game.screens.SRScreenBase, mobi.square.lifecycle.ScreenBase
    public void init() {
        super.init();
        setClearColor(Color.MAGENTA);
        this.stage = new DebugStage(this);
    }

    @Override // mobi.sr.game.screens.SRScreenBase, mobi.square.lifecycle.ScreenBase
    public SRStageBase getStage() {
        return this.stage;
    }
}
