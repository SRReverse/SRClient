package mobi.sr.game.screens;

import mobi.sr.game.SRGame;
import mobi.sr.game.stages.CarwashStage;
import mobi.sr.game.stages.SRStageBase;

/* JADX INFO: loaded from: classes3.dex */
public class CarwashScreen extends SRScreenBase {
    private CarwashStage stage;

    public CarwashScreen(SRGame parent) {
        super(parent);
    }

    @Override // mobi.sr.game.screens.SRScreenBase, mobi.square.lifecycle.ScreenBase
    public void init() {
        super.init();
        this.stage = new CarwashStage(this);
    }

    @Override // mobi.sr.game.screens.SRScreenBase, mobi.square.lifecycle.ScreenBase
    public SRStageBase getStage() {
        return this.stage;
    }
}
