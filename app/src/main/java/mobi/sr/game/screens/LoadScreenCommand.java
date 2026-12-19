package mobi.sr.game.screens;

import mobi.sr.game.SRGame;

/* JADX INFO: loaded from: classes3.dex */
public abstract class LoadScreenCommand implements ILoadScreenCommand {
    private SRGame game;

    @Override // mobi.sr.game.screens.ILoadScreenCommand
    public abstract void load();

    public LoadScreenCommand(SRGame game) {
        if (game == null) {
            throw new IllegalArgumentException("game cannot be null");
        }
        this.game = game;
    }

    @Override // mobi.sr.game.screens.ILoadScreenCommand
    public SRGame getGame() {
        return this.game;
    }
}
