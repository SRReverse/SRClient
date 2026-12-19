package mobi.sr.game.screens;

import com.badlogic.gdx.assets.AssetDescriptor;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import mobi.square.res.IRequiredAssets;
import mobi.square.res.Resource;
import mobi.sr.game.SRGame;
import mobi.sr.game.audio.sound.SRSound;
import mobi.sr.game.ground.EnemyGround;
import mobi.sr.game.res.SRSounds;
import mobi.sr.game.stages.SRStageBase;
import mobi.sr.game.stages.TournamentStage;
import mobi.sr.logic.world.TimesOfDay;

/* JADX INFO: loaded from: classes3.dex */
public class TournamentScreen extends SRScreenBase {
    private TournamentStage stage;
    private TimesOfDay timesOfDay;
    private long tournamentId;
    private LoadTournamentScreenCommand.TournamentMenu tournamentMenu;

    public TournamentScreen(SRGame parent) {
        super(parent);
        this.timesOfDay = SRGame.getInstance().getUser().getWorld().getCurrentDayState();
        addRequiredAsset(Resource.newAsset("atlas/Enemy.pack", TextureAtlas.class));
        addRequiredAsset(Resource.newAsset("atlas/Tournament.pack", TextureAtlas.class));
        IRequiredAssets assets = EnemyGround.getRequiredAssets(this.timesOfDay);
        for (AssetDescriptor<?> descriptor : assets.getRequiredAssets()) {
            addRequiredAsset(descriptor);
        }
        addRequiredAsset(Resource.newAsset(SRSounds.BUY, SRSound.class));
        this.tournamentMenu = LoadTournamentScreenCommand.TournamentMenu.LIST;
        this.tournamentId = -1L;
    }

    @Override // mobi.sr.game.screens.SRScreenBase, mobi.square.lifecycle.ScreenBase
    public void init() {
        super.init();
        this.stage = new TournamentStage(this, this.timesOfDay);
        this.stage.setTournamentMenu(this.tournamentMenu);
        this.stage.setTournamentId(this.tournamentId);
    }

    @Override // mobi.sr.game.screens.SRScreenBase, mobi.square.lifecycle.ScreenBase
    public SRStageBase getStage() {
        return this.stage;
    }

    public LoadTournamentScreenCommand.TournamentMenu getTournamentMenu() {
        return this.tournamentMenu;
    }

    public void setTournamentMenu(LoadTournamentScreenCommand.TournamentMenu tournamentMenu) {
        this.tournamentMenu = tournamentMenu;
    }

    public long getTournamentId() {
        return this.tournamentId;
    }

    public void setTournamentId(long tournamentId) {
        this.tournamentId = tournamentId;
    }

    public static class LoadTournamentScreenCommand extends LoadScreenCommand {
        private long tournamentId;
        private TournamentMenu tournamentMenu;

        public enum TournamentMenu {
            LIST,
            ENEMY
        }

        public LoadTournamentScreenCommand(SRGame game) {
            super(game);
            this.tournamentMenu = TournamentMenu.LIST;
            this.tournamentId = -1L;
        }

        public TournamentMenu getTournamentMenu() {
            return this.tournamentMenu;
        }

        public void setTournamentMenu(TournamentMenu tournamentMenu) {
            this.tournamentMenu = tournamentMenu;
        }

        public long getTournamentId() {
            return this.tournamentId;
        }

        public void setTournamentId(long tournamentId) {
            this.tournamentId = tournamentId;
        }

        @Override // mobi.sr.game.screens.LoadScreenCommand, mobi.sr.game.screens.ILoadScreenCommand
        public void load() {
            TournamentScreen screen = new TournamentScreen(getGame());
            screen.setTournamentMenu(this.tournamentMenu);
            screen.setTournamentId(this.tournamentId);
            getGame().loadScreen(screen);
        }
    }
}
