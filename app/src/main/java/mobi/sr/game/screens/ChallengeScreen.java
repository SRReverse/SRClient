package mobi.sr.game.screens;

import com.badlogic.gdx.assets.AssetDescriptor;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import mobi.square.res.IRequiredAssets;
import mobi.square.res.Resource;
import mobi.sr.game.SRGame;
import mobi.sr.game.ground.EnemyGround;
import mobi.sr.game.stages.ChallengeStage;
import mobi.sr.game.stages.SRStageBase;
import mobi.sr.logic.world.TimesOfDay;

/* JADX INFO: loaded from: classes3.dex */
public class ChallengeScreen extends SRScreenBase {
    private ChallengeScreenParams params;
    private ChallengeStage stage;
    private TimesOfDay timesOfDay;

    public enum ChallengeMenu {
        CHALLENGE_LIST,
        CHALLENGE_TRACK_INFO,
        CHALLENGE_TRACK_LIST
    }

    public ChallengeScreen(SRGame parent, LoadScreenCommand previous) {
        this(parent, new ChallengeScreenParams(previous));
    }

    private ChallengeScreen(SRGame parent, ChallengeScreenParams params) {
        super(parent);
        this.timesOfDay = SRGame.getInstance().getUser().getWorld().getCurrentDayState();
        this.params = params;
        addRequiredAsset(Resource.newAsset("atlas/Challenge.pack", TextureAtlas.class));
        IRequiredAssets assets = EnemyGround.getRequiredAssets(this.timesOfDay);
        for (AssetDescriptor<?> descriptor : assets.getRequiredAssets()) {
            addRequiredAsset(descriptor);
        }
    }

    @Override // mobi.sr.game.screens.SRScreenBase, mobi.square.lifecycle.ScreenBase
    public void init() {
        super.init();
        this.stage = new ChallengeStage(this, this.timesOfDay, this.params);
    }

    @Override // mobi.sr.game.screens.SRScreenBase, mobi.square.lifecycle.ScreenBase
    public SRStageBase getStage() {
        return this.stage;
    }

    public static class ChallengeScreenParams extends ScreenParams {
        private int challengeId;
        private ChallengeMenu challengeMenu;
        private int challengeTrackId;
        private LoadScreenCommand previous;
        private SelectCarScreen.SelectCarResult selectCarResult;

        public ChallengeScreenParams() {
            this(null);
        }

        public ChallengeScreenParams(LoadScreenCommand previous) {
            this.previous = previous;
            this.challengeMenu = null;
            this.challengeId = -1;
            this.challengeTrackId = -1;
            this.selectCarResult = null;
        }

        public LoadScreenCommand getPrevious() {
            return this.previous;
        }

        public void setPrevious(LoadScreenCommand previous) {
            this.previous = previous;
        }

        public ChallengeMenu getChallengeMenu() {
            return this.challengeMenu;
        }

        public void setChallengeMenu(ChallengeMenu challengeMenu) {
            this.challengeMenu = challengeMenu;
        }

        public int getChallengeId() {
            return this.challengeId;
        }

        public void setChallengeId(int challengeId) {
            this.challengeId = challengeId;
        }

        public void setChallengeTrackId(int challengeTrackId) {
            this.challengeTrackId = challengeTrackId;
        }

        public int getChallengeTrackId() {
            return this.challengeTrackId;
        }

        public void setSelectCarResult(SelectCarScreen.SelectCarResult selectCarResult) {
            this.selectCarResult = selectCarResult;
        }

        public SelectCarScreen.SelectCarResult getSelectCarResult() {
            return this.selectCarResult;
        }
    }

    public static class LoadChallengeScreenCommand extends LoadScreenCommand implements SelectCarScreen.IReturnToScreenCommand {
        private ChallengeScreenParams params;

        public LoadChallengeScreenCommand(SRGame game) {
            super(game);
            this.params = new ChallengeScreenParams();
        }

        @Override // mobi.sr.game.screens.LoadScreenCommand, mobi.sr.game.screens.ILoadScreenCommand
        public void load() {
            ChallengeScreen screen = new ChallengeScreen(getGame(), this.params);
            getGame().loadScreen(screen);
        }

        public LoadScreenCommand getPrevious() {
            return this.params.getPrevious();
        }

        public ChallengeMenu getChallengeMenu() {
            return this.params.getChallengeMenu();
        }

        public int getChallengeTrackId() {
            return this.params.getChallengeTrackId();
        }

        public void setChallengeTrackId(int challengeTrackId) {
            this.params.setChallengeTrackId(challengeTrackId);
        }

        public void setPrevious(LoadScreenCommand previous) {
            this.params.setPrevious(previous);
        }

        public void setChallengeMenu(ChallengeMenu challengeMenu) {
            this.params.setChallengeMenu(challengeMenu);
        }

        public void setChallengeId(int challengeId) {
            this.params.setChallengeId(challengeId);
        }

        public int getChallengeId() {
            return this.params.getChallengeId();
        }

        @Override // mobi.sr.game.screens.SelectCarScreen.IReturnToScreenCommand
        public SelectCarScreen.SelectCarResult getSelectCarResult() {
            return this.params.getSelectCarResult();
        }

        @Override // mobi.sr.game.screens.SelectCarScreen.IReturnToScreenCommand
        public void setSelectCarResult(SelectCarScreen.SelectCarResult result) {
            this.params.setSelectCarResult(result);
        }
    }
}
