package mobi.sr.game.screens;

import mobi.sr.game.SRGame;
import mobi.sr.game.stages.LobbyStage;
import mobi.sr.game.stages.SRStageBase;
import mobi.sr.game.statistics.Statistics;
import mobi.sr.logic.lobby.Lobby;

/* JADX INFO: loaded from: classes3.dex */
public class LobbyScreen extends SRScreenBase {
    private Lobby lobby;
    private LoadScreenCommand next;
    private LobbyStage stage;

    public LobbyScreen(SRGame parent, LoadScreenCommand next) {
        super(parent);
        this.next = next;
    }

    public LobbyScreen(SRGame parent, Lobby lobby, LoadScreenCommand next) {
        super(parent);
        this.next = next;
        this.lobby = lobby;
    }

    @Override // mobi.sr.game.screens.SRScreenBase, mobi.square.lifecycle.ScreenBase
    public void init() {
        super.init();
        this.stage = new LobbyStage(this, this.lobby, this.next);
        Statistics.lobbyScreen();
    }

    @Override // mobi.sr.game.screens.SRScreenBase, mobi.square.lifecycle.ScreenBase
    public SRStageBase getStage() {
        return this.stage;
    }

    public static class LoadLobbyScreenCommand extends LoadScreenCommand {
        private LoadScreenCommand next;

        public LoadLobbyScreenCommand(LoadScreenCommand next) {
            super(SRGame.getInstance());
            this.next = next;
        }

        @Override // mobi.sr.game.screens.LoadScreenCommand, mobi.sr.game.screens.ILoadScreenCommand
        public void load() {
            SRGame.getInstance().loadScreen(new LobbyScreen(getGame(), this.next));
        }
    }
}
