package mobi.sr.game.screens;

import com.badlogic.gdx.assets.loaders.TextureLoader;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import mobi.square.res.Resource;
import mobi.sr.game.SRGame;
import mobi.sr.game.audio.sound.SRSound;
import mobi.sr.game.ground.TrackGroundInfo;
import mobi.sr.game.res.SRAtlasNames;
import mobi.sr.game.res.SRSounds;
import mobi.sr.game.stages.RaceStage;
import mobi.sr.game.stages.SRStageBase;
import mobi.sr.game.statistics.Statistics;
import mobi.sr.logic.car.UserCar;
import mobi.sr.logic.race.RaceType;
import mobi.sr.logic.race.enemies.Enemy;
import mobi.sr.logic.race.track.Track;

/* JADX INFO: loaded from: classes3.dex */
public class RaceScreen extends SRScreenBase {
    private final Enemy enemy;
    private final LoadScreenCommand next;
    private final RaceType raceType;
    RaceStage stage;
    private long tournamentId;
    private final TrackGroundInfo trackGroundInfo;
    private final UserCar userCar;

    public RaceScreen(SRGame parent, RaceType raceType, Track track, UserCar userCar, Enemy enemy, LoadScreenCommand next) {
        super(parent);
        addRequiredAsset(Resource.newAsset(SRAtlasNames.RACE, TextureAtlas.class));
        addRequiredAsset(Resource.newAsset("atlas/RaceAnim.pack", TextureAtlas.class));
        addRequiredAsset(Resource.newAsset(SRAtlasNames.HEADLIGHTS, TextureAtlas.class));
        addRequiredAsset(Resource.newAsset(SRSounds.WIN, SRSound.class));
        addRequiredAsset(Resource.newAsset(SRSounds.LOSE, SRSound.class));
        addRequiredAsset(Resource.newAsset(SRSounds.TICK, SRSound.class));
        addRequiredAsset(Resource.newAsset(SRSounds.START_RACE, SRSound.class));
        addRequiredAsset(Resource.newAsset(SRSounds.END_RACE, SRSound.class));
        addRequiredAsset(Resource.newAsset(SRSounds.BUTTON_CLICK, SRSound.class));
        this.raceType = raceType;
        this.trackGroundInfo = TrackGroundInfo.create(track);
        this.userCar = userCar;
        this.enemy = enemy;
        this.next = next;
        this.tournamentId = -1L;
        TextureLoader.TextureParameter parameter = new TextureLoader.TextureParameter();
        parameter.minFilter = Texture.TextureFilter.Nearest;
        parameter.magFilter = Texture.TextureFilter.Nearest;
        if (this.trackGroundInfo.isGroundExists()) {
            addRequiredAsset(Resource.newAsset(this.trackGroundInfo.getFileNameGround(), Texture.class, parameter));
        }
        int size = this.trackGroundInfo.getBackgroundsSize();
        for (int i = 0; i < size; i++) {
            addRequiredAsset(Resource.newAsset(this.trackGroundInfo.getBackground(i).getFileName(), Texture.class, parameter));
        }
    }

    @Override // mobi.sr.game.screens.SRScreenBase, mobi.square.lifecycle.ScreenBase
    public void init() {
        super.init();
        this.stage = buildStage();
        this.stage.setTournamentId(this.tournamentId);
        Statistics.raceScreen();
    }

    protected RaceStage buildStage() {
        return new RaceStage(this, this.raceType, this.trackGroundInfo, this.userCar, this.enemy, this.next);
    }

    public void setTournamentId(long tournamentId) {
        this.tournamentId = tournamentId;
    }

    @Override // mobi.sr.game.screens.SRScreenBase, mobi.square.lifecycle.ScreenBase
    public SRStageBase getStage() {
        return this.stage;
    }
}
