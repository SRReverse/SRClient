package mobi.sr.game.screens;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import mobi.square.res.Resource;
import mobi.sr.game.SRGame;
import mobi.sr.game.res.SRAtlasNames;
import mobi.sr.game.stages.SRStageBase;
import mobi.sr.game.stages.TestRaceStage;
import mobi.sr.logic.race.track.Track;

/* JADX INFO: loaded from: classes3.dex */
public class TestRaceScreen extends SRScreenBase {
    private TestRaceStage stage;
    private final Track track;

    public TestRaceScreen(SRGame parent) {
        super(parent);
        addRequiredAsset(Resource.newAsset(SRAtlasNames.RACE, TextureAtlas.class));
        this.track = new Track();
        this.track.setDistance(2000.0f);
        this.track.setBrakeDistance(50.0f);
        this.track.setFrequency(0.5f);
        this.track.setPersistence(0.5f);
        this.track.setLacunarity(0.5f);
        this.track.setOctaveCount(2);
        addRequiredAsset(Resource.newAsset("textures/test/road_day.png", Texture.class));
        addRequiredAsset(Resource.newAsset("textures/test/bg_top_sky_day.png", Texture.class));
        addRequiredAsset(Resource.newAsset("textures/test/bg_bottom_day.png", Texture.class));
    }

    @Override // mobi.sr.game.screens.SRScreenBase, mobi.square.lifecycle.ScreenBase
    public void init() {
        super.init();
        this.stage = new TestRaceStage(this, this.track);
    }

    @Override // mobi.sr.game.screens.SRScreenBase, mobi.square.lifecycle.ScreenBase
    public SRStageBase getStage() {
        return this.stage;
    }
}
