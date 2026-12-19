package mobi.sr.game.stages;

import mobi.sr.game.screens.SRScreenBase;
import mobi.sr.game.ui.garage.main.UpgradeWindowButton;
import mobi.sr.logic.world.TimesOfDay;

/* JADX INFO: loaded from: classes3.dex */
public class TestStage extends GameStage {
    UpgradeWindowButton btn;

    public TestStage(SRScreenBase parent, TimesOfDay timesOfDay) {
        super(parent, false);
        hideHeader();
        this.btn = UpgradeWindowButton.newInstance();
        addToContainer(this.btn);
        this.btn.setX(500.0f);
        this.btn.setY(500.0f);
    }

    @Override // mobi.sr.game.stages.GameStage, mobi.sr.game.stages.SRStageBase, mobi.square.lifecycle.StageBase
    public void onShow() {
    }

    @Override // mobi.sr.game.stages.GameStage, mobi.square.lifecycle.StageBase
    public void onHide() {
    }

    @Override // mobi.sr.game.stages.GameStage, mobi.sr.game.stages.SRStageBase, com.badlogic.gdx.scenes.scene2d.Stage, com.badlogic.gdx.utils.Disposable
    public void dispose() {
        super.dispose();
    }
}
