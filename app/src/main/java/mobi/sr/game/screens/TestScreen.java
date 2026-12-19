package mobi.sr.game.screens;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import java.util.List;
import mobi.square.res.Resource;
import mobi.sr.game.SRGame;
import mobi.sr.game.audio.sound.SRSound;
import mobi.sr.game.ground.GarageGround;
import mobi.sr.game.res.SRAtlasNames;
import mobi.sr.game.res.SRSounds;
import mobi.sr.game.stages.SRStageBase;
import mobi.sr.game.stages.TestStage;
import mobi.sr.logic.world.TimesOfDay;

/* JADX INFO: loaded from: classes3.dex */
public class TestScreen extends SRScreenBase {
    private TestStage stage;
    private TimesOfDay timesOfDay;

    public TestScreen(SRGame parent) {
        super(parent);
        addRequiredAsset(Resource.newAsset(SRAtlasNames.RACE, TextureAtlas.class));
        addRequiredAsset(Resource.newAsset("atlas/RaceAnim.pack", TextureAtlas.class));
        this.timesOfDay = TimesOfDay.DAY;
        List<String> list = GarageGround.getTextures(this.timesOfDay);
        for (String texture : list) {
            addRequiredAsset(Resource.newAsset(texture, Texture.class));
        }
        addRequiredAsset(Resource.newAsset("atlas/Garage.pack", TextureAtlas.class));
        addRequiredAsset(Resource.newAsset("atlas/GarageEffects.pack", TextureAtlas.class));
        addRequiredAsset(Resource.newAsset("atlas/Tournament.pack", TextureAtlas.class));
        addRequiredAsset(Resource.newAsset("atlas/Challenge.pack", TextureAtlas.class));
        addRequiredAsset(Resource.newAsset(SRSounds.BUY, SRSound.class));
        addRequiredAsset(Resource.newAsset(SRSounds.UPGRADE_ENGINE, SRSound.class));
        addRequiredAsset(Resource.newAsset(SRSounds.BUTTON_CLICK, SRSound.class));
    }

    @Override // mobi.sr.game.screens.SRScreenBase, mobi.square.lifecycle.ScreenBase
    public void init() {
        super.init();
        this.stage = new TestStage(this, this.timesOfDay);
    }

    @Override // mobi.sr.game.screens.SRScreenBase, mobi.square.lifecycle.ScreenBase
    public SRStageBase getStage() {
        return this.stage;
    }
}
