package mobi.sr.game.screens;

import com.badlogic.gdx.Gdx;
import mobi.sr.game.SRGame;
import mobi.sr.game.stages.LogoutStage;
import mobi.sr.game.stages.SRStageBase;

/* JADX INFO: loaded from: classes3.dex */
public class LogoutScreen extends SRScreenBase {
    private LogoutStage stage;

    public LogoutScreen(SRGame parent) {
        super(parent);
        this.stage = new LogoutStage(this);
    }

    @Override // mobi.sr.game.screens.SRScreenBase, mobi.square.lifecycle.ScreenBase
    public void init() {
        super.init();
        SRGame.getInstance().getConnector().disconnect();
        SRGame.getInstance().getConnector().clearListeners();
        Gdx.app.exit();
    }

    @Override // mobi.sr.game.screens.SRScreenBase, mobi.square.lifecycle.ScreenBase
    public SRStageBase getStage() {
        return this.stage;
    }
}
