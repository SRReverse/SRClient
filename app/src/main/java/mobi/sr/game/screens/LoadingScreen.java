package mobi.sr.game.screens;

import mobi.sr.game.SRGame;
import mobi.sr.game.stages.LoadingStage;
import mobi.sr.game.stages.SRStageBase;
import mobi.sr.game.utils.loader.ILoadingResultHandler;

/* JADX INFO: loaded from: classes3.dex */
public class LoadingScreen extends SRScreenBase {
    private LoadingStage stage;

    public LoadingScreen(SRGame parent) {
        super(parent, true);
        init();
    }

    @Override // mobi.sr.game.screens.SRScreenBase, mobi.square.lifecycle.ScreenBase
    public void init() {
        super.init();
        SRGame.getInstance().getResource().loadSync(this);
        this.stage = new LoadingStage(this);
    }

    @Override // mobi.square.lifecycle.ScreenBase, com.badlogic.gdx.Screen
    public void show() {
        super.show();
        if (!isConnectionListenersAdded()) {
            addConnectionListeners();
        }
    }

    @Override // mobi.square.lifecycle.ScreenBase, com.badlogic.gdx.Screen
    public void hide() {
        super.hide();
        if (isConnectionListenersAdded()) {
            removeConnectionListeners();
        }
    }

    public void loadScreen(SRScreenBase screen) {
        this.stage.loadScreen(screen);
    }

    public void loadGame(SRGame game, SRScreenBase firstScreen, ILoadingResultHandler handler) {
        this.stage.loadGame(game, firstScreen, handler);
    }

    @Override // mobi.sr.game.screens.SRScreenBase, mobi.square.lifecycle.ScreenBase
    public SRStageBase getStage() {
        return this.stage;
    }

    @Override // mobi.sr.game.screens.SRScreenBase, mobi.square.lifecycle.ScreenBase, com.badlogic.gdx.Screen
    public void dispose() {
        super.dispose();
    }
}
