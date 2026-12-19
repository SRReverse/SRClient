package mobi.sr.game.screens;

import com.badlogic.gdx.assets.loaders.TextureLoader;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import java.util.List;
import mobi.square.res.Resource;
import mobi.sr.game.SRGame;
import mobi.sr.game.audio.sound.SRSound;
import mobi.sr.game.ground.TrackGroundInfo;
import mobi.sr.game.res.SRAtlasNames;
import mobi.sr.game.res.SRSounds;
import mobi.sr.game.stages.NetRaceStage;
import mobi.sr.game.stages.SRStageBase;
import mobi.sr.game.statistics.Statistics;
import mobi.sr.logic.lobby.OnlineMember;
import mobi.sr.logic.race.track.Track;

/* JADX INFO: loaded from: classes3.dex */
public class NetRaceScreen extends SRScreenBase {
    private boolean host;
    private List<OnlineMember> members;
    private final LoadScreenCommand next;
    private final long raceId;
    private boolean spectrator;
    private NetRaceStage stage;
    private final TrackGroundInfo trackGroundInfo;

    public NetRaceScreen(SRGame parent, long raceId, boolean isHost, boolean isSpectrator, Track track, List<OnlineMember> members, LoadScreenCommand nextCommend) {
        super(parent);
        this.host = false;
        this.spectrator = false;
        addRequiredAsset(Resource.newAsset(SRAtlasNames.RACE, TextureAtlas.class));
        addRequiredAsset(Resource.newAsset("atlas/RaceAnim.pack", TextureAtlas.class));
        addRequiredAsset(Resource.newAsset(SRAtlasNames.HEADLIGHTS, TextureAtlas.class));
        addRequiredAsset(Resource.newAsset(SRSounds.WIN, SRSound.class));
        addRequiredAsset(Resource.newAsset(SRSounds.LOSE, SRSound.class));
        addRequiredAsset(Resource.newAsset(SRSounds.TICK, SRSound.class));
        addRequiredAsset(Resource.newAsset(SRSounds.START_RACE, SRSound.class));
        addRequiredAsset(Resource.newAsset(SRSounds.END_RACE, SRSound.class));
        addRequiredAsset(Resource.newAsset(SRSounds.BUTTON_CLICK, SRSound.class));
        this.raceId = raceId;
        this.host = isHost;
        this.spectrator = isSpectrator;
        this.members = members;
        this.next = nextCommend;
        this.trackGroundInfo = TrackGroundInfo.create(track);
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
        Statistics.onlineRaceScreen();
    }

    @Override // mobi.sr.game.screens.SRScreenBase, mobi.square.lifecycle.ScreenBase, com.badlogic.gdx.Screen
    public void dispose() {
        setDirectListener(null);
        super.dispose();
    }

    protected NetRaceStage buildStage() {
        return new NetRaceStage(this, this.raceId, this.host, this.spectrator, this.trackGroundInfo, this.members, this.next);
    }

    @Override // mobi.sr.game.screens.SRScreenBase, mobi.square.lifecycle.ScreenBase
    public SRStageBase getStage() {
        return this.stage;
    }
}
